/*
 * Copyright (C) 2026 Thorne Keyboard
 * SPDX-License-Identifier: GPL-3.0-only
 */

package com.ghostpixel.thornekeyboard.latin

import android.os.SystemClock

/**
 * Rolling measure of how fast the user is typing, used to decide how insistent autocorrect
 * should be.
 *
 * The idea: someone hammering out a sentence is not proof-reading each key, so a misspelling
 * is very likely a slip and should be corrected readily. Someone typing slowly is more likely
 * to be deliberate — an unusual name, a deliberate abbreviation — so correction stays at the
 * normal threshold and does not fight them.
 *
 * [aggression] is 0 at or below [SLOW_INTERVAL_MS] per key and 1 at or above
 * [FAST_INTERVAL_MS], interpolating in between. It is only ever a hint; the caller decides
 * how much weight to give it.
 */
object TypingSpeed {

    /** Mean gap at or above which typing counts as deliberate — plain autocorrect behaviour. */
    private const val SLOW_INTERVAL_MS = 320L

    /** Mean gap at or below which typing counts as fast — maximum willingness to correct. */
    private const val FAST_INTERVAL_MS = 130L

    /** How many recent gaps to average. Short enough to react within a word. */
    private const val WINDOW = 6

    /** A gap longer than this means the user stopped; the history is no longer meaningful. */
    private const val STALE_MS = 1500L

    private val intervals = LongArray(WINDOW)
    private var writeIndex = 0
    private var filled = 0
    private var lastKeyTime = 0L

    /** Record a keystroke. Safe to call from the input thread only. */
    @Synchronized
    fun onKey() {
        val now = SystemClock.elapsedRealtime()
        val previous = lastKeyTime
        lastKeyTime = now
        if (previous == 0L) return
        val gap = now - previous
        if (gap > STALE_MS) {
            // Treat a pause as the start of a fresh burst rather than one huge interval.
            reset(keepLastKeyTime = true)
            return
        }
        intervals[writeIndex] = gap
        writeIndex = (writeIndex + 1) % WINDOW
        if (filled < WINDOW) filled++
    }

    /** 0f when typing slowly or when there is not enough history, up to 1f when typing fast. */
    @Synchronized
    fun aggression(): Float {
        // Need a couple of gaps before the estimate means anything.
        if (filled < 3) return 0f
        if (SystemClock.elapsedRealtime() - lastKeyTime > STALE_MS) return 0f
        var sum = 0L
        for (i in 0 until filled) sum += intervals[i]
        val mean = sum.toFloat() / filled
        if (mean >= SLOW_INTERVAL_MS) return 0f
        if (mean <= FAST_INTERVAL_MS) return 1f
        return (SLOW_INTERVAL_MS - mean) / (SLOW_INTERVAL_MS - FAST_INTERVAL_MS).toFloat()
    }

    @Synchronized
    fun reset(keepLastKeyTime: Boolean = false) {
        writeIndex = 0
        filled = 0
        if (!keepLastKeyTime) lastKeyTime = 0L
    }
}
