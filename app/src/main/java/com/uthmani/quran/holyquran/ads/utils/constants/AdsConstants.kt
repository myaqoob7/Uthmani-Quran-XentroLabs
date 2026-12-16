package com.uthmani.quran.holyquran.ads.utils.constants

import com.uthmani.quran.holyquran.ads.interstitial.enums.InterType
import com.uthmani.quran.holyquran.ads.natives.enums.NativeLayoutType
import com.google.android.gms.ads.appopen.AppOpenAd
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.nativead.NativeAd

object AdsConstants {

    var mAppOpenAd: AppOpenAd? = null
    var isAppOpenLoading = false

    val interstitialAds = mutableMapOf<InterType, InterstitialAd?>().apply {
        InterType.entries.forEach { put(it, null) }
    }

    val interLoading = mutableMapOf<InterType, Boolean>().apply {
        InterType.entries.forEach { put(it, false) }
    }

    val nativeAds = mutableMapOf<NativeLayoutType, NativeAd?>().apply {
        NativeLayoutType.entries.forEach { put(it, null) }
    }

    var totalAllCounter = 0

    fun reset() {
        mAppOpenAd = null
        isAppOpenLoading = false

        interstitialAds.keys.forEach {
            interstitialAds[it] = null
        }

        interLoading.keys.forEach {
            interLoading[it] = false
        }

        nativeAds.keys.forEach {
            nativeAds[it] = null
        }

        totalAllCounter = 0
    }
}
