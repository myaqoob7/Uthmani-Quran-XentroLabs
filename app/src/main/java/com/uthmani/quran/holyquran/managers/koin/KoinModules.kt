package com.uthmani.quran.holyquran.managers.koin

import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import com.orbitalsonic.sonicinapp.BillingManager
import com.uthmani.quran.holyquran.ads.appopen.AdmobAppOpen
import com.uthmani.quran.holyquran.ads.utils.datasource.AssetsAdsDataSource
import com.uthmani.quran.holyquran.ads.utils.datasource.RemoteAdsControlDataSource
import com.uthmani.quran.holyquran.ads.utils.repository.AdsConfigRepository
import com.uthmani.quran.holyquran.ads.utils.viewmodel.AdsViewModel
import com.uthmani.quran.holyquran.billing.viewmodel.SubscriptionViewModel
import com.uthmani.quran.holyquran.common.firebase.RemoteConfiguration
import com.uthmani.quran.holyquran.common.viewmodel.DisplayViewModel
import com.uthmani.quran.holyquran.data.database.allPdfQuran.db.PdfQuranDatabase
import com.uthmani.quran.holyquran.data.database.allPdfQuran.repository.PdfQuranRepository
import com.uthmani.quran.holyquran.data.database.allPdfQuran.viewmodel.PdfQuranViewModel
import com.uthmani.quran.holyquran.managers.network.InternetManager
import com.uthmani.quran.holyquran.managers.preferences.APP_PREFERENCES_NAME
import com.uthmani.quran.holyquran.managers.preferences.QuranSharedPrefManager
import com.uthmani.quran.holyquran.managers.preferences.SharedPrefManager
import org.koin.android.ext.koin.androidApplication
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

private val internetModules = module {
    single { InternetManager(androidContext().getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager) }
}

private val sharedPrefModule = module {
    single {
        SharedPrefManager(
            androidContext().getSharedPreferences(APP_PREFERENCES_NAME, Application.MODE_PRIVATE)
        )
    }
    single {
        QuranSharedPrefManager(
            androidContext().getSharedPreferences("quran_preferences", Application.MODE_PRIVATE)
        )
    }
}

private val pdfQuranModule = module {
    single { PdfQuranDatabase.getDatabase(androidContext()) }
    single { get<PdfQuranDatabase>().pdfQuranDao() }
    single { PdfQuranRepository(get()) }
    single { PdfQuranViewModel(get()) }
}

private val viewModelsModule = module {
    single { DisplayViewModel() }
}

private val firebaseModule = module {
    single { RemoteConfiguration(get(), get()) }
}

private val adsModule = module {
    single { AssetsAdsDataSource(androidContext()) }
    single {
        RemoteAdsControlDataSource(
            androidContext().getSharedPreferences("firebase_preferences", Application.MODE_PRIVATE)
        )
    }
    single { AdsConfigRepository(get(), get()) }
    single { AdsViewModel(get(), get(), get()) }
    single { AdmobAppOpen(androidApplication()) }
}

private val billingModule = module {
    single { BillingManager(androidContext()) }
    single { SubscriptionViewModel() }
}

val modulesList = listOf(
    internetModules,
    sharedPrefModule,
    pdfQuranModule,
    viewModelsModule,
    firebaseModule,
    adsModule,
    billingModule
)
