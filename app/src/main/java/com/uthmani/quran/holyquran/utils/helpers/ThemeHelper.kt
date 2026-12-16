package com.uthmani.quran.holyquran.utils.helpers

import androidx.appcompat.app.AppCompatDelegate

object ThemeHelper {

    /**
     * @param mode 0 -> Dark, 1 -> Light, -1 -> System Default
     */
    fun applyTheme(mode: Int) {
        val nightMode = when (mode) {
            0 -> AppCompatDelegate.MODE_NIGHT_YES
            1 -> AppCompatDelegate.MODE_NIGHT_NO
            else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        }
        if (AppCompatDelegate.getDefaultNightMode() != nightMode) {
            AppCompatDelegate.setDefaultNightMode(nightMode)
        }
    }
}
