// SPDX-License-Identifier: GPL-3.0-only
package com.ghostpixel.thornekeyboard.keyboard.emoji

import androidx.core.content.edit
import com.ghostpixel.thornekeyboard.latin.common.StringUtils
import com.ghostpixel.thornekeyboard.latin.settings.Defaults
import com.ghostpixel.thornekeyboard.latin.settings.Settings
import com.ghostpixel.thornekeyboard.latin.utils.prefs
import kotlinx.serialization.json.Json

// manages recently used emojis
object RecentEmojis {
    private val prefs = Settings.getCurrentContext().prefs()

    fun set(emojis: List<String>) {
        prefs.edit { putString(Settings.PREF_RECENT_EMOJIS, Json.encodeToString(emojis)) }
    }

    @JvmStatic
    fun add(emoji: String) {
        if (emoji.isEmpty()) return
        val recents = get()
        recents.removeAll { it == emoji }
        recents.add(0, emoji)
        set(recents.take(MAX_COUNT))
    }

     @JvmStatic
     fun addCodepoint(emoji: Int) {
         if (emoji > 0) add(StringUtils.newSingleCodePointString(emoji))
     }

    fun get(): MutableList<String> {
        val pref = prefs.getString(Settings.PREF_RECENT_EMOJIS, Defaults.PREF_RECENT_EMOJIS)
        if (pref.isNullOrEmpty()) return mutableListOf()
        return runCatching { Json.decodeFromString<MutableList<String>>(pref) }
            .getOrNull() ?: mutableListOf()
    }

    private const val MAX_COUNT = 39 // max for config_emoji_keyboard_max_recents_key_count
}
