/*
 * Copyright (C) 2012 The Android Open Source Project
 * modified
 * SPDX-License-Identifier: Apache-2.0 AND GPL-3.0-only
 */

package com.ghostpixel.thornekeyboard.latin.define

object ProductionFlags {
    // supporting hardware keyboard still has a bunch of issues
    // crash upstream issue #2047 (possibly fixed with b7cb95fc9da213c99d82e8833fb5f950f39d232e)
    // different crash upstream issue #2001
    //  LatinIME.isInputViewShown() returns true when there is no input view, thus crashing in onUpdateSelection
    // physical layout ignored upstream issue #1957, upstream issue #1949
    // physical layout ignored for uppercase letters only (?) upstream issue #2030
    // Enabled for Thorne: without it the IME never composes hardware key presses, so the
    // strip can never show suggestions while typing on a physical keyboard — the whole
    // point of BlackBerry's connected-keyboard mode. The upstream crash above about
    // isInputViewShown() concerns having no input view at all, which cannot happen here
    // because the toolbar strip is always shown in that mode.
    const val IS_HARDWARE_KEYBOARD_SUPPORTED = true

    /**
     * Include all suggestions from all dictionaries in
     * [com.ghostpixel.thornekeyboard.latin.SuggestedWords.mRawSuggestions].
     */
    const val INCLUDE_RAW_SUGGESTIONS = false
}
