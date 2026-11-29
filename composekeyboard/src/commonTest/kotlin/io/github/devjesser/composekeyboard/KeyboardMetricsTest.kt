package io.github.devjesser.composekeyboard

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class KeyboardMetricsTest {
    private val dimensions = KeyboardDimensions()
    private val layouts = KeyboardLayoutSet.EnglishQwerty

    @Test
    fun lettersPageIsFiveKeyRowsPlusPadding() {
        // 5 rows x 56dp + 2 x (8dp outer padding - 3dp half spacing)
        assertEquals(290f, layouts.letters.naturalHeight(dimensions).value, 0.01f)
    }

    @Test
    fun fourRowPagesAreOneRowShorter() {
        assertEquals(234f, layouts.symbols.naturalHeight(dimensions).value, 0.01f)
        assertEquals(234f, layouts.numeric.naturalHeight(dimensions).value, 0.01f)
        assertEquals(234f, layouts.moreSymbols.naturalHeight(dimensions).value, 0.01f)
    }

    @Test
    fun tallestPageIsTheLettersPage() {
        assertEquals(290f, layouts.tallestNaturalHeight(dimensions).value, 0.01f)
    }

    @Test
    fun automaticTextSizesAreTheOldDefaultsAtTheDefaultKeyHeight() {
        val row = referenceRowHeight(dimensions, layouts, Dp.Unspecified)
        assertEquals(56f, row.value, 0.01f)
        assertEquals(22f, row.value * AutoKeyFontPerRowHeight, 0.01f)
        assertEquals(16f, row.value * AutoLabelFontPerRowHeight, 0.01f)
        assertEquals(28f, row.value * AutoIconPerRowHeight, 0.01f)
    }

    @Test
    fun automaticTextSizesGrowWithTheKeyboardHeight() {
        // A keyboard that is half of a 762dp window: (381 - 10) / 5 rows = 74.2dp per row.
        val row = referenceRowHeight(dimensions, layouts, 381.dp)
        assertEquals(74.2f, row.value, 0.01f)
        assertTrue(row.value * AutoKeyFontPerRowHeight > 29f, "text should be about 29sp")
        assertTrue(row.value * AutoKeyFontPerRowHeight > 22f * 1.3f, "and clearly bigger than the old 22sp")
    }

    @Test
    fun thePageWithTheMostRowsDecidesTheTextSize() {
        // So the text keeps its size when switching between the 5-row letters page and the 4-row pages.
        assertEquals(5, layouts.maxRows)
    }
}
