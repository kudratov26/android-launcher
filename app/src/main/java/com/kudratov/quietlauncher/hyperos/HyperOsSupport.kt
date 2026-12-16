package com.kudratov.quietlauncher.hyperos

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import java.lang.reflect.Method

/**
 * Detection and helpers for Xiaomi HyperOS / MIUI gesture-navigation quirks.
 *
 * HyperOS ties full-screen gesture navigation and Recents to its stock System
 * Launcher. When any third-party launcher becomes the default home app,
 * HyperOS switches to 3-button navigation and blocks re-enabling gestures.
 * No third-party app can natively enable Xiaomi's gesture engine.
 *
 * This object provides:
 *  - [isXiaomiDevice] to detect Xiaomi/Redmi/Poco hardware
 *  - [openNavigationSettings] to jump the user to the navigation settings screen
 *
 * The planned gesture companion (an AccessibilityService that recognises edge
 * swipes and performs Back/Home/Recents) will live in a sibling file so it can
 * be added cleanly without touching detection logic.
 */
object HyperOsSupport {

    /** True when running on Xiaomi, Redmi, or Poco hardware. */
    fun isXiaomiDevice(): Boolean {
        val manufacturer = Build.MANUFACTURER.lowercase()
        val brand = Build.BRAND.lowercase()

        if (manufacturer in XIAOMI_MANUFACTURERS || brand in XIAOMI_MANUFACTURERS) {
            return true
        }

        // Fall back to system properties that indicate a HyperOS/MIUI build.
        return readSystemProperty("ro.miui.ui.version.name").isNotBlank() ||
            readSystemProperty("ro.mi.os.version.name").isNotBlank()
    }

    /**
     * Opens the system navigation settings screen so the user can inspect or
     * change the navigation mode. On HyperOS this is where the gesture-vs-3-
     * button choice lives.
     *
     * Tries, in order:
     *  1. The home-app settings screen, where the default launcher is chosen.
     *     HyperOS only offers gestures to its own launcher, so this is the
     *     screen that matters when the user switches back and forth.
     *  2. The generic settings screen, as a fallback for builds that do not
     *     expose a dedicated home-settings action.
     *
     * Note: the gesture-vs-3-button toggle itself has no public settings
     * action in the Android SDK, so we cannot deep-link to it directly.
     */
    fun openNavigationSettings(context: Context) {
        val candidates = buildList<Intent> {
            add(
                Intent(Settings.ACTION_HOME_SETTINGS).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                },
            )
            add(
                Intent(Settings.ACTION_SETTINGS).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                },
            )
        }

        for (intent in candidates) {
            try {
                context.startActivity(intent)
                return
            } catch (_: ActivityNotFoundException) {
                // Try the next candidate.
            }
        }
    }

    private val XIAOMI_MANUFACTURERS = setOf("xiaomi", "redmi", "poco")

    /**
     * Reads a system property via reflection. System properties are not
     * directly accessible from the SDK, so we use the hidden @hide method
     * android.os.SystemProperties.get(String). This is safe to call on any
     * device; it returns null when the property is not present.
     */
    private fun readSystemProperty(key: String): String {
        return try {
            val clazz = Class.forName("android.os.SystemProperties")
            val method: Method = clazz.getMethod("get", String::class.java)
            method.invoke(null, key) as? String ?: ""
        } catch (_: Exception) {
            ""
        }
    }
}