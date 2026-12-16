package com.kudratov.quietlauncher.data

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

/**
 * Holds launcher state for the home screen. Exposes the installed-app list
 * from [AppRepository] as a StateFlow so Compose can collect it.
 */
class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val appRepository = AppRepository(application)

    val apps: StateFlow<List<InstalledApp>> = appRepository.apps
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    fun refreshApps() {
        appRepository.refresh()
    }
}