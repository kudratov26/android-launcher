package com.kudratov.quietlauncher.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kudratov.quietlauncher.data.LauncherThemeId
import com.kudratov.quietlauncher.data.RetroPalette
import com.kudratov.quietlauncher.data.ThemeMode

/**
 * The single entry point for theming: resolves the requested theme and
 * provides its colours, type, spacing and shapes through CompositionLocals
 * (see [LauncherTheme]) as well as a matching Material 3 theme for stock
 * components.
 *
 * In Retro mode a faint LCD texture is drawn behind the content.
 */
@Composable
fun LauncherTheme(
    theme: LauncherThemeId = LauncherThemeId.QUIET,
    palette: RetroPalette = RetroPalette.GREEN,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val spec = remember(theme, palette, darkTheme) {
        resolveThemeSpec(theme, palette, darkTheme)
    }

    CompositionLocalProvider(
        LocalLauncherColors provides spec.colors,
        LocalLauncherTypography provides spec.typography,
        LocalLauncherSpacing provides spec.spacing,
        LocalLauncherShapes provides spec.shapes,
    ) {
        MaterialTheme(
            colorScheme = spec.materialColorScheme,
            typography = spec.materialTypography,
            shapes = spec.materialShapes,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(spec.colors.background),
            ) {
                if (theme == LauncherThemeId.RETRO) {
                    LcdTexture(color = spec.colors.glow)
                }
                content()
            }
        }
    }
}

/**
 * Preference-aware wrapper used by every activity: reads the stored theme,
 * palette and light/dark mode, then applies [LauncherTheme].
 *
 * Because the theme view model is scoped to the activity, changing a setting
 * on the settings screen re-themes it without a restart.
 */
@Composable
fun QuietLauncherTheme(
    themeViewModel: ThemeViewModel = viewModel(),
    content: @Composable () -> Unit,
) {
    val preferences by themeViewModel.themePreferences.collectAsState()
    val darkTheme = when (preferences.mode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    LauncherTheme(
        theme = preferences.theme,
        palette = preferences.palette,
        darkTheme = darkTheme,
        content = content,
    )
}
