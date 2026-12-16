package com.kudratov.quietlauncher.data

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Immutable UI state for the home screen and app drawer.
 *
 * @property visibleApps all launchable apps, minus hidden ones, sorted by label
 * @property essentials the user-curated essentials, resolved in essentials order
 * @property searchResults fuzzy-filtered [visibleApps] for the current query;
 *   empty when the query is blank
 * @property hiddenApps installed apps the user hid, sorted by label
 * @property intention the optional one-line intention for today; blank when unset
 */
data class LauncherUiState(
    val visibleApps: List<InstalledApp> = emptyList(),
    val essentials: List<InstalledApp> = emptyList(),
    val searchResults: List<InstalledApp> = emptyList(),
    val hiddenApps: List<InstalledApp> = emptyList(),
    val intention: String = "",
) {
    val hasSearchResults: Boolean get() = searchResults.isNotEmpty()
    val canOpenDrawer: Boolean get() = visibleApps.isNotEmpty()
}

/**
 * Holds launcher state. Combines the app list (from [AppRepository]) with the
 * essentials and hidden-app preferences (from [PreferencesRepository]) into
 * one StateFlow that Compose collects.
 *
 * Essentials whose package disappeared drop out of the list automatically;
 * the stored preference is left alone so re-installing the app restores it.
 */
class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val appRepository = (application as LauncherApp).appRepository
    private val preferencesRepository = (application as LauncherApp).preferencesRepository

    private val searchQuery = MutableStateFlow("")

    init {
        // Prime the app list when the first UI attaches; package-change
        // broadcasts (PackageChangeReceiver) keep it fresh afterwards.
        appRepository.refresh()
        seedDefaultsIfFirstRun()
    }

    /**
     * On the very first launch, seeds the essentials list with a few sensible
     * defaults (dialer, contacts, settings, browser, messenger). If none of
     * them are installed on this device, nothing is stored and the home
     * screen shows its empty-state message instead.
     *
     * Waits until the app list is non-empty so the first read never races
     * the repository's initial PackageManager query.
     */
    private fun seedDefaultsIfFirstRun() {
        viewModelScope.launch {
            val existing = preferencesRepository.essentials.first()
            if (existing.isNotEmpty()) return@launch

            appRepository.apps
                .first { it.isNotEmpty() }

            val defaults = listOf(
                "com.android.dialer",
                "com.android.contacts",
                "com.android.settings",
                "com.android.chrome",
                "org.mozilla.firefox",
                "com.whatsapp",
                "org.telegram.messenger",
            )
            val installed = appRepository.apps.value
                .filter { it.packageName in defaults }
                .sortedBy { defaults.indexOf(it.packageName) }
                .map { it.packageName }

            if (installed.isNotEmpty()) {
                preferencesRepository.setEssentials(installed)
            }
        }
    }

    val uiState: StateFlow<LauncherUiState> = combine(
        appRepository.apps,
        preferencesRepository.essentials,
        preferencesRepository.hiddenPackages,
        preferencesRepository.intention,
        searchQuery,
    ) { apps, essentials, hidden, intention, query ->
        val visible = apps.filterNot { it.packageName in hidden }

        val essentialsResolved = essentials.mapNotNull { pkg ->
            apps.firstOrNull { it.packageName == pkg }
        }

        val results = if (query.isBlank()) {
            emptyList()
        } else {
            visible.filter { matchesQuery(it.label, query) }
                .sortedBy { it.sortKey }
        }

        LauncherUiState(
            visibleApps = visible,
            essentials = essentialsResolved,
            searchResults = results,
            hiddenApps = hidden.mapNotNull { pkg -> apps.firstOrNull { it.packageName == pkg } }
                .sortedBy { it.sortKey },
            intention = intention,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LauncherUiState(),
    )

    /** Re-reads the installed app list (used after a package-change broadcast). */
    fun refreshApps() {
        appRepository.refresh()
    }

    fun onQueryChange(query: String) {
        searchQuery.update { query }
    }

    fun addEssential(packageName: String) {
        viewModelScope.launch {
            preferencesRepository.addEssential(packageName)
        }
    }

    fun removeEssential(packageName: String) {
        viewModelScope.launch {
            preferencesRepository.removeEssential(packageName)
        }
    }

    /** Persists the one-line intention; an empty string clears it. */
    fun setIntention(text: String) {
        viewModelScope.launch {
            preferencesRepository.setIntention(text)
        }
    }

    fun hide(packageName: String) {
        viewModelScope.launch {
            preferencesRepository.hide(packageName)
        }
    }

    fun unhide(packageName: String) {
        viewModelScope.launch {
            preferencesRepository.unhide(packageName)
        }
    }

    /**
     * Case-insensitive subsequence match: every character of [query] must
     * appear in [label] in order. This is the fuzzy filter behind search —
     * "chr" matches "Chrome", "yt" matches "YouTube".
     */
    private fun matchesQuery(label: String, query: String): Boolean {
        val lowerLabel = label.lowercase()
        val lowerQuery = query.lowercase()
        var index = 0
        for (ch in lowerLabel) {
            if (index < lowerQuery.length && ch == lowerQuery[index]) {
                index++
            }
        }
        return index == lowerQuery.length
    }
}