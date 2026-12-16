package com.kudratov.quietlauncher.data

import android.content.Intent
import android.graphics.drawable.Drawable

/**
 * A launchable app as discovered from the PackageManager.
 *
 * @param packageName the app's package name
 * @param label the user-visible app name
 * @param launchIntent the intent to launch the app's main activity
 * @param icon the app's launcher icon, or null if it could not be loaded
 */
data class InstalledApp(
    val packageName: String,
    val label: String,
    val launchIntent: Intent,
    val icon: Drawable? = null,
) {
    /**
     * The string the UI sorts and groups by: the label with case and
     * whitespace ignored, so "YouTube" and "Signal" land in a predictable
     * place in the alphabet index.
     */
    val sortKey: String = label.lowercase().trim()
}