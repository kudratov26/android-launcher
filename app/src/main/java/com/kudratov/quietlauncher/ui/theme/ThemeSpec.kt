package com.kudratov.quietlauncher.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import com.kudratov.quietlauncher.data.LauncherThemeId
import com.kudratov.quietlauncher.data.RetroPalette

/**
 * A fully resolved theme: the launcher tokens plus the Material 3 objects the
 * built-in components (text fields, bottom sheets, buttons) need.
 *
 * Resolution is a pure function of (theme, palette, dark) so it can be unit
 * tested without a Compose runtime.
 */
@Immutable
internal data class ThemeSpec(
    val colors: LauncherColors,
    val typography: LauncherTypography,
    val shapes: LauncherShapes,
    val dark: Boolean,
    val spacing: LauncherSpacing = LauncherSpacing(),
) {
    val materialColorScheme: ColorScheme
        get() = colors.toColorScheme(dark)

    val materialTypography: Typography
        get() = Typography(
            displayLarge = typography.clock,
            headlineLarge = typography.title,
            titleMedium = typography.section,
            bodyLarge = typography.body,
            bodyMedium = typography.listItem,
            bodySmall = typography.caption,
            labelLarge = typography.section,
            labelMedium = typography.caption,
        )

    val materialShapes: Shapes
        get() = Shapes(
            extraSmall = shapes.button,
            small = shapes.button,
            medium = shapes.field,
            large = shapes.sheet,
            extraLarge = shapes.sheet,
        )
}

/** Picks the right palette for the stored theme settings. */
internal fun resolveThemeSpec(
    theme: LauncherThemeId,
    palette: RetroPalette,
    dark: Boolean,
): ThemeSpec = when (theme) {
    LauncherThemeId.QUIET -> QuietThemeSpec.of(dark)
    LauncherThemeId.RETRO -> RetroThemeSpec.of(palette, dark)
}

/**
 * Maps the launcher's semantic colours onto Material 3's scheme. The surface
 * container roles are set too, otherwise a bottom sheet or text field would
 * fall back to Material's neutral defaults and break the theme.
 */
private fun LauncherColors.toColorScheme(dark: Boolean): ColorScheme {
    val base = if (dark) {
        darkColorScheme(background = background, onBackground = onBackground)
    } else {
        lightColorScheme(background = background, onBackground = onBackground)
    }
    return base.copy(
        primary = accent,
        onPrimary = onAccent,
        secondary = muted,
        onSecondary = background,
        surface = surface,
        onSurface = onSurface,
        surfaceVariant = surfaceVariant,
        onSurfaceVariant = muted,
        outline = outline,
        outlineVariant = outline,
        surfaceContainerLowest = background,
        surfaceContainerLow = surface,
        surfaceContainer = surfaceVariant,
        surfaceContainerHigh = surfaceVariant,
        surfaceContainerHighest = surfaceVariant,
        inverseSurface = onBackground,
        inverseOnSurface = background,
        inversePrimary = accent,
    )
}
