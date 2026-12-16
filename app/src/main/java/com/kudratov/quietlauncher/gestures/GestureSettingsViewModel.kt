package com.kudratov.quietlauncher.gestures

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.kudratov.quietlauncher.data.GesturePreferences
import com.kudratov.quietlauncher.data.LauncherApp
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Small state holder for the gesture companion settings. All persistence goes
 * through [com.kudratov.quietlauncher.data.PreferencesRepository]; this class
 * only exposes the current values and the write operations the UI needs.
 */
class GestureSettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val preferencesRepository = (application as LauncherApp).preferencesRepository

    val gesturePreferences: StateFlow<GesturePreferences> =
        preferencesRepository.gesturePreferences.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = GesturePreferences(),
        )

    fun setCompanionEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setGesturePreferences(companionEnabled = enabled)
        }
    }

    fun setEdgeStripWidth(widthDp: Float) {
        viewModelScope.launch {
            preferencesRepository.setGesturePreferences(edgeStripWidthDp = widthDp)
        }
    }

    fun setSensitivity(sensitivity: Float) {
        viewModelScope.launch {
            preferencesRepository.setGesturePreferences(sensitivity = sensitivity)
        }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setGesturePreferences(hapticsEnabled = enabled)
        }
    }

    /**
     * Applies (or reverts) the hidden navigation bar, then stores the choice
     * only if the platform accepted the write.
     *
     * @param onResult called with true when the setting was applied.
     */
    fun setNavBarHidden(hidden: Boolean, onResult: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            val context = getApplication<Application>()
            val applied = if (hidden) {
                NavBarHelper.applyHidden(context)
            } else {
                NavBarHelper.applyVisible(context)
            }
            if (applied) {
                preferencesRepository.setGesturePreferences(navBarHidden = hidden)
            }
            onResult(applied)
        }
    }
}
