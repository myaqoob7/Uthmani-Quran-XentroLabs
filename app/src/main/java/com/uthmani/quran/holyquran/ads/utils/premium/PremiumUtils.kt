package com.uthmani.quran.holyquran.ads.utils.premium

import com.uthmani.quran.holyquran.managers.koin.DiComponent

/** Single source of truth for "hide all ads": true once the user has an active subscription. */
fun isPremiumUser(): Boolean = DiComponent().sharedPrefManager.isAppPurchased
