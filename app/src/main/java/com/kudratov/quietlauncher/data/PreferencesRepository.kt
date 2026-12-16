package com.kudratov.quietlauncher.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.preferencesDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "quiet_launcher_prefs",
)

/**
 * DataStore-backed persistence for launcher preferences:
 *  - the user-curated essentials list (ordered by package name for stability)
 *  - the set of hidden apps, excluded from home and drawer
 *
 * Package names are stored as a string set; the UI re-resolves them against
 * the live app list, so essentials that no longer exist simply drop out.
 */
class PreferencesRepository(context: Context) {

    private val dataStore = context.applicationContext.preferencesDataStore

    val essentials: Flow<Set<String>> =
        dataStore.data.map { it[KEY_ESSENTIALS].orEmpty() }

    val hiddenPackages: Flow<Set<String>> =
        dataStore.data.map { it[KEY_HIDDEN_PACKAGES].orEmpty() }

    /** Replaces the essentials list with [packages], preserving the given order. */
    suspend fun setEssentials(packages: List<String>) {
        dataStore.edit { prefs ->
            prefs[KEY_ESSENTIALS] = packages.toSet()
        }
    }

    /** Adds [packageName] to the essentials list, ignoring duplicates. */
    suspend fun addEssential(packageName: String) {
        dataStore.edit { prefs ->
            val current = prefs[KEY_ESSENTIALS].orEmpty()
            prefs[KEY_ESSENTIALS] = current + packageName
        }
    }

    /** Removes [packageName] from the essentials list. */
    suspend fun removeEssential(packageName: String) {
        dataStore.edit { prefs ->
            val current = prefs[KEY_ESSENTIALS].orEmpty()
            prefs[KEY_ESSENTIALS] = current - packageName
        }
    }

    /** Hides [packageName] from home and drawer. */
    suspend fun hide(packageName: String) {
        dataStore.edit { prefs ->
            val current = prefs[KEY_HIDDEN_PACKAGES].orEmpty()
            prefs[KEY_HIDDEN_PACKAGES] = current + packageName
        }
    }

    /** Unhides [packageName]. */
    suspend fun unhide(packageName: String) {
        dataStore.edit { prefs ->
            val current = prefs[KEY_HIDDEN_PACKAGES].orEmpty()
            prefs[KEY_HIDDEN_PACKAGES] = current - packageName
        }
    }

    /** Reads the current hidden set once; used by tests and one-off UI reads. */
    suspend fun hiddenPackagesOnce(): Set<String> = hiddenPackages.first()

    private companion object {
        val KEY_ESSENTIALS = stringSetPreferencesKey("essentials")
        val KEY_HIDDEN_PACKAGES = stringSetPreferencesKey("hidden_packages")
    }
}