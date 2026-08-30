package com.ghostpixel.thornekeyboard.keyboard.internal

import com.ghostpixel.thornekeyboard.keyboard.KeyboardElement

enum class ShiftMode(@JvmField val element: KeyboardElement) {
    UNSHIFT(KeyboardElement.ALPHABET),
    MANUAL(KeyboardElement.ALPHABET_MANUAL_SHIFTED),
    AUTOMATIC(KeyboardElement.ALPHABET_AUTOMATIC_SHIFTED),
    LOCKED(KeyboardElement.ALPHABET_SHIFT_LOCKED),
}
