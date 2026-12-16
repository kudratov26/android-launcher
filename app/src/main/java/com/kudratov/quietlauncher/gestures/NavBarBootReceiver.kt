package com.kudratov.quietlauncher.gestures

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.kudratov.quietlauncher.data.LauncherApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Re-applies the hidden navigation bar after a reboot.
 *
 * HyperOS (and some AOSP builds) reset the navigation mode on boot, so a user
 * who chose to hide the button bar would otherwise be left with gestures but
 * no bar until they opened settings again. Only runs when the user both kept
 * the toggle on and the companion is enabled, so a missing accessibility
 * service can never leave the device without buttons.
 */
class NavBarBootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        if (!NavBarHelper.hasWriteSecureSettings(context)) return

        val preferences = (context.applicationContext as LauncherApp).preferencesRepository
        val pending = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val gesturePreferences = preferences.gesturePreferences.first()
                if (gesturePreferences.navBarHidden && gesturePreferences.companionEnabled) {
                    NavBarHelper.applyHidden(context)
                }
            } finally {
                pending.finish()
            }
        }
    }
}
