package com.uthmani.quran.holyquran.ads.utils.models.response

import com.google.gson.annotations.SerializedName
import androidx.annotation.Keep

@Keep
data class Ads(
    @SerializedName("type") var type: String,
    @SerializedName("isEnabled") var isEnabled: Int,
    @SerializedName("adID") var adID: String,
    @SerializedName("counter") var counter: Int = 0
)