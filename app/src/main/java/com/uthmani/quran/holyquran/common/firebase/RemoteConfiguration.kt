package com.uthmani.quran.holyquran.common.firebase

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.remoteConfig
import com.google.firebase.remoteconfig.remoteConfigSettings
import com.uthmani.quran.holyquran.BuildConfig
import com.uthmani.quran.holyquran.ads.utils.viewmodel.AdsViewModel
import com.uthmani.quran.holyquran.common.firebase.RemoteConstants.ADS_CONFIGURATIONS_KEY
import com.uthmani.quran.holyquran.common.firebase.RemoteConstants.TEST_ADS_KEY
import com.uthmani.quran.holyquran.managers.network.InternetManager

/**
 * Firebase "ads_config" (release) / "test_ads" (debug) hold the same JSON as the bundled
 * ads_original.json / ads_debug.json: ad IDs, isEnabled and counter all come from remote.
 * Offline or on any failure, the last cached remote JSON (or the bundled assets) is used.
 */
class RemoteConfiguration(
    private val internetManager: InternetManager,
    private val adsViewModel: AdsViewModel
) {

    private val configTag = "TAG_REMOTE_CONFIG"

    fun checkRemoteConfig(callback: (fetchSuccessfully: Boolean) -> Unit) {
        if (internetManager.isInternetConnected.not()) {
            Log.d(configTag, "checkRemoteConfig: Internet Not Found! Using cache/assets")
            adsViewModel.loadAdsConfiguration { callback.invoke(false) }
            return
        }
        runCatching {
            val remoteConfig = Firebase.remoteConfig
            remoteConfig.setConfigSettingsAsync(remoteConfigSettings { minimumFetchIntervalInSeconds = 2 })
            remoteConfig.fetchAndActivate().addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    onFetched(remoteConfig, callback)
                } else {
                    Log.d(configTag, "fetchRemoteValues failed: ${task.exception} — using cache/assets")
                    adsViewModel.loadAdsConfiguration { callback.invoke(false) }
                }
            }
        }.onFailure {
            Log.e(configTag, "checkRemoteConfig exception — using cache/assets", it)
            adsViewModel.loadAdsConfiguration { callback.invoke(false) }
        }
    }

    private fun onFetched(remoteConfig: FirebaseRemoteConfig, callback: (Boolean) -> Unit) {
        // Ads JSON (same shape as the assets file): IDs, isEnabled and counter override the bundled values
        val adsKey = if (BuildConfig.DEBUG) TEST_ADS_KEY else ADS_CONFIGURATIONS_KEY
        val adsJson = runCatching { remoteConfig.getString(adsKey) }.getOrNull()
        adsViewModel.updateRemoteAdsControl(adsJson) {
            Log.d(configTag, "checkRemoteConfig: Fetched Successfully")
            callback.invoke(true)
        }
    }
}
