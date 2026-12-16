package com.kudratov.quietlauncher.data

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * A launchable app as discovered from the PackageManager.
 *
 * @param packageName the app's package name
 * @param label the user-visible app name
 * @param launchIntent the intent to launch the app's main activity
 */
data class InstalledApp(
    val packageName: String,
    val label: String,
    val launchIntent: Intent,
)

/**
 * Reads launchable apps from the PackageManager and exposes them as a
 * StateFlow so the UI can react to install/uninstall changes.
 *
 * The query is filtered to apps that declare a MAIN/LAUNCHER activity, which
 * is exactly what a launcher home screen and app drawer need.
 */
class AppRepository(private val context: Context) {

    private val packageManager: PackageManager = context.packageManager

    private val _apps = MutableStateFlow<List<InstalledApp>>(emptyList())
    val apps: StateFlow<List<InstalledApp>> = _apps.asStateFlow()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    init {
        refresh()
    }

    /** Re-reads the launchable apps from the PackageManager. */
    fun refresh() {
        scope.launch {
            val launchable = packageManager.queryIntentActivities(
                Intent(Intent.ACTION_MAIN).apply {
                    addCategory(Intent.CATEGORY_LAUNCHER)
                },
                0,
            )

            val apps = launchable.mapNotNull { resolve ->
                val activityInfo = resolve.activityInfo ?: return@mapNotNull null
                val packageName = activityInfo.packageName

                // Skip our own launcher so the home screen stays clean.
                if (packageName == context.packageName) return@mapNotNull null

                val label = resolve.loadLabel(packageManager)?.toString()
                    ?: activityInfo.nonLocalizedLabel?.toString()
                    ?: packageName

                val launchIntent = packageManager.getLaunchIntentForPackage(packageName)
                    ?: return@mapNotNull null

                InstalledApp(
                    packageName = packageName,
                    label = label,
                    launchIntent = launchIntent,
                )
            }.sortedBy { it.label.lowercase() }

            _apps.value = apps
        }
    }
}