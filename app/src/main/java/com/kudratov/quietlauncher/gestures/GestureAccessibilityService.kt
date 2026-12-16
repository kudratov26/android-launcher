package com.kudratov.quietlauncher.gestures

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.provider.Settings
import android.util.Log
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import com.kudratov.quietlauncher.data.GesturePreferences
import com.kudratov.quietlauncher.data.LauncherApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

/**
 * Optional accessibility service that gives the launcher edge gestures when
 * HyperOS forces 3-button navigation.
 *
 * It adds three thin, invisible overlay strips (left, right and bottom edges)
 * and performs global Back/Home/Recents actions when a swipe is recognised.
 * What it deliberately does *not* do:
 *  - it never reads window content, text, or key events; [onAccessibilityEvent]
 *    is empty and the service config sets `canRetrieveWindowContent=false`;
 *  - it never draws anything visible, so the screen looks untouched.
 *
 * The overlays are rebuilt whenever the settings change and removed in
 * [onUnbind]/[onDestroy], so disabling the service always restores normal
 * touch behaviour.
 */
class GestureAccessibilityService : AccessibilityService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private lateinit var windowManager: WindowManager
    private val strips = mutableListOf<View>()
    private var preferences = GesturePreferences()

    override fun onServiceConnected() {
        super.onServiceConnected()
        windowManager = getSystemService(WindowManager::class.java)

        serviceScope.launch {
            (application as LauncherApp).preferencesRepository.gesturePreferences
                .distinctUntilChanged()
                .collect { updated ->
                    preferences = updated
                    rebuildStrips()
                }
        }
    }

    /**
     * Empty on purpose: the companion never inspects what is on screen. The
     * service config asks for the narrowest event set the platform allows.
     */
    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit

    override fun onInterrupt() {
        // Drop any in-flight gesture and rebuild the overlays in a known-good
        // state rather than leaving a half-added window behind.
        if (::windowManager.isInitialized) rebuildStrips()
    }

    override fun onUnbind(intent: Intent?): Boolean {
        removeStrips()
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        removeStrips()
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun rebuildStrips() {
        removeStrips()
        if (!preferences.companionEnabled) return

        addStrip(EdgeStrip.LEFT, Gravity.START)
        addStrip(EdgeStrip.RIGHT, Gravity.END)
        addStrip(EdgeStrip.BOTTOM, Gravity.BOTTOM)
    }

    private fun addStrip(edge: EdgeStrip, gravity: Int) {
        val stripWidthPx = dpToPx(preferences.edgeStripWidthDp)

        // No FLAG_LAYOUT_IN_SCREEN / FLAG_LAYOUT_NO_LIMITS: the window is laid
        // out inside the content area, so the strips never cover the status
        // bar or the navigation buttons. The user keeps their buttons while
        // the companion adds gestures on top.
        val params = WindowManager.LayoutParams(
            if (edge == EdgeStrip.BOTTOM) WindowManager.LayoutParams.MATCH_PARENT else stripWidthPx,
            if (edge == EdgeStrip.BOTTOM) stripWidthPx else WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT,
        ).apply {
            this.gravity = gravity
        }

        val view = EdgeStripView(this, edge, preferences.sensitivity) { action -> perform(action) }

        try {
            windowManager.addView(view, params)
            strips += view
        } catch (exception: WindowManager.BadTokenException) {
            // The accessibility connection went away underneath us; unbind
            // will clean up whatever was already added.
            Log.w(TAG, "Could not add $edge strip", exception)
        }
    }

    private fun removeStrips() {
        if (!::windowManager.isInitialized) return
        strips.forEach { view ->
            try {
                windowManager.removeView(view)
            } catch (exception: IllegalArgumentException) {
                Log.w(TAG, "Strip already detached", exception)
            }
        }
        strips.clear()
    }

    private fun perform(action: GestureAction) {
        val globalAction = when (action) {
            GestureAction.BACK -> GLOBAL_ACTION_BACK
            GestureAction.HOME -> GLOBAL_ACTION_HOME
            GestureAction.RECENTS ->
                // Recents was added in API 28; fall back to home before that.
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    GLOBAL_ACTION_RECENTS
                } else {
                    GLOBAL_ACTION_HOME
                }
        }

        val performed = performGlobalAction(globalAction)
        if (performed && preferences.hapticsEnabled) vibrateShort()
    }

    private fun vibrateShort() {
        val vibrator = getSystemService(Vibrator::class.java) ?: return
        if (!vibrator.hasVibrator()) return
        vibrator.vibrate(
            VibrationEffect.createOneShot(HAPTIC_MILLIS, VibrationEffect.DEFAULT_AMPLITUDE),
        )
    }

    private fun dpToPx(dp: Float): Int = (dp * resources.displayMetrics.density).toInt()

    companion object {
        private const val TAG = "GestureCompanion"
        private const val HAPTIC_MILLIS = 12L

        /**
         * True when the user has switched this service on in system
         * accessibility settings. Checked through [AccessibilityManager]
         * rather than by parsing the settings string, so it reflects what the
         * system actually bound.
         */
        fun isEnabled(context: Context): Boolean {
            val manager = context.getSystemService(android.view.accessibility.AccessibilityManager::class.java)
                ?: return false
            val component = ComponentName(context, GestureAccessibilityService::class.java)
            return manager.getEnabledAccessibilityServiceList(
                AccessibilityServiceInfo.FEEDBACK_ALL_MASK,
            ).any { info ->
                val serviceInfo = info.resolveInfo.serviceInfo
                serviceInfo.packageName == component.packageName &&
                    serviceInfo.name == component.className
            }
        }

        /** Opens the system screen where the service is toggled on. */
        fun openAccessibilitySettings(context: Context) {
            context.startActivity(
                Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
        }
    }
}
