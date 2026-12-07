package com.rafiq.quran.ui.theme

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class QuranPaletteTest {
    @Test
    fun lightPaletteUsesApprovedBrandAnchorsAndReadableSemanticPairs() {
        val p = quranPaletteFor(dark = false)

        assertEqualsColor(0xFFF4EBDD, p.bg)
        assertEqualsColor(0xFF173D32, p.green)
        assertEqualsColor(0xFFB59659, p.brandGold)
        assertEqualsColor(0xFF292923, p.text)
        assertTextContrast(p.text, p.bg)
        assertTextContrast(p.text, p.card)
        assertTextContrast(p.muted, p.bg)
        assertTextContrast(p.muted, p.card)
        assertTextContrast(p.gold, p.bg)
        assertTextContrast(p.gold, p.chip)
        assertTextContrast(p.onGreen, p.green)
        assertTextContrast(p.onGold, p.brandGold)
        assertTextContrast(p.disabledText, p.disabled)
        assertTextContrast(p.text, p.selected)
        assertTextContrast(p.onError, p.error)
        assertTextContrast(p.onErrorContainer, p.errorContainer)
        assertNonTextContrast(p.border, p.card)
        assertNonTextContrast(p.focus, p.bg)
    }

    @Test
    fun darkPaletteUsesApprovedBrandAnchorsAndReadableSemanticPairs() {
        val p = quranPaletteFor(dark = true)

        assertEqualsColor(0xFFF4EBDD, p.text)
        assertEqualsColor(0xFF173D32, p.green)
        assertEqualsColor(0xFFB59659, p.brandGold)
        assertEqualsColor(0xFF292923, p.card)
        assertTextContrast(p.text, p.bg)
        assertTextContrast(p.text, p.card)
        assertTextContrast(p.muted, p.bg)
        assertTextContrast(p.muted, p.card)
        assertTextContrast(p.gold, p.bg)
        assertTextContrast(p.gold, p.card)
        assertTextContrast(p.onGreen, p.green)
        assertTextContrast(p.onGold, p.brandGold)
        assertTextContrast(p.disabledText, p.disabled)
        assertTextContrast(p.text, p.selected)
        assertTextContrast(p.onError, p.error)
        assertTextContrast(p.onErrorContainer, p.errorContainer)
        assertNonTextContrast(p.border, p.card)
        assertNonTextContrast(p.focus, p.bg)
    }

    private fun assertEqualsColor(expected: Long, actual: Color) {
        val expectedRed = ((expected shr 16) and 0xFF) / 255f
        val expectedGreen = ((expected shr 8) and 0xFF) / 255f
        val expectedBlue = (expected and 0xFF) / 255f
        assertEquals(expectedRed, actual.red, 0.0001f)
        assertEquals(expectedGreen, actual.green, 0.0001f)
        assertEquals(expectedBlue, actual.blue, 0.0001f)
    }

    private fun assertTextContrast(foreground: Color, background: Color) {
        assertTrue(
            "Text contrast ${contrastRatio(foreground, background)}:1 is below 4.5:1",
            contrastRatio(foreground, background) >= 4.5
        )
    }

    private fun assertNonTextContrast(foreground: Color, background: Color) {
        assertTrue(
            "Non-text contrast ${contrastRatio(foreground, background)}:1 is below 3:1",
            contrastRatio(foreground, background) >= 3.0
        )
    }

    private fun contrastRatio(first: Color, second: Color): Double {
        fun linear(value: Float): Double {
            val channel = value.toDouble()
            return if (channel <= 0.04045) channel / 12.92
            else Math.pow((channel + 0.055) / 1.055, 2.4)
        }
        fun luminance(color: Color): Double =
            0.2126 * linear(color.red) +
                0.7152 * linear(color.green) +
                0.0722 * linear(color.blue)

        val values = listOf(luminance(first), luminance(second)).sortedDescending()
        return (values[0] + 0.05) / (values[1] + 0.05)
    }
}
