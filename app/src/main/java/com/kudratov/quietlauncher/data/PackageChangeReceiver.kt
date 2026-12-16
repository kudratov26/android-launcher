package com.kudratov.quietlauncher.data

import android.annotation.SuppressLint
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Static receiver for package add/remove/change broadcasts (declared in the
 * manifest). A package change wakes the process and triggers a re-read of
 * the launchable app list, so the home screen and drawer stay accurate after
 * installs, uninstalls or updates — even when the launcher was not running.
 *
 * The UnsafeProtectedBroadcastReceiver lint check is suppressed deliberately:
 * these are protected system broadcasts that only the platform can send, the
 * receiver is exported=false, and it performs no sensitive work — it only
 * re-reads the public app list.
 */
@SuppressLint("UnsafeProtectedBroadcastReceiver")
class PackageChangeReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val repository = runCatching {
            (context.applicationContext as LauncherApp).appRepository
        }.getOrNull() ?: return

        // Broadcast delivery runs on the main thread; the repository's own
        // scope does the (slow) PackageManager query off it.
        CoroutineScope(SupervisorJob() + Dispatchers.Default).launch {
            repository.refresh()
        }
    }
}