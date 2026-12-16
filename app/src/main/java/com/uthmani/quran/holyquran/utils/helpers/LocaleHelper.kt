package com.uthmani.quran.holyquran.utils.helpers

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.uthmani.quran.holyquran.managers.preferences.APP_LANGUAGE_CODE_KEY
import com.uthmani.quran.holyquran.managers.preferences.APP_PREFERENCES_NAME
import java.util.Locale

object LocaleHelper {

    /**
     * Applies the saved app language through AppCompat per-app locales,
     * this survives process death and also works on Android 13+ system settings.
     */
    fun applyLanguage(context: Context?) {
        val langCode = context?.getSharedPreferences(APP_PREFERENCES_NAME, Context.MODE_PRIVATE)
            ?.getString(APP_LANGUAGE_CODE_KEY, Locale.getDefault().language)
            ?: Locale.getDefault().language

        val appLocale: LocaleListCompat = LocaleListCompat.forLanguageTags(langCode)
        if (AppCompatDelegate.getApplicationLocales() != appLocale) {
            AppCompatDelegate.setApplicationLocales(appLocale)
        }
    }
}
