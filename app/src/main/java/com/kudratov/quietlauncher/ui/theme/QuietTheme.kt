package com.kudratov.quietlauncher.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * The default theme: warm near-monochrome paper tones, a large light clock and
 * text-first lists. Restrained on purpose; it should feel like a quiet page,
 * not a Material demo.
 */
internal object QuietThemeSpec {

    private val lightColors = LauncherColors(
        background = Color(0xFFF7F6F3),
        onBackground = Color(0xFF1C1B1A),
        muted = Color(0xFF5C5954),
        accent = Color(0xFF1C1B1A),
        onAccent = Color(0xFFF7F6F3),
        surface = Color(0xFFF7F6F3),
        surfaceVariant = Color(0xFFEDEBE6),
        onSurface = Color(0xFF1C1B1A),
        outline = Color(0xFF8D8A83),
        glow = Color(0xFF1C1B1A),
    )

    private val darkColors = LauncherColors(
        background = Color(0xFF141311),
        onBackground = Color(0xFFEDEBE6),
        muted = Color(0xFFA8A49C),
        accent = Color(0xFFEDEBE6),
        onAccent = Color(0xFF1C1B1A),
        surface = Color(0xFF141311),
        surfaceVariant = Color(0xFF26241F),
        onSurface = Color(0xFFEDEBE6),
        outline = Color(0xFF6B675F),
        glow = Color(0xFFEDEBE6),
    )

    private val typography = LauncherTypography(
        clock = TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.Light,
            fontSize = 64.sp,
            lineHeight = 68.sp,
        ),
        title = TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.Normal,
            fontSize = 24.sp,
        ),
        section = TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.Medium,
            fontSize = 13.sp,
            letterSpacing = 1.sp,
        ),
        body = TextStyle(
            fontFamily = FontFamily.Default,
            fontSize = 15.sp,
            lineHeight = 23.sp,
        ),
        listItem = TextStyle(
            fontFamily = FontFamily.Default,
            fontSize = 18.sp,
        ),
        caption = TextStyle(
            fontFamily = FontFamily.Default,
            fontSize = 13.sp,
            lineHeight = 19.sp,
        ),
    )

    private val shapes = LauncherShapes(
        button = RoundedCornerShape(8.dp),
        field = RoundedCornerShape(8.dp),
        sheet = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
    )

    val lightSpec = ThemeSpec(
        colors = lightColors,
        typography = typography,
        shapes = shapes,
        dark = false,
    )

    val darkSpec = ThemeSpec(
        colors = darkColors,
        typography = typography,
        shapes = shapes,
        dark = true,
    )

    fun of(dark: Boolean): ThemeSpec = if (dark) darkSpec else lightSpec
}
