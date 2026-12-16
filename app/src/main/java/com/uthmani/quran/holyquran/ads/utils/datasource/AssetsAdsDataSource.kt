package com.uthmani.quran.holyquran.ads.utils.datasource

import android.content.Context
import android.util.Log
import com.google.gson.Gson
import com.uthmani.quran.holyquran.BuildConfig
import com.uthmani.quran.holyquran.ads.utils.constants.AdsConfigConstants
import com.uthmani.quran.holyquran.ads.utils.models.response.AdsConfig
import org.json.JSONObject

/**
 * Bundled ad configuration (ad IDs + default ON flags).
 * Debug builds use test IDs, release builds use production IDs.
 */
class AssetsAdsDataSource(
    private val context: Context,
    private val gson: Gson = Gson()
) {

    fun loadAdsConfig(): AdsConfig? {
        val fileName = if (BuildConfig.DEBUG) {
            AdsConfigConstants.ADS_DEBUG_FILE
        } else {
            AdsConfigConstants.ADS_ORIGINAL_FILE
        }
        return runCatching {
            context.assets.open(fileName).bufferedReader().use { reader ->
                val adsConfigJson = JSONObject(reader.readText()).optJSONObject("AdsConfig")
                    ?: error("AdsConfig object missing in $fileName")
                gson.fromJson(adsConfigJson.toString(), AdsConfig::class.java)
                    ?: error("Failed to parse AdsConfig from $fileName")
            }.also {
                Log.d(AdsConfigConstants.ADS_CONTROL_TAG, "Loaded ads config from assets: $fileName, ads=${it.ads.size}")
            }
        }.onFailure {
            Log.e(AdsConfigConstants.ADS_CONTROL_TAG, "Failed to load ads config from assets: $fileName", it)
        }.getOrNull()
    }
}
