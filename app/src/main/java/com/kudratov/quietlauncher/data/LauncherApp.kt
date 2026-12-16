package com.kudratov.quietlauncher.data

import android.app.Application

/**
 * Process-wide singletons for the launcher. The repositories are cheap and
 * stateless apart from their flows, so one instance per process is enough:
 * the home screen and the settings screen must agree on the same essentials
 * and hidden-app data.
 */
class LauncherApp : Application() {

    override fun onCreate() {
        super.onCreate()
        instance = this
    }

    val appRepository: AppRepository by lazy { AppRepository(this) }
    val preferencesRepository: PreferencesRepository by lazy { PreferencesRepository(this) }

    companion object {
        lateinit var instance: LauncherApp
            private set
    }
}