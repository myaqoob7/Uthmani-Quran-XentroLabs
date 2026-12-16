package com.uthmani.quran.holyquran.managers.koin

import com.orbitalsonic.sonicinapp.BillingManager
import com.uthmani.quran.holyquran.ads.appopen.AdmobAppOpen
import com.uthmani.quran.holyquran.ads.utils.viewmodel.AdsViewModel
import com.uthmani.quran.holyquran.billing.viewmodel.SubscriptionViewModel
import com.uthmani.quran.holyquran.common.firebase.RemoteConfiguration
import com.uthmani.quran.holyquran.common.viewmodel.DisplayViewModel
import com.uthmani.quran.holyquran.data.database.allPdfQuran.viewmodel.PdfQuranViewModel
import com.uthmani.quran.holyquran.managers.network.InternetManager
import com.uthmani.quran.holyquran.managers.preferences.QuranSharedPrefManager
import com.uthmani.quran.holyquran.managers.preferences.SharedPrefManager
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class DiComponent : KoinComponent {

    val internetManager by inject<InternetManager>()
    val sharedPrefManager by inject<SharedPrefManager>()
    val quranSharedPrefManager by inject<QuranSharedPrefManager>()

    // Uthmani Quran Database ViewModel
    val pdfQuranViewModel by inject<PdfQuranViewModel>()

    val displayViewModel by inject<DisplayViewModel>()

    // Remote Configuration
    val remoteConfiguration by inject<RemoteConfiguration>()

    // Ads
    val admobAppOpen by inject<AdmobAppOpen>()
    val adsViewModel by inject<AdsViewModel>()

    // Billing
    val billingManager by inject<BillingManager>()
    val subscriptionViewModel by inject<SubscriptionViewModel>()

}
