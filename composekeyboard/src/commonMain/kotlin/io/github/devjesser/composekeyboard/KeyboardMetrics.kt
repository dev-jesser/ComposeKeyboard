package io.github.devjesser.composekeyboard

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified

/**
 * Height of this page when every key is [KeyboardDimensions.keyHeight] tall, exactly as
 * [SoftKeyboard] lays it out: the rows plus the padding around them.
 */
internal fun KeyboardLayout.naturalHeight(dimensions: KeyboardDimensions): Dp =
    dimensions.keyHeight * rows.size + (dimensions.outerPadding - dimensions.keySpacing / 2) * 2

/** The tallest page of the set; the letters page for the built-in layouts. */
internal fun KeyboardLayoutSet.tallestNaturalHeight(dimensions: KeyboardDimensions): Dp =
    maxOf(
        maxOf(letters.naturalHeight(dimensions), symbols.naturalHeight(dimensions), numeric.naturalHeight(dimensions)),
        moreSymbols.naturalHeight(dimensions),
    )

/** The most rows on any page; the page the automatic text size is based on, so it is the same on every page. */
internal val KeyboardLayoutSet.maxRows: Int
    get() = maxOf(maxOf(letters.rows.size, symbols.rows.size, numeric.rows.size), moreSymbols.rows.size)

// Automatic text and icon sizes per unit of key height. They give back the sizes the keyboard always had
// (22sp text, 16sp labels, 28dp icons) at the default key height of 56dp.
internal const val AutoKeyFontPerRowHeight = 22f / 56f
internal const val AutoLabelFontPerRowHeight = 16f / 56f
internal const val AutoIconPerRowHeight = 28f / 56f

/**
 * The key height the automatic text and icon sizes are based on: [KeyboardDimensions.keyHeight] when
 * keys have a fixed height, otherwise what one row gets of a keyboard that is [totalHeight] tall (the
 * page with the most rows decides, so text does not change size between pages).
 */
internal fun referenceRowHeight(dimensions: KeyboardDimensions, layouts: KeyboardLayoutSet, totalHeight: Dp): Dp =
    if (totalHeight.isSpecified) {
        ((totalHeight - (dimensions.outerPadding - dimensions.keySpacing / 2) * 2) / layouts.maxRows).coerceAtLeast(1.dp)
    } else {
        dimensions.keyHeight
    }
