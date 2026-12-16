package com.uthmani.quran.holyquran.ads.interstitial.callbacks

interface InterstitialOnLoadCallBack {
    fun onAdFailedToLoad(adError:String){}
    fun onAdLoaded(){}
    fun onPreloaded(){}
}