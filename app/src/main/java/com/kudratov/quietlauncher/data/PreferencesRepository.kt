package com.kudratov.quietlauncher.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

/**
 * The gesture companion's user-tunable settings.
 *
 * @property companionEnabled master switch for the edge-gesture companion.
 *   Off by default: enabling it needs the accessibility permission, which the
 *   user must grant deliberately.
 * @property edgeStripWidthDp width in dp of the invisible touch strips along
 *   each screen edge.
 * @property sensitivity higher is more forgiving of short, imprecise swipes.
 * @property hapticsEnabled short vibration when a gesture is recognised.
 * @property navBarHidden the "keep the button bar hidden" switch, which needs
 *   WRITE_SECURE_SETTINGS to do anything.
 */
data class GesturePreferences(
    val companionEnabled: Boolean = false,
    val edgeStripWidthDp: Float = 16f,
    val sensitivity: Float = 0.5f,
    val hapticsEnabled: Boolean = true,
    val navBarHidden: Boolean = false,
)

private val Context.preferencesDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "quiet_launcher_prefs",
)

/**
 * DataStore-backed persistence for launcher preferences:
 *  - the user-curated essentials list (ordered by package name for stability)
 *  - the set of hidden apps, excluded from home and drawer
 *  - the gesture companion settings
 *  - the visual theme, its palette and light/dark mode
 *  - the optional one-line daily intention
 *  - the first-run onboarding flag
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

    val gesturePreferences: Flow<GesturePreferences> = dataStore.data.map { prefs ->
        GesturePreferences(
            companionEnabled = prefs[KEY_COMPANION_ENABLED] ?: false,
            edgeStripWidthDp = prefs[KEY_EDGE_STRIP_WIDTH] ?: DEFAULT_EDGE_STRIP_WIDTH_DP,
            sensitivity = prefs[KEY_SENSITIVITY] ?: DEFAULT_SENSITIVITY,
            hapticsEnabled = prefs[KEY_HAPTICS_ENABLED] ?: true,
            navBarHidden = prefs[KEY_NAV_BAR_HIDDEN] ?: false,
        )
    }

    val onboardingCompleted: Flow<Boolean> =
        dataStore.data.map { it[KEY_ONBOARDING_COMPLETED] ?: false }

    /** The theme, palette and light/dark choice, with defaults for a fresh install. */
    val themePreferences: Flow<ThemePreferences> = dataStore.data.map { prefs ->
        ThemePreferences(
            theme = prefs[KEY_THEME]?.toThemeId() ?: LauncherThemeId.QUIET,
            palette = prefs[KEY_RETRO_PALETTE]?.toRetroPalette() ?: RetroPalette.GREEN,
            mode = prefs[KEY_THEME_MODE]?.toThemeMode() ?: ThemeMode.SYSTEM,
        )
    }

    /** The optional one-line intention shown under the clock; blank when unset. */
    val intention: Flow<String> =
        dataStore.data.map { it[KEY_INTENTION].orEmpty() }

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

    /**
     * Updates the gesture companion settings. Each argument defaults to
     * "leave unchanged", so a slider can write just its own value.
     */
    suspend fun setGesturePreferences(
        companionEnabled: Boolean? = null,
        edgeStripWidthDp: Float? = null,
        sensitivity: Float? = null,
        hapticsEnabled: Boolean? = null,
        navBarHidden: Boolean? = null,
    ) {
        dataStore.edit { prefs ->
            companionEnabled?.let { prefs[KEY_COMPANION_ENABLED] = it }
            edgeStripWidthDp?.let { prefs[KEY_EDGE_STRIP_WIDTH] = it }
            sensitivity?.let { prefs[KEY_SENSITIVITY] = it }
            hapticsEnabled?.let { prefs[KEY_HAPTICS_ENABLED] = it }
            navBarHidden?.let { prefs[KEY_NAV_BAR_HIDDEN] = it }
        }
    }

    /** Updates the theme settings; each argument defaults to "leave unchanged". */
    suspend fun setThemePreferences(
        theme: LauncherThemeId? = null,
        palette: RetroPalette? = null,
        mode: ThemeMode? = null,
    ) {
        dataStore.edit { prefs ->
            theme?.let { prefs[KEY_THEME] = it.name }
            palette?.let { prefs[KEY_RETRO_PALETTE] = it.name }
            mode?.let { prefs[KEY_THEME_MODE] = it.name }
        }
    }

    suspend fun setIntention(text: String) {
        dataStore.edit { prefs -> prefs[KEY_INTENTION] = text.trim() }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        dataStore.edit { prefs -> prefs[KEY_ONBOARDING_COMPLETED] = completed }
    }

    suspend fun onboardingCompletedOnce(): Boolean = onboardingCompleted.first()

    companion object {
        const val DEFAULT_EDGE_STRIP_WIDTH_DP = 16f
        const val DEFAULT_SENSITIVITY = 0.5f

        /** Bounds shared with the settings UI so a slider cannot go outside. */
        const val MIN_EDGE_STRIP_WIDTH_DP = 8f
        const val MAX_EDGE_STRIP_WIDTH_DP = 24f

        private val KEY_ESSENTIALS = stringSetPreferencesKey("essentials")
        private val KEY_HIDDEN_PACKAGES = stringSetPreferencesKey("hidden_packages")
        private val KEY_COMPANION_ENABLED = booleanPreferencesKey("gesture_companion_enabled")
        private val KEY_EDGE_STRIP_WIDTH = floatPreferencesKey("gesture_edge_strip_width_dp")
        private val KEY_SENSITIVITY = floatPreferencesKey("gesture_sensitivity")
        private val KEY_HAPTICS_ENABLED = booleanPreferencesKey("gesture_haptics_enabled")
        private val KEY_NAV_BAR_HIDDEN = booleanPreferencesKey("gesture_nav_bar_hidden")
        private val KEY_ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        private val KEY_THEME = stringPreferencesKey("theme_id")
        private val KEY_RETRO_PALETTE = stringPreferencesKey("retro_palette")
        private val KEY_THEME_MODE = stringPreferencesKey("theme_mode")
        private val KEY_INTENTION = stringPreferencesKey("daily_intention")

        // Stored enum names are untrusted (older installs, manual edits), so
        // an unknown value falls back to the default instead of crashing.
        private fun String.toThemeId(): LauncherThemeId =
            LauncherThemeId.entries.firstOrNull { it.name == this } ?: LauncherThemeId.QUIET

        private fun String.toRetroPalette(): RetroPalette =
            RetroPalette.entries.firstOrNull { it.name == this } ?: RetroPalette.GREEN

        private fun String.toThemeMode(): ThemeMode =
            ThemeMode.entries.firstOrNull { it.name == this } ?: ThemeMode.SYSTEM
    }
}
