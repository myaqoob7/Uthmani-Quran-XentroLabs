package com.uthmani.quran.holyquran.ads.natives.callbacks

interface NativeCallBack {
    fun onAdFailedToLoad(adError:String){}
    fun onAdLoaded(){}
    fun onAdImpression(){}
    fun onPreloaded(){}
}