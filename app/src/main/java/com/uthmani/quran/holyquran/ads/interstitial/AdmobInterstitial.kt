package com.uthmani.quran.holyquran.ads.interstitial

import android.app.Activity
import android.util.Log
import com.uthmani.quran.holyquran.ads.utils.constants.AdsConstants.interLoading
import com.uthmani.quran.holyquran.ads.utils.constants.AdsConstants.interstitialAds
import com.uthmani.quran.holyquran.ads.utils.models.AdsControl
import com.uthmani.quran.holyquran.ads.utils.premium.isPremiumUser
import com.uthmani.quran.holyquran.ads.interstitial.callbacks.InterstitialOnLoadCallBack
import com.uthmani.quran.holyquran.ads.interstitial.callbacks.InterstitialOnShowCallBack
import com.uthmani.quran.holyquran.ads.interstitial.enums.InterType
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback

class AdmobInterstitial {

    fun loadInterstitialAd(
        activity: Activity?,
        adsControl: AdsControl,
        interType: InterType,
        listener: InterstitialOnLoadCallBack? = null
    ) {
        if (adsControl.isAppPurchased) {
            Log.e("AdsInformation", "${adsControl.ads?.type} onAdFailedToLoad -> Premium user")
            listener?.onAdFailedToLoad("onAdFailedToLoad -> Premium user")
            return
        }

        if (adsControl.ads == null || adsControl.ads?.isEnabled == 0) {
            Log.e(
                "AdsInformation",
                "${adsControl.ads?.type} onAdFailedToLoad -> Remote config is off"
            )
            listener?.onAdFailedToLoad("onAdFailedToLoad -> Remote config is off")
            return
        }

        if (adsControl.isInternetConnected.not()) {
            Log.e(
                "AdsInformation",
                "${adsControl.ads?.type} onAdFailedToLoad -> Internet is not connected"
            )
            listener?.onAdFailedToLoad("onAdFailedToLoad -> Internet is not connected")
            return
        }

        if (activity == null) {
            Log.e("AdsInformation", "${adsControl.ads?.type} onAdFailedToLoad -> Context is null")
            listener?.onAdFailedToLoad("onAdFailedToLoad -> Context is null")
            return
        }

        if (activity.isFinishing || activity.isDestroyed) {
            Log.e(
                "AdsInformation",
                "${adsControl.ads?.type} onAdFailedToLoad -> activity is finishing or destroyed"
            )
            listener?.onAdFailedToLoad("onAdFailedToLoad -> activity is finishing or destroyed")
            return
        }

        if (adsControl.ads?.adID?.trim()?.isEmpty() == true) {
            Log.e("AdsInformation", "${adsControl.ads?.type} onAdFailedToLoad -> Ad id is empty")
            listener?.onAdFailedToLoad("onAdFailedToLoad -> Ad id is empty")
            return
        }

        if (interLoading[interType] == true) {
            Log.e(
                "AdsInformation",
                "${adsControl.ads?.type} onAdFailedToLoad -> interstitial is loading..."
            )
            listener?.onAdFailedToLoad("onAdFailedToLoad -> interstitial is loading...")
            return
        }

        try {
            if (interstitialAds[interType] == null) {
                interLoading[interType] = true
                InterstitialAd.load(
                    activity,
                    adsControl.ads!!.adID,
                    AdRequest.Builder().build(),
                    object : InterstitialAdLoadCallback() {
                        override fun onAdFailedToLoad(adError: LoadAdError) {
                            Log.e(
                                "AdsInformation",
                                "admob ${adsControl.ads?.type} onAdFailedToLoad: ${adError.message}"
                            )
                            interLoading[interType] = false
                            interstitialAds[interType] = null
                            listener?.onAdFailedToLoad(adError.toString())
                        }

                        override fun onAdLoaded(interstitialAd: InterstitialAd) {
                            Log.i("AdsInformation", "admob ${adsControl.ads?.type} onAdLoaded")
                            interLoading[interType] = false
                            interstitialAds[interType] = interstitialAd
                            listener?.onAdLoaded()
                        }
                    })
            } else {
                Log.i("AdsInformation", "admob ${adsControl.ads?.type} onPreloaded")
                listener?.onPreloaded()
            }
        } catch (ex: Exception) {
            Log.e("AdsInformation", "${ex.message}")
        }
    }

    fun showInterstitialAd(
        activity: Activity?,
        interType: InterType,
        listener: InterstitialOnShowCallBack? = null
    ) {
        if (isPremiumUser()) {
            Log.e("AdsInformation", "inter ${interType.name} show -> Premium user")
            interstitialAds[interType] = null
            listener?.onAdFailedToShowFullScreenContent()
            return
        }
        activity?.let { mActivity ->
            if (interstitialAds[interType] != null) {

                interstitialAds[interType]?.fullScreenContentCallback =
                    object : FullScreenContentCallback() {
                        override fun onAdDismissedFullScreenContent() {
                            Log.d(
                                "AdsInformation",
                                "inter ${interType.name} onAdDismissedFullScreenContent"
                            )
                            listener?.onAdDismissedFullScreenContent()
                            interstitialAds[interType] = null
                        }

                        override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                            Log.e(
                                "AdsInformation",
                                "inter ${interType.name} onAdFailedToShowFullScreenContent: ${adError.message}"
                            )
                            listener?.onAdFailedToShowFullScreenContent()
                            interstitialAds[interType] = null
                        }

                        override fun onAdShowedFullScreenContent() {
                            Log.d(
                                "AdsInformation",
                                "inter ${interType.name} onAdShowedFullScreenContent"
                            )
                            listener?.onAdShowedFullScreenContent()
                            interstitialAds[interType] = null
                        }

                        override fun onAdImpression() {
                            Log.d("AdsInformation", "inter ${interType.name} onAdImpression")
                            listener?.onAdImpression()
                        }

                        override fun onAdClicked() {
                            Log.d("AdsInformation", "inter ${interType.name} onAdClicked")
                            listener?.onAdClicked()
                        }
                    }
                interstitialAds[interType]?.show(mActivity)
            } else {
                Log.d("AdsInformation", "show request ${interType.name} Ad is null")
                listener?.onAdFailedToShowFullScreenContent()
            }
        }
    }

    fun showAndLoadInterstitialAd(
        activity: Activity?,
        interType: InterType,
        adsControl: AdsControl,
        listener: InterstitialOnShowCallBack? = null
    ) {
        if (isPremiumUser()) {
            Log.e("AdsInformation", "inter ${interType.name} show -> Premium user")
            interstitialAds[interType] = null
            listener?.onAdFailedToShowFullScreenContent()
            return
        }
        activity?.let { mActivity ->
            if (interstitialAds[interType] != null) {
                interstitialAds[interType]?.fullScreenContentCallback =
                    object : FullScreenContentCallback() {
                        override fun onAdDismissedFullScreenContent() {
                            Log.d(
                                "AdsInformation",
                                "admob ${adsControl.ads?.type} onAdDismissedFullScreenContent"
                            )
                            listener?.onAdDismissedFullScreenContent()
                            loadAgainInterstitialAd(mActivity, interType, adsControl)
                        }

                        override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                            Log.e(
                                "AdsInformation",
                                "admob ${adsControl.ads?.type} onAdFailedToShowFullScreenContent: ${adError.message}"
                            )
                            listener?.onAdFailedToShowFullScreenContent()
                            interstitialAds[interType] = null
                        }

                        override fun onAdShowedFullScreenContent() {
                            Log.d(
                                "AdsInformation",
                                "admob ${adsControl.ads?.type} onAdShowedFullScreenContent"
                            )
                            listener?.onAdShowedFullScreenContent()
                            interstitialAds[interType] = null
                        }

                        override fun onAdImpression() {
                            Log.d("AdsInformation", "admob ${adsControl.ads?.type} onAdImpression")
                            listener?.onAdImpression()
                        }

                        override fun onAdClicked() {
                            Log.d("AdsInformation", "inter ${adsControl.ads?.type} onAdClicked")
                            listener?.onAdClicked()
                        }
                    }
                interstitialAds[interType]?.show(mActivity)
            } else {
                Log.d("AdsInformation", "${interstitialAds[interType]} Ad is null")
                listener?.onAdFailedToShowFullScreenContent()
            }
        }
    }

    private fun loadAgainInterstitialAd(
        activity: Activity?,
        interType: InterType,
        adsControl: AdsControl
    ) {
        if (adsControl.isAppPurchased) {
            Log.e("AdsInformation", "${adsControl.ads?.type} onAdFailedToLoad -> Premium user")
            return
        }

        if (adsControl.ads == null || adsControl.ads?.isEnabled == 0) {
            Log.e(
                "AdsInformation",
                "${adsControl.ads?.type} onAdFailedToLoad -> Remote config is off"
            )
            return
        }

        if (adsControl.isInternetConnected.not()) {
            Log.e(
                "AdsInformation",
                "${adsControl.ads?.type} onAdFailedToLoad -> Internet is not connected"
            )
            return
        }

        if (activity == null) {
            Log.e("AdsInformation", "${adsControl.ads?.type} onAdFailedToLoad -> Context is null")
            return
        }

        if (activity.isFinishing || activity.isDestroyed) {
            Log.e(
                "AdsInformation",
                "${adsControl.ads?.type} onAdFailedToLoad -> activity is finishing or destroyed"
            )
            return
        }

        if (adsControl.ads?.adID?.trim()?.isEmpty() == true) {
            Log.e("AdsInformation", "${adsControl.ads?.type} onAdFailedToLoad -> Ad id is empty")
            return
        }

        if (interLoading[interType] == true) {
            Log.e(
                "AdsInformation",
                "${adsControl.ads?.type} onAdFailedToLoad -> interstitial is loading..."
            )
            return
        }

        try {
            if (interstitialAds[interType] == null) {
                interLoading[interType] = true
                InterstitialAd.load(
                    activity,
                    adsControl.ads!!.adID,
                    AdRequest.Builder().build(),
                    object : InterstitialAdLoadCallback() {
                        override fun onAdFailedToLoad(adError: LoadAdError) {
                            Log.e(
                                "AdsInformation",
                                "admob ${adsControl.ads?.type} onAdFailedToLoad: ${adError.message}"
                            )
                            interLoading[interType] = false
                            interstitialAds[interType] = null
                        }

                        override fun onAdLoaded(interstitialAd: InterstitialAd) {
                            Log.i("AdsInformation", "admob ${adsControl.ads?.type} onAdLoaded")
                            interLoading[interType] = false
                            interstitialAds[interType] = interstitialAd
                        }
                    })
            } else {
                Log.i("AdsInformation", "admob ${adsControl.ads?.type} onPreloaded")
            }
        } catch (ex: Exception) {
            Log.e("AdsInformation", "${ex.message}")
        }
    }

    fun isInterstitialLoaded(interType: InterType): Boolean {
        return interstitialAds[interType] != null
    }

    fun dismissInterstitial(interType: InterType) {
        interstitialAds[interType] = null
    }

    fun replaceAd(old: InterType, new: InterType) {
        interstitialAds[new] = interstitialAds[old]
        interstitialAds[old] = null
    }

}
