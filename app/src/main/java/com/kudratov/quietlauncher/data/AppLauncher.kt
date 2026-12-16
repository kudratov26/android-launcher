package com.kudratov.quietlauncher.data

import android.content.ActivityNotFoundException
import android.content.Context
import android.util.Log

/**
 * Launches apps by their launch intent and handles the case where the package
 * was removed while its row was still on screen: the launch simply fails
 * silently (logged) instead of crashing the launcher.
 */
object AppLauncher {

    private const val TAG = "AppLauncher"

    /**
     * Launches [app]'s main activity. Returns false when the app is gone or
     * its launch intent is unresolvable. Never throws.
     */
    fun launch(context: Context, app: InstalledApp): Boolean {
        return try {
            context.startActivity(app.launchIntent)
            true
        } catch (_: ActivityNotFoundException) {
            // Package was removed or disabled since the list was built.
            Log.w(TAG, "App no longer launchable: ${app.packageName}")
            false
        } catch (e: SecurityException) {
            // Defensive: a launch intent should never need a special permission.
            Log.w(TAG, "Could not launch ${app.packageName}", e)
            false
        }
    }
}