package com.uthmani.quran.holyquran.ads.interstitial.callbacks

interface InterstitialOnShowCallBack {
    fun onAdDismissedFullScreenContent(){}
    fun onAdFailedToShowFullScreenContent(){}
    fun onAdShowedFullScreenContent(){}
    fun onAdImpression(){}
    fun onAdClicked(){}
}