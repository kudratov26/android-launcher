package com.kudratov.quietlauncher.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * Quiet, calm palette. Fewer-inspired: near-monochrome, no accent shouting
 * for attention. The optional retro LCD theme (milestone 3) will layer on
 * top of this.
 */

// Light: warm paper white, soft ink.
private val QuietLightColors = lightColorScheme(
    primary = Color(0xFF1C1B1A),
    onPrimary = Color(0xFFF7F6F3),
    secondary = Color(0xFF5C5954),
    onSecondary = Color(0xFFF7F6F3),
    background = Color(0xFFF7F6F3),
    onBackground = Color(0xFF1C1B1A),
    surface = Color(0xFFF7F6F3),
    onSurface = Color(0xFF1C1B1A),
    surfaceVariant = Color(0xFFEDEBE6),
    onSurfaceVariant = Color(0xFF5C5954),
    outline = Color(0xFF8D8A83),
)

// Dark: deep warm gray, soft off-white.
private val QuietDarkColors = darkColorScheme(
    primary = Color(0xFFEDEBE6),
    onPrimary = Color(0xFF1C1B1A),
    secondary = Color(0xFFA8A49C),
    onSecondary = Color(0xFF1C1B1A),
    background = Color(0xFF141311),
    onBackground = Color(0xFFEDEBE6),
    surface = Color(0xFF141311),
    onSurface = Color(0xFFEDEBE6),
    surfaceVariant = Color(0xFF26241F),
    onSurfaceVariant = Color(0xFFA8A49C),
    outline = Color(0xFF6B675F),
)

@Composable
fun QuietLauncherTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) QuietDarkColors else QuietLightColors

    MaterialTheme(
        colorScheme = colorScheme,
        content = content,
    )
}