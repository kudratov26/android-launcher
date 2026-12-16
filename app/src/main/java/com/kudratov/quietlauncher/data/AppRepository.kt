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
 * Reads launchable apps from the PackageManager and exposes them as a
 * StateFlow so the UI can react to install/uninstall/update changes.
 *
 * The query is filtered to apps that declare a MAIN/LAUNCHER activity, which
 * is exactly what a launcher home screen and app drawer need.
 *
 * Package add/remove/change broadcasts are declared as a static receiver in
 * the manifest ([PackageChangeReceiver]); it calls [refresh] directly, so the
 * list stays fresh even when the process is started just for the broadcast.
 */
class AppRepository(context: Context) {

    private val appContext = context.applicationContext
    private val packageManager: PackageManager = appContext.packageManager

    private val _apps = MutableStateFlow<List<InstalledApp>>(emptyList())
    val apps: StateFlow<List<InstalledApp>> = _apps.asStateFlow()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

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
                if (packageName == appContext.packageName) return@mapNotNull null

                val label = resolve.loadLabel(packageManager)?.toString()
                    ?: activityInfo.nonLocalizedLabel?.toString()
                    ?: packageName

                val launchIntent = packageManager.getLaunchIntentForPackage(packageName)
                    ?: return@mapNotNull null

                InstalledApp(
                    packageName = packageName,
                    label = label,
                    launchIntent = launchIntent,
                    icon = runCatching {
                        resolve.loadIcon(packageManager)
                    }.getOrNull(),
                )
            }.sortedBy { it.sortKey }

            _apps.value = apps
        }
    }
}