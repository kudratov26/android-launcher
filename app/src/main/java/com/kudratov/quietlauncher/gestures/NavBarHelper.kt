package com.kudratov.quietlauncher.gestures

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.provider.Settings

/**
 * Best-effort control of the system navigation bar, for users who grant
 * `WRITE_SECURE_SETTINGS` through ADB (or, later, Shizuku).
 *
 * What this can do: write the same secure/global settings the system UI reads
 * for its navigation mode, so the 3-button bar can be hidden while the gesture
 * companion provides Back/Home/Recents.
 *
 * What it cannot do: re-enable Xiaomi's native gesture engine. HyperOS keeps
 * gesture navigation and Recents tied to its stock launcher; hiding the bar
 * does not restore the stock gesture animations or recents provider. The copy
 * in the settings screen says so plainly.
 */
object NavBarHelper {

    /**
     * One-time ADB command that grants the permission. Shown to the user when
     * it has not been granted yet.
     */
    const val ADB_GRANT_COMMAND =
        "adb shell pm grant com.kudratov.quietlauncher android.permission.WRITE_SECURE_SETTINGS"

    /**
     * The overlay command that switches SystemUI to the gestural navbar
     * overlay. Needs shell UID, so it can only be run from ADB, never from the
     * app itself; the app writes the settings below instead.
     */
    const val ADB_OVERLAY_COMMAND =
        "adb shell cmd overlay enable-exclusive --category com.android.internal.systemui.navbar.gestural"

    /** Settings.Secure key: 0 = 3-button, 1 = 2-button, 2 = gestural. */
    private const val NAVIGATION_MODE = "navigation_mode"

    /** Xiaomi's global flag for full-screen gestures. */
    private const val XIAOMI_FORCE_FSG_NAV_BAR = "force_fsg_nav_bar"

    fun hasWriteSecureSettings(context: Context): Boolean =
        context.checkSelfPermission(Manifest.permission.WRITE_SECURE_SETTINGS) ==
            PackageManager.PERMISSION_GRANTED

    /** True when the system is showing the button bar (or two-button mode). */
    fun isButtonNavigationActive(context: Context): Boolean =
        Settings.Secure.getInt(context.contentResolver, NAVIGATION_MODE, 0) != 2

    /**
     * Hides the button bar by switching the system to gestural navigation.
     *
     * @return true when the settings were written. False means the permission
     *   is missing or the platform rejected the write; the caller must not
     *   pretend it worked.
     */
    fun applyHidden(context: Context): Boolean =
        writeNavigationSettings(context, hidden = true)

    /** Restores the 3-button bar. */
    fun applyVisible(context: Context): Boolean =
        writeNavigationSettings(context, hidden = false)

    private fun writeNavigationSettings(context: Context, hidden: Boolean): Boolean {
        if (!hasWriteSecureSettings(context)) return false
        return try {
            Settings.Secure.putInt(
                context.contentResolver,
                NAVIGATION_MODE,
                if (hidden) 2 else 0,
            )
            Settings.Global.putInt(
                context.contentResolver,
                XIAOMI_FORCE_FSG_NAV_BAR,
                if (hidden) 1 else 0,
            )
            true
        } catch (exception: SecurityException) {
            // Permission was revoked between the check and the write.
            false
        } catch (exception: IllegalArgumentException) {
            // Some OEM builds reject unknown settings keys.
            false
        }
    }
}
