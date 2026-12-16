package com.kudratov.quietlauncher.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kudratov.quietlauncher.data.RetroPalette

/**
 * The Retro LCD theme, inspired by 1990s organisers: a two-tone display,
 * monospace type and square, pixel-like frames. The scanline texture is drawn
 * in [LcdTexture]; this object only owns the palette and type.
 *
 * "Light" and "dark" here mean a backlit pale LCD versus the classic dark
 * display, not a generic Material inversion.
 */
internal object RetroThemeSpec {

    private val greenDark = LauncherColors(
        background = Color(0xFF0E1A10),
        onBackground = Color(0xFFA8D96B),
        muted = Color(0xFF6F9550),
        accent = Color(0xFFC7F28A),
        onAccent = Color(0xFF0E1A10),
        surface = Color(0xFF122016),
        surfaceVariant = Color(0xFF1A2C1E),
        onSurface = Color(0xFFA8D96B),
        outline = Color(0xFF2C4530),
        glow = Color(0xFFA8D96B),
    )

    private val greenLight = LauncherColors(
        background = Color(0xFFDDE8C8),
        onBackground = Color(0xFF1C2E14),
        muted = Color(0xFF4A5E3A),
        accent = Color(0xFF2F4A1E),
        onAccent = Color(0xFFE8F0D8),
        surface = Color(0xFFE8F0D8),
        surfaceVariant = Color(0xFFD0DCB8),
        onSurface = Color(0xFF1C2E14),
        outline = Color(0xFF9DB488),
        glow = Color(0xFF2F4A1E),
    )

    private val amberDark = LauncherColors(
        background = Color(0xFF1A1206),
        onBackground = Color(0xFFFFB000),
        muted = Color(0xFFB47E18),
        accent = Color(0xFFFFC94A),
        onAccent = Color(0xFF1A1206),
        surface = Color(0xFF211806),
        surfaceVariant = Color(0xFF2A1F0A),
        onSurface = Color(0xFFFFB000),
        outline = Color(0xFF4A3510),
        glow = Color(0xFFFFB000),
    )

    private val amberLight = LauncherColors(
        background = Color(0xFFF2E4C0),
        onBackground = Color(0xFF2A1C05),
        muted = Color(0xFF6E5420),
        accent = Color(0xFF7A4E00),
        onAccent = Color(0xFFF7EDD2),
        surface = Color(0xFFF7EDD2),
        surfaceVariant = Color(0xFFE8D8AE),
        onSurface = Color(0xFF2A1C05),
        outline = Color(0xFFC4A86A),
        glow = Color(0xFF7A4E00),
    )

    /** Monospace throughout; the clock gets extra tracking so digits breathe. */
    private val typography = LauncherTypography(
        clock = TextStyle(
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Normal,
            fontSize = 64.sp,
            lineHeight = 68.sp,
            letterSpacing = 2.sp,
        ),
        title = TextStyle(
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Medium,
            fontSize = 24.sp,
            letterSpacing = 1.sp,
        ),
        section = TextStyle(
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Medium,
            fontSize = 13.sp,
            letterSpacing = 2.sp,
        ),
        body = TextStyle(
            fontFamily = FontFamily.Monospace,
            fontSize = 15.sp,
            lineHeight = 23.sp,
        ),
        listItem = TextStyle(
            fontFamily = FontFamily.Monospace,
            fontSize = 17.sp,
        ),
        caption = TextStyle(
            fontFamily = FontFamily.Monospace,
            fontSize = 12.sp,
            lineHeight = 18.sp,
        ),
    )

    private val shapes = LauncherShapes(
        button = RoundedCornerShape(0.dp),
        field = RoundedCornerShape(0.dp),
        sheet = RoundedCornerShape(0.dp),
    )

    fun of(palette: RetroPalette, dark: Boolean): ThemeSpec {
        val colors = when (palette) {
            RetroPalette.GREEN -> if (dark) greenDark else greenLight
            RetroPalette.AMBER -> if (dark) amberDark else amberLight
        }
        return ThemeSpec(
            colors = colors,
            typography = typography,
            shapes = shapes,
            dark = dark,
        )
    }
}
