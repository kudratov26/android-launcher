package com.kudratov.quietlauncher.data

/**
 * Which visual theme the launcher draws with.
 *
 * Stored by name in DataStore, so new themes can be appended without
 * migrating existing installs.
 */
enum class LauncherThemeId {
    /** Calm, near-monochrome, generous whitespace. The default. */
    QUIET,

    /** Two-tone LCD look inspired by 1990s organisers. */
    RETRO,
}

/** Two-tone palette variants of the Retro LCD theme. */
enum class RetroPalette {
    /** Green-grey phosphor on a dark field. */
    GREEN,

    /** Warm amber on a dark field. */
    AMBER,
}

/** Light/dark override for the whole launcher. */
enum class ThemeMode {
    /** Follow the system setting. */
    SYSTEM,
    LIGHT,
    DARK,
}

/**
 * Everything the theme system needs from storage. Immutable and small, so it
 * can be the state Compose observes directly.
 */
data class ThemePreferences(
    val theme: LauncherThemeId = LauncherThemeId.QUIET,
    val palette: RetroPalette = RetroPalette.GREEN,
    val mode: ThemeMode = ThemeMode.SYSTEM,
)
