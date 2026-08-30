// SPDX-License-Identifier: GPL-3.0-only
package com.ghostpixel.thornekeyboard.settings

import android.content.Context
import com.ghostpixel.thornekeyboard.keyboard.internal.KeyboardIconsSet
import com.ghostpixel.thornekeyboard.latin.settings.Settings
import com.ghostpixel.thornekeyboard.latin.utils.SubtypeSettings

// file is meant for making compose previews work

fun initPreview(context: Context) {
    Settings.init(context)
    SubtypeSettings.init(context)
    Settings.getInstance().loadSettings(context)
    SettingsActivity.settingsContainer = SettingsContainer(context)
    KeyboardIconsSet.instance.loadIcons(context)
}
