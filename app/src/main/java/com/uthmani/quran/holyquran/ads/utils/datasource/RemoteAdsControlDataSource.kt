package com.uthmani.quran.holyquran.ads.utils.datasource

import android.content.SharedPreferences
import android.util.Log
import androidx.core.content.edit
import com.google.gson.Gson
import com.uthmani.quran.holyquran.ads.utils.constants.AdsConfigConstants
import com.uthmani.quran.holyquran.ads.utils.models.response.AdsConfig
import org.json.JSONObject

/**
 * Last successfully fetched remote ads JSON (adID / isEnabled / counter / Premium),
 * cached so it survives offline launches and Firebase failures.
 */
class RemoteAdsControlDataSource(
    private val sharedPreferences: SharedPreferences,
    private val gson: Gson = Gson()
) {

    fun getCachedRemoteControl(): AdsConfig? {
        return runCatching {
            val cachedJson = sharedPreferences.getString(AdsConfigConstants.ADS_CONTROL_CACHE_KEY, null)
                ?: return@runCatching null
            parseRemoteControl(cachedJson)?.also {
                Log.d(AdsConfigConstants.ADS_CONTROL_TAG, "Loaded cached remote ads control")
            }
        }.onFailure {
            Log.e(AdsConfigConstants.ADS_CONTROL_TAG, "getCachedRemoteControl failed", it)
        }.getOrNull()
    }

    /** Parses and caches [jsonData]. Returns null (cache untouched) if it is invalid. */
    fun saveRemoteControl(jsonData: String): AdsConfig? {
        return runCatching {
            val remoteControl = parseRemoteControl(jsonData)
            if (remoteControl == null || remoteControl.ads.isEmpty()) {
                Log.e(AdsConfigConstants.ADS_CONTROL_TAG, "Invalid remote ads control or empty Ads list")
                return@runCatching null
            }
            sharedPreferences.edit {
                putString(AdsConfigConstants.ADS_CONTROL_CACHE_KEY, jsonData)
            }
            Log.d(AdsConfigConstants.ADS_CONTROL_TAG, "Saved remote ads control to cache")
            remoteControl
        }.onFailure {
            Log.e(AdsConfigConstants.ADS_CONTROL_TAG, "saveRemoteControl failed", it)
        }.getOrNull()
    }

    private fun parseRemoteControl(jsonData: String): AdsConfig? {
        return runCatching {
            if (jsonData.isBlank()) return@runCatching null
            val adsConfigJson = JSONObject(jsonData).optJSONObject("AdsConfig") ?: return@runCatching null
            gson.fromJson(adsConfigJson.toString(), AdsConfig::class.java)
        }.onFailure {
            Log.e(AdsConfigConstants.ADS_CONTROL_TAG, "parseRemoteControl failed", it)
        }.getOrNull()
    }
}
