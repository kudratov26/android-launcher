package com.kudratov.quietlauncher.ui.theme

import androidx.compose.ui.text.font.FontFamily
import com.kudratov.quietlauncher.data.LauncherThemeId
import com.kudratov.quietlauncher.data.RetroPalette
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** The theme resolver is pure, so its palette wiring is unit-testable. */
class ThemeResolutionTest {

    @Test
    fun quietThemeIsTheDefaultLook() {
        val spec = resolveThemeSpec(LauncherThemeId.QUIET, RetroPalette.GREEN, dark = false)

        assertEquals(QuietThemeSpec.lightSpec.colors, spec.colors)
        assertEquals(FontFamily.Default, spec.typography.clock.fontFamily)
    }

    @Test
    fun retroThemeUsesMonospaceType() {
        val spec = resolveThemeSpec(LauncherThemeId.RETRO, RetroPalette.GREEN, dark = true)

        assertEquals(FontFamily.Monospace, spec.typography.clock.fontFamily)
        assertTrue(spec.dark)
    }

    @Test
    fun retroPalettesAreDistinct() {
        val green = resolveThemeSpec(LauncherThemeId.RETRO, RetroPalette.GREEN, dark = true)
        val amber = resolveThemeSpec(LauncherThemeId.RETRO, RetroPalette.AMBER, dark = true)

        assertNotEquals(green.colors.background, amber.colors.background)
        assertNotEquals(green.colors.onBackground, amber.colors.onBackground)
    }

    @Test
    fun lightAndDarkVariantsDiffer() {
        val light = resolveThemeSpec(LauncherThemeId.QUIET, RetroPalette.GREEN, dark = false)
        val dark = resolveThemeSpec(LauncherThemeId.QUIET, RetroPalette.GREEN, dark = true)

        assertNotEquals(light.colors.background, dark.colors.background)
    }
}
