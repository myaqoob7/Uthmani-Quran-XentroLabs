package com.uthmani.quran.holyquran.ads.utils.models

import com.uthmani.quran.holyquran.ads.utils.models.response.Ads
import androidx.annotation.Keep

@Keep
data class AdsControl(
    var ads: Ads? = null,
    var isAppPurchased: Boolean,
    var isInternetConnected: Boolean,
)