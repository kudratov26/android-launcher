package com.kudratov.quietlauncher.ui.theme

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.kudratov.quietlauncher.data.LauncherApp
import com.kudratov.quietlauncher.data.LauncherThemeId
import com.kudratov.quietlauncher.data.RetroPalette
import com.kudratov.quietlauncher.data.ThemeMode
import com.kudratov.quietlauncher.data.ThemePreferences
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Exposes the persisted theme settings to Compose and writes changes back
 * through [com.kudratov.quietlauncher.data.PreferencesRepository].
 *
 * One instance is shared by an activity's theme wrapper and its settings UI,
 * so a change re-themes the screen immediately.
 */
class ThemeViewModel(application: Application) : AndroidViewModel(application) {

    private val preferencesRepository = (application as LauncherApp).preferencesRepository

    val themePreferences: StateFlow<ThemePreferences> =
        preferencesRepository.themePreferences.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ThemePreferences(),
        )

    fun setTheme(theme: LauncherThemeId) {
        viewModelScope.launch { preferencesRepository.setThemePreferences(theme = theme) }
    }

    fun setPalette(palette: RetroPalette) {
        viewModelScope.launch { preferencesRepository.setThemePreferences(palette = palette) }
    }

    fun setMode(mode: ThemeMode) {
        viewModelScope.launch { preferencesRepository.setThemePreferences(mode = mode) }
    }
}
