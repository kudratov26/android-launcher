package com.kudratov.quietlauncher.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * The launcher's semantic colour roles. Screens read these through
 * [LauncherTheme.colors] instead of hard-coding hex values, so a new theme only
 * has to provide one instance of this class.
 */
@Immutable
data class LauncherColors(
    val background: Color,
    val onBackground: Color,
    /** Secondary text: dates, hints, section labels. */
    val muted: Color,
    val accent: Color,
    val onAccent: Color,
    val surface: Color,
    val surfaceVariant: Color,
    val onSurface: Color,
    val outline: Color,
    /** Colour used for the LCD texture and other decorative marks. */
    val glow: Color,
)

/**
 * Type ramp. Only the styles the launcher actually uses are named, which keeps
 * a theme definition small and honest.
 */
@Immutable
data class LauncherTypography(
    val clock: TextStyle,
    val title: TextStyle,
    val section: TextStyle,
    val body: TextStyle,
    val listItem: TextStyle,
    val caption: TextStyle,
)

/** Layout rhythm shared by every screen. */
@Immutable
data class LauncherSpacing(
    val screenHorizontal: Dp = 24.dp,
    val screenVertical: Dp = 32.dp,
    val sectionGap: Dp = 32.dp,
    val itemGap: Dp = 8.dp,
)

/** Corner treatments; the Retro theme squares everything off. */
@Immutable
data class LauncherShapes(
    val button: CornerBasedShape,
    val field: CornerBasedShape,
    val sheet: CornerBasedShape,
)

internal val LocalLauncherColors = staticCompositionLocalOf { QuietThemeSpec.lightSpec.colors }
internal val LocalLauncherTypography = staticCompositionLocalOf { QuietThemeSpec.lightSpec.typography }
internal val LocalLauncherSpacing = staticCompositionLocalOf { LauncherSpacing() }
internal val LocalLauncherShapes = staticCompositionLocalOf { QuietThemeSpec.lightSpec.shapes }

/**
 * Access point for the current theme values, mirroring MaterialTheme:
 *
 *     Text("Essentials", style = LauncherTheme.typography.section,
 *          color = LauncherTheme.colors.muted)
 */
object LauncherTheme {
    val colors: LauncherColors
        @Composable get() = LocalLauncherColors.current

    val typography: LauncherTypography
        @Composable get() = LocalLauncherTypography.current

    val spacing: LauncherSpacing
        @Composable get() = LocalLauncherSpacing.current

    val shapes: LauncherShapes
        @Composable get() = LocalLauncherShapes.current
}
