package com.uthmani.quran.holyquran.billing.model

import androidx.annotation.Keep

@Keep
data class AppPremiumProductDetail(
    val productId: String,
    val planId: String,
    val price: String, // e.g. Rs 750
    val priceMicros:Long, // e.g. 750000000
    val currencyCode:String, //e.g. USD, PKR, etc
    val trialDays:Int
)
