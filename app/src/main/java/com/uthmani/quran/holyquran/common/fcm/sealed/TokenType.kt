package com.uthmani.quran.holyquran.common.fcm.sealed

import android.content.Context

sealed class TokenType {
    object AllUsers : TokenType()
    object PremiumUsers : TokenType()
    object NonPremiumUsers : TokenType()

    data class Language(val languageCode: String) : TokenType()
    data class Country(val context: Context) : TokenType()
}
