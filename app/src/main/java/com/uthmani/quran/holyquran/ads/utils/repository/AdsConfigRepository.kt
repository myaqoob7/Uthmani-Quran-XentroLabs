package com.uthmani.quran.holyquran.ads.utils.repository

import android.util.Log
import com.uthmani.quran.holyquran.ads.utils.constants.AdsConfigConstants
import com.uthmani.quran.holyquran.ads.utils.datasource.AssetsAdsDataSource
import com.uthmani.quran.holyquran.ads.utils.datasource.RemoteAdsControlDataSource
import com.uthmani.quran.holyquran.ads.utils.models.response.Ads
import com.uthmani.quran.holyquran.ads.utils.models.response.AdsConfig

/**
 * Firebase Remote Config holds the same JSON as the bundled assets file (type / isEnabled / adID / counter).
 * Bundled assets are the defaults; the last good remote JSON is cached and overrides them
 * (ad IDs included), so offline launches and Firebase failures keep the last remote IDs.
 * Order: assets + cache immediately, then fresh Firebase values override when they arrive.
 */
class AdsConfigRepository(
    private val assetsAdsDataSource: AssetsAdsDataSource,
    private val remoteAdsControlDataSource: RemoteAdsControlDataSource
) {
    @Volatile
    private var adsConfiguration: AdsConfig? = null

    fun getConfiguration(): AdsConfig = adsConfiguration ?: loadConfiguration()

    /** Assets merged with the cached remote control (if any). */
    @Synchronized
    fun loadConfiguration(): AdsConfig {
        val remoteControl = remoteAdsControlDataSource.getCachedRemoteControl()
        return merge(requireAssetsConfig(), remoteControl).also {
            adsConfiguration = it
            Log.i(
                AdsConfigConstants.ADS_CONTROL_TAG,
                if (remoteControl == null) "Ads config: assets only" else "Ads config: assets + cache"
            )
        }
    }

    /** Applies fresh Firebase control; falls back to cache when it is empty/invalid. */
    @Synchronized
    fun updateRemoteControlFromFirebase(jsonData: String?): AdsConfig {
        val remoteControl = jsonData
            ?.takeIf { it.isNotBlank() }
            ?.let { remoteAdsControlDataSource.saveRemoteControl(it) }
            ?: remoteAdsControlDataSource.getCachedRemoteControl()

        return merge(requireAssetsConfig(), remoteControl).also {
            adsConfiguration = it
            Log.i(AdsConfigConstants.ADS_CONTROL_TAG, "Ads config updated, remote=${remoteControl != null}")
        }
    }

    private fun requireAssetsConfig(): AdsConfig {
        return assetsAdsDataSource.loadAdsConfig() ?: AdsConfig().also {
            Log.e(AdsConfigConstants.ADS_CONTROL_TAG, "Assets JSON missing/invalid — empty AdsConfig fallback")
        }
    }

    private fun merge(assetsConfig: AdsConfig, remoteControl: AdsConfig?): AdsConfig {
        if (remoteControl == null) return assetsConfig
        return runCatching {
            val remoteAdsMap = remoteControl.ads.associateBy { it.type }
            val mergedAds = assetsConfig.ads.map { assetAd ->
                val remoteAd = remoteAdsMap[assetAd.type] ?: return@map assetAd
                assetAd.copy(
                    isEnabled = remoteAd.isEnabled,
                    // invalid/missing remote ID: keep the bundled one
                    adID = remoteAd.validAdId() ?: assetAd.adID,
                    // remote omits counter on most entries (parsed as 0): keep bundled value then
                    counter = if (remoteAd.counter > 0) remoteAd.counter else assetAd.counter
                )
            }
            // slots added only in Remote Config (not bundled yet) are used when their ID is valid
            val assetTypes = assetsConfig.ads.map { it.type }.toSet()
            val remoteOnlyAds = remoteControl.ads.filter { remoteAd ->
                remoteAd.type !in assetTypes && remoteAd.validAdId() != null
            }
            AdsConfig(
                premium = remoteControl.premium ?: assetsConfig.premium,
                ads = ArrayList(mergedAds + remoteOnlyAds)
            )
        }.onFailure {
            Log.e(AdsConfigConstants.ADS_CONTROL_TAG, "Merge failed, using assets only", it)
        }.getOrDefault(assetsConfig)
    }

    /** Gson can leave non-null Kotlin fields null when the key is missing, so check defensively. */
    private fun Ads.validAdId(): String? {
        val id: String? = adID
        return id?.trim()?.takeIf { it.startsWith(AD_UNIT_PREFIX) }
    }

    private companion object {
        const val AD_UNIT_PREFIX = "ca-app-pub-"
    }
}
