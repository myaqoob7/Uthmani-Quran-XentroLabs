package com.uthmani.quran.holyquran.ads.utils.models.response

import com.google.gson.annotations.SerializedName
import androidx.annotation.Keep

@Keep
data class AdsConfig(
    @SerializedName("Premium") var premium: Premium? = null,
    @SerializedName("Ads") var ads: ArrayList<Ads> = arrayListOf()
)