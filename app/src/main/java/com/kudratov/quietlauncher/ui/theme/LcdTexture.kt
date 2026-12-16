package com.kudratov.quietlauncher.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * The Retro theme's screen texture: faint horizontal scanlines over a sparse
 * vertical grid, drawn with the canvas so no image assets are needed.
 *
 * It sits behind the content and has no pointer input, so it never eats taps.
 * The alphas are deliberately tiny: the texture should be noticed only when
 * looked for.
 */
@Composable
fun LcdTexture(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val scanlineGap = 3.dp.toPx()
        val gridGap = 24.dp.toPx()
        val hairline = 1.dp.toPx()

        var y = 0f
        while (y < size.height) {
            drawLine(
                color = color.copy(alpha = 0.05f),
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = hairline,
            )
            y += scanlineGap
        }

        var x = 0f
        while (x < size.width) {
            drawLine(
                color = color.copy(alpha = 0.025f),
                start = Offset(x, 0f),
                end = Offset(x, size.height),
                strokeWidth = hairline,
            )
            x += gridGap
        }
    }
}
