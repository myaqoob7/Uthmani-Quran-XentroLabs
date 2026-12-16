package com.uthmani.quran.holyquran.presentation.extras.language.models

import androidx.annotation.DrawableRes
import androidx.annotation.Keep

@Keep
data class LanguageItem(
    val languageCode: String,
    val languageShortName: String,
    val languageFullName: String,
    @param:DrawableRes val flag: Int,
    val selected: Boolean
)
