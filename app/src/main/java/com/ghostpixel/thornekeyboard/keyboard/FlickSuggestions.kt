/*
 * Copyright (C) 2026 Thorne Keyboard
 * SPDX-License-Identifier: GPL-3.0-only
 */

package com.ghostpixel.thornekeyboard.keyboard

import com.ghostpixel.thornekeyboard.latin.SuggestedWords
import com.ghostpixel.thornekeyboard.latin.SuggestedWords.SuggestedWordInfo

/**
 * Flick-to-select: word predictions are shown above individual letter keys, and a short
 * upward flick on such a key commits that word.
 *
 * A suggestion is parked on the key carrying the *next* letter the word would need. If the
 * user has typed "hel" and "hello" is suggested, "hello" is shown above the "l" key —
 * so the flick target sits where the finger was heading anyway.
 *
 * Suggestions are ranked, so the first claim on a key wins.
 */
object FlickSuggestions {

    /** Matches the number of simultaneous flick slots the layout can carry without crowding. */
    const val MAX_SLOTS = 7

    /** Key code -> the word to commit when that key is flicked up. */
    private val slots = HashMap<Int, SuggestedWordInfo>()

    @Volatile
    var enabled = false

    @Synchronized
    fun clear() {
        if (slots.isNotEmpty()) slots.clear()
    }

    /**
     * Rebuild the key -> suggestion mapping.
     *
     * @param words       current suggestions, best first
     * @param typedLength length of the word composed so far; the character at this index is
     *                    the one that decides the target key
     */
    @Synchronized
    fun update(words: SuggestedWords?, typedLength: Int) {
        slots.clear()
        if (!enabled || words == null || words.isEmpty || words.isPunctuationSuggestions) return
        // With nothing composed there is no "next letter", so there is nothing to park.
        if (typedLength <= 0) return

        var filled = 0
        var i = 0
        val count = words.size()
        while (i < count && filled < MAX_SLOTS) {
            val info = words.getInfo(i)
            i++
            val word = info?.mWord ?: continue
            // Only words long enough to have a "next letter" can be parked on a key.
            // Corrections are included deliberately: typing "helo" parks "hello" on the key
            // for its 5th character, which is still the direction the finger is travelling.
            if (word.length <= typedLength) continue

            val next = word[typedLength]
            if (!next.isLetter()) continue
            val code = next.lowercaseChar().code
            if (slots.containsKey(code)) continue
            slots[code] = info
            filled++
        }
    }

    /** The word parked on [code], or null if that key has no flick target. */
    @Synchronized
    fun forCode(code: Int): SuggestedWordInfo? =
        if (!enabled) null else slots[code]

    /** Label to paint above the key, or null. */
    @Synchronized
    fun labelForCode(code: Int): String? =
        if (!enabled) null else slots[code]?.mWord

    @Synchronized
    fun hasAny(): Boolean = enabled && slots.isNotEmpty()
}
