package com.uthmani.quran.holyquran.ads.utils.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.uthmani.quran.holyquran.ads.utils.constants.AdsConfigConstants
import com.uthmani.quran.holyquran.ads.utils.constants.AdsConstants.totalAllCounter
import com.uthmani.quran.holyquran.ads.utils.constants.AdsProviderType.interAll
import com.uthmani.quran.holyquran.ads.utils.models.AdsControl
import com.uthmani.quran.holyquran.ads.utils.models.response.Premium
import com.uthmani.quran.holyquran.ads.utils.repository.AdsConfigRepository
import com.uthmani.quran.holyquran.managers.network.InternetManager
import com.uthmani.quran.holyquran.managers.preferences.SharedPrefManager
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AdsViewModel(
    private val internetManager: InternetManager,
    private val billingSharedPreferences: SharedPrefManager,
    private val adsConfigRepository: AdsConfigRepository
) : ViewModel() {
    private val exceptionHandler = CoroutineExceptionHandler { _, exception ->
        Log.e(AdsConfigConstants.ADS_CONTROL_TAG, "Error: $exception")
    }

    /** Loads bundled assets + cached remote ads JSON (no network). */
    fun loadAdsConfiguration(callback: () -> Unit) {
        viewModelScope.launch(Dispatchers.IO + exceptionHandler) {
            runCatching { adsConfigRepository.loadConfiguration() }
                .onFailure { Log.e(AdsConfigConstants.ADS_CONTROL_TAG, "loadAdsConfiguration failed", it) }
            withContext(Dispatchers.Main) {
                resetInterCounters()
                callback.invoke()
            }
        }
    }

    /** Applies freshly fetched Firebase ads JSON (IDs + flags) and caches it. */
    fun updateRemoteAdsControl(jsonData: String?, callback: () -> Unit) {
        viewModelScope.launch(Dispatchers.IO + exceptionHandler) {
            runCatching { adsConfigRepository.updateRemoteControlFromFirebase(jsonData) }
                .onFailure {
                    Log.e(AdsConfigConstants.ADS_CONTROL_TAG, "updateRemoteAdsControl failed, using cache/assets", it)
                    runCatching { adsConfigRepository.loadConfiguration() }
                }
            withContext(Dispatchers.Main) {
                resetInterCounters()
                callback.invoke()
            }
        }
    }

    fun getAdConfig(adsType: String): AdsControl {
        val configuration = runCatching { adsConfigRepository.getConfiguration() }
            .onFailure { Log.e(AdsConfigConstants.ADS_CONTROL_TAG, "getAdConfig failed", it) }
            .getOrNull()

        return AdsControl(
            ads = configuration?.ads?.find { it.type == adsType },
            isAppPurchased = billingSharedPreferences.isAppPurchased,
            isInternetConnected = internetManager.isInternetConnected
        )
    }

    fun getPremium(): Premium? {
        return runCatching { adsConfigRepository.getConfiguration().premium }.getOrNull()
    }

    private fun resetInterCounters() {
        totalAllCounter = runCatching {
            adsConfigRepository.getConfiguration().ads.find { it.type == interAll }?.counter ?: 0
        }.getOrDefault(0)
    }
}
