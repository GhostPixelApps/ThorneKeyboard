// SPDX-License-Identifier: GPL-3.0-only
package com.ghostpixel.thornekeyboard.settings.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.ghostpixel.thornekeyboard.latin.R
import com.ghostpixel.thornekeyboard.latin.settings.Settings
import com.ghostpixel.thornekeyboard.settings.SearchSettingsScreen

/**
 * "Keyboard gestures" — the swipe actions, gathered on their own screen the way the
 * BlackBerry keyboard presents them rather than buried in Advanced.
 */
@Composable
fun KeyboardGesturesScreen(
    onClickBack: () -> Unit,
) {
    val items = listOf(
        Settings.PREF_FLICK_SUGGESTIONS,
        Settings.PREF_SWIPE_DOWN_SYMBOLS,
        Settings.PREF_SWIPE_DELETE_WORD,
        Settings.PREF_DELETE_SWIPE,
        Settings.PREF_SPACE_HORIZONTAL_SWIPE,
        Settings.PREF_SPACE_VERTICAL_SWIPE,
    )
    SearchSettingsScreen(
        onClickBack = onClickBack,
        title = stringResource(R.string.settings_screen_keyboard_gestures),
        settings = items
    )
}
