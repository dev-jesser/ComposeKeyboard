package io.github.devjesser.composekeyboard

import androidx.compose.runtime.Immutable

/** What a non-character key does when pressed. */
enum class KeyAction {
    Shift,
    Backspace,
    Enter,
    Space,
    ShowLetters,
    ShowSymbols,

    /** From the symbols page to the second page of less common symbols. */
    ShowMoreSymbols,
    Dismiss,

    /** Move the cursor one character to the left. */
    CursorLeft,

    /** Move the cursor one character to the right. */
    CursorRight,
}

/** A single cell in a keyboard row. [weight] is the key's relative width within its row. */
sealed interface SoftKey {
    val weight: Float

    /** Stable identifier, also used as the UI test tag (`key:<id>`). */
    val id: String

    /** A key that types text. [upper] is used while Shift is active on the letters page. */
    data class Character(
        val lower: String,
        val upper: String = lower.uppercase(),
        override val weight: Float = 1f,
    ) : SoftKey {
        override val id: String get() = lower
    }

    /** A key that performs an [action]. Repeatable keys (Backspace, the cursor keys) repeat while held. */
    data class Action(
        val action: KeyAction,
        override val weight: Float = 1f,
        val repeatable: Boolean = false,
    ) : SoftKey {
        override val id: String get() = action.name
    }

    /** Empty space, used to stagger rows. */
    data class Gap(override val weight: Float) : SoftKey {
        override val id: String get() = "gap"
    }
}

/**
 * One page of keys. All rows should add up to the same total weight so the columns line up
 * (a unit test guards this for the built-in layouts).
 *
 * @param widthFraction fraction of the available width the page occupies (the numeric pad is narrower).
 */
@Immutable
class KeyboardLayout(
    val rows: List<List<SoftKey>>,
    val widthFraction: Float = 1f,
)

enum class KeyboardPage { Letters, Symbols, MoreSymbols, Numeric }

/** The pages that make up a keyboard. Provide your own to change keys or add a language. */
@Immutable
class KeyboardLayoutSet(
    val letters: KeyboardLayout,
    val symbols: KeyboardLayout,
    val numeric: KeyboardLayout,
    /** Second page of symbols, reached from [symbols]. Defaults to [symbols] for sets that have none. */
    val moreSymbols: KeyboardLayout = symbols,
) {
    fun layoutFor(page: KeyboardPage): KeyboardLayout = when (page) {
        KeyboardPage.Letters -> letters
        KeyboardPage.Symbols -> symbols
        KeyboardPage.MoreSymbols -> moreSymbols
        KeyboardPage.Numeric -> numeric
    }

    companion object {
        /** US English QWERTY with a number row, symbols page and numeric pad. */
        val EnglishQwerty: KeyboardLayoutSet = KeyboardLayoutSet(
            // The keys of the Windows TabTip letters page (both Shift keys, ' , . ? and the cursor
            // arrows), plus a number row and the characters usernames need (- @ _). Every row adds
            // up to 13 units so the columns line up.
            letters = KeyboardLayout(
                rows = listOf(
                    chars("1234567890") + SoftKey.Character("-") + SoftKey.Action(KeyAction.Backspace, 2f, repeatable = true),
                    chars("qwertyuiop") + SoftKey.Character("@", weight = 1.5f) + SoftKey.Character("_", weight = 1.5f),
                    listOf<SoftKey>(SoftKey.Gap(0.5f)) + chars("asdfghjkl") + SoftKey.Character("'") +
                        SoftKey.Action(KeyAction.Enter, 2.5f),
                    listOf<SoftKey>(SoftKey.Action(KeyAction.Shift, 1.5f)) + chars("zxcvbnm") + chars(",.?") +
                        SoftKey.Action(KeyAction.Shift, 1.5f),
                    listOf(
                        SoftKey.Action(KeyAction.ShowSymbols, 1.5f),
                        SoftKey.Action(KeyAction.Space, 8f),
                        SoftKey.Action(KeyAction.CursorLeft, repeatable = true),
                        SoftKey.Action(KeyAction.CursorRight, repeatable = true),
                        SoftKey.Action(KeyAction.Dismiss, 1.5f),
                    ),
                ),
            ),
            // Symbols on the left, a numpad on the right, always together in one page, with a small
            // split between the blocks like the Windows TabTip's "&123" page. Each row adds up to
            // 12.5 units: 7 symbol columns + split + 3 numpad columns + split + 1.5 for the
            // right-hand action key.
            symbols = KeyboardLayout(
                rows = listOf(
                    chars("!@#\$%&*") + split() + chars("123") + split() +
                        SoftKey.Action(KeyAction.Backspace, 1.5f, repeatable = true),
                    chars("()-_=+~") + split() + chars("456") + SoftKey.Gap(2f),
                    chars("\\;:\"'/^") + split() + chars("789") + split() + SoftKey.Action(KeyAction.Enter, 1.5f),
                    listOf(
                        SoftKey.Action(KeyAction.ShowLetters, 1f),
                        SoftKey.Action(KeyAction.ShowMoreSymbols, 1f),
                        SoftKey.Action(KeyAction.Space, 5f),
                    ) + split() + listOf(SoftKey.Character("0", weight = 2f), SoftKey.Character(".")) + split() +
                        SoftKey.Action(KeyAction.Dismiss, 1.5f),
                ),
            ),
            // The symbols that do not fit on the first page (like the second page behind the circled
            // arrows on the TabTip symbols page), with the same numpad and splits on the right.
            moreSymbols = KeyboardLayout(
                rows = listOf(
                    chars("[]{}<>|") + split() + chars("123") + split() +
                        SoftKey.Action(KeyAction.Backspace, 1.5f, repeatable = true),
                    chars("`~^?") + SoftKey.Gap(3.5f) + chars("456") + SoftKey.Gap(2f),
                    listOf<SoftKey>(SoftKey.Gap(7.5f)) + chars("789") + split() + SoftKey.Action(KeyAction.Enter, 1.5f),
                    listOf(
                        SoftKey.Action(KeyAction.ShowLetters, 1f),
                        SoftKey.Action(KeyAction.ShowSymbols, 1f),
                        SoftKey.Action(KeyAction.Space, 5f),
                    ) + split() + listOf(SoftKey.Character("0", weight = 2f), SoftKey.Character(".")) + split() +
                        SoftKey.Action(KeyAction.Dismiss, 1.5f),
                ),
            ),
            numeric = KeyboardLayout(
                rows = listOf(
                    chars("123") + SoftKey.Action(KeyAction.Backspace, repeatable = true),
                    chars("456") + SoftKey.Action(KeyAction.Enter),
                    chars("789") + SoftKey.Action(KeyAction.Dismiss),
                    chars("0./-"),
                ),
                widthFraction = 0.42f,
            ),
        )

        private fun chars(text: String, weight: Float = 1f): List<SoftKey> =
            text.map { SoftKey.Character(it.toString(), weight = weight) }

        /** The small space between the symbols block and the numpad block. */
        private fun split(): SoftKey = SoftKey.Gap(0.5f)
    }
}
