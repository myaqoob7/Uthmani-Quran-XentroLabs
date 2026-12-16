package com.uthmani.quran.holyquran

import android.app.Application
import android.content.Context
import com.uthmani.quran.holyquran.managers.koin.modulesList
import com.uthmani.quran.holyquran.managers.preferences.APP_PREFERENCES_NAME
import com.uthmani.quran.holyquran.utils.helpers.LocaleHelper.applyLanguage
import com.uthmani.quran.holyquran.utils.helpers.ThemeHelper
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class MainApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        applyLanguage(this)
        setDarkLightMode()
        initKoin()
    }

    private fun setDarkLightMode() {
        // Read directly, Koin is not started yet
        val mode = getSharedPreferences(APP_PREFERENCES_NAME, Context.MODE_PRIVATE)
            .getInt("app_dark_light_mode", -1)
        ThemeHelper.applyTheme(mode)
    }

    private fun initKoin() {
        startKoin {
            androidContext(this@MainApplication)
            modules(modulesList)
        }
    }
}
