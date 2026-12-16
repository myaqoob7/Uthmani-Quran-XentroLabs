package com.uthmani.quran.holyquran.ads.natives

import android.app.Activity
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import com.uthmani.quran.holyquran.R
import com.uthmani.quran.holyquran.ads.natives.callbacks.NativeCallBack
import com.uthmani.quran.holyquran.ads.natives.enums.NativeLayoutType
import com.uthmani.quran.holyquran.ads.utils.constants.AdsConstants.nativeAds
import com.uthmani.quran.holyquran.ads.utils.models.AdsControl
import com.uthmani.quran.holyquran.ads.utils.premium.isPremiumUser
import com.uthmani.quran.holyquran.utils.extentions.isActivityExist
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdLoader
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.formats.NativeAdOptions
import com.google.android.gms.ads.nativead.MediaView
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdView
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AdmobNative {

    /**
     * load and show native ad and show
     */
    fun loadShowNativeAds(
        activity: Activity?,
        adsPlaceHolder: FrameLayout,
        adsControl: AdsControl,
        nativeLayoutType: NativeLayoutType,
        nativeCallBack: NativeCallBack? = null
    ) {
        val handlerException = CoroutineExceptionHandler { coroutineContext, throwable ->
            Log.e("AdsInformation", "${throwable.message}")
            nativeCallBack?.onAdFailedToLoad("${throwable.message}")
        }

        if (adsControl.isAppPurchased) {
            Log.e("AdsInformation", "${adsControl.ads?.type} onAdFailedToLoad -> Premium user")
            adsPlaceHolder.visibility = View.GONE
            nativeCallBack?.onAdFailedToLoad("onAdFailedToLoad -> Premium user")
            return
        }

        if (adsControl.ads == null || adsControl.ads?.isEnabled == 0) {
            Log.e(
                "AdsInformation",
                "${adsControl.ads?.type} onAdFailedToLoad -> Remote config is off"
            )
            nativeCallBack?.onAdFailedToLoad("onAdFailedToLoad -> Remote config is off")
            return
        }

        if (adsControl.isInternetConnected.not()) {
            Log.e(
                "AdsInformation",
                "${adsControl.ads?.type} onAdFailedToLoad -> Internet is not connected"
            )
            nativeCallBack?.onAdFailedToLoad("onAdFailedToLoad -> Internet is not connected")
            return
        }

        if (activity == null) {
            Log.e("AdsInformation", "${adsControl.ads?.type} onAdFailedToLoad -> Context is null")
            nativeCallBack?.onAdFailedToLoad("onAdFailedToLoad -> Context is null")
            return
        }

        if (activity.isFinishing || activity.isDestroyed) {
            Log.e(
                "AdsInformation",
                "${adsControl.ads?.type} onAdFailedToLoad -> activity is finishing or destroyed"
            )
            nativeCallBack?.onAdFailedToLoad("onAdFailedToLoad -> activity is finishing or destroyed")
            return
        }

        if (adsControl.ads?.adID?.trim()?.isEmpty() == true) {
            Log.e("AdsInformation", "${adsControl.ads?.type} onAdFailedToLoad -> Ad id is empty")
            nativeCallBack?.onAdFailedToLoad("onAdFailedToLoad -> Ad id is empty")
            return
        }

        try {
            adsPlaceHolder.visibility = View.VISIBLE

            val existingAd = nativeAds[nativeLayoutType]

            if (existingAd == null) {
                CoroutineScope(Dispatchers.Main + handlerException).launch {
                    val builder: AdLoader.Builder =
                        AdLoader.Builder(activity, adsControl.ads!!.adID)
                    val adLoader =
                        builder.forNativeAd { unifiedNativeAd: NativeAd? ->
                            nativeAds[nativeLayoutType] = unifiedNativeAd
                        }
                            .withAdListener(object : AdListener() {
                                override fun onAdImpression() {
                                    super.onAdImpression()
                                    Log.d(
                                        "AdsInformation",
                                        "admob ${adsControl.ads?.type} onAdImpression"
                                    )
                                    nativeCallBack?.onAdImpression()
                                }

                                override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                                    Log.e(
                                        "AdsInformation",
                                        "admob ${adsControl.ads?.type} onAdFailedToLoad: ${loadAdError.message}"
                                    )
                                    nativeCallBack?.onAdFailedToLoad(loadAdError.message)
                                    adsPlaceHolder.visibility = View.GONE
                                    nativeAds[nativeLayoutType] = null
                                    super.onAdFailedToLoad(loadAdError)
                                }

                                override fun onAdLoaded() {
                                    super.onAdLoaded()
                                    Log.i(
                                        "AdsInformation",
                                        "admob ${adsControl.ads?.type} onAdLoaded"
                                    )
                                    nativeCallBack?.onAdLoaded()
                                    displayNativeAd(
                                        activity,
                                        adsPlaceHolder,
                                        nativeLayoutType,
                                        nativeAds[nativeLayoutType]
                                    )

                                }

                            }).withNativeAdOptions(
                                com.google.android.gms.ads.nativead.NativeAdOptions.Builder()
                                    .setAdChoicesPlacement(
                                        NativeAdOptions.ADCHOICES_TOP_RIGHT
                                    ).build()
                            )
                            .build()
                    adLoader.loadAd(AdRequest.Builder().build())

                }
            } else {
                Log.i("AdsInformation", "${adsControl.ads?.type} is already onPreloaded")
                nativeCallBack?.onPreloaded()
                displayNativeAd(
                    activity,
                    adsPlaceHolder,
                    nativeLayoutType,
                    nativeAds[nativeLayoutType]
                )
            }
        } catch (ex: Exception) {
            Log.e("AdsInformation", "${ex.message}")
            nativeCallBack?.onAdFailedToLoad("${ex.message}")
        }
    }

    private fun displayNativeAd(
        activity: Activity?,
        adMobNativeContainer: FrameLayout,
        nativeLayoutType: NativeLayoutType,
        nativeAd: NativeAd?
    ) {
        activity?.let { mActivity ->
            try {
                if (!mActivity.isActivityExist()) return
                nativeAd?.let { ad ->
                    val inflater = LayoutInflater.from(mActivity)

                    val adView: NativeAdView = when (nativeLayoutType) {
                        NativeLayoutType.SPLASH_LANGUAGE,
                        NativeLayoutType.ONBOARDING -> inflater.inflate(
                            R.layout.native_language,
                            null
                        ) as NativeAdView

                        NativeLayoutType.HOME -> inflater.inflate(
                            R.layout.native_home,
                            null
                        ) as NativeAdView

                    }
                    val viewGroup: ViewGroup? = adView.parent as ViewGroup?
                    viewGroup?.removeView(adView)

                    adMobNativeContainer.removeAllViews()
                    adMobNativeContainer.addView(adView)

                    when (nativeLayoutType) {
                        NativeLayoutType.SPLASH_LANGUAGE,
                        NativeLayoutType.ONBOARDING,
                        NativeLayoutType.HOME -> {
                            val mediaView: MediaView = adView.findViewById(R.id.media_view)
                            adView.mediaView = mediaView
                        }

                        else -> {}
                    }

                    // Set other ad assets.
                    adView.headlineView = adView.findViewById(R.id.ad_headline)
                    adView.bodyView = adView.findViewById(R.id.ad_body)
                    adView.callToActionView = adView.findViewById(R.id.ad_call_to_action)
                    adView.iconView = adView.findViewById(R.id.ad_app_icon)

                    //Headline
                    adView.headlineView?.let { headline ->
                        (headline as TextView).text = ad.headline
                        headline.isSelected = true
                    }

                    //Body
                    adView.bodyView?.let { bodyView ->
                        if (ad.body == null) {
                            bodyView.visibility = View.INVISIBLE
                        } else {
                            bodyView.visibility = View.VISIBLE
                            (bodyView as TextView).text = ad.body
                        }
                    }

                    //Call to Action
                    adView.callToActionView?.let { ctaView ->
                        if (ad.callToAction == null) {
                            ctaView.visibility = View.GONE
                        } else {
                            ctaView.visibility = View.VISIBLE
                            (ctaView as Button).text = ad.callToAction
                        }
                    }

                    //Icon
                    adView.iconView?.let { iconView ->
                        when (nativeLayoutType) {
                            NativeLayoutType.HOME -> {
                                iconView.visibility = View.GONE
                            }

                            else -> {
                                if (ad.icon == null) {
                                    iconView.visibility = View.GONE
                                } else {
                                    (iconView as ImageView).setImageDrawable(ad.icon?.drawable)
                                    iconView.visibility = View.VISIBLE
                                }
                            }
                        }
                    }

                    adView.advertiserView?.let { adverView ->
                        if (ad.advertiser == null) {
                            adverView.visibility = View.GONE
                        } else {
                            (adverView as TextView).text = ad.advertiser
                            adverView.visibility = View.GONE
                        }
                    }

                    adView.setNativeAd(ad)
                } ?: run {
                    Log.e("AdsInformation", "displayNativeAd: not found")
                    adMobNativeContainer.visibility = View.GONE
                }
            } catch (ex: Exception) {
                Log.e("AdsInformation", "displayNativeAd: ${ex.message}")
            }
        }
    }

    /**
     * only load native ad and show
     */
    fun loadNativeAds(
        activity: Activity?,
        adsControl: AdsControl,
        nativeLayoutType: NativeLayoutType,
        nativeCallBack: NativeCallBack? = null
    ) {
        val handlerException = CoroutineExceptionHandler { coroutineContext, throwable ->
            Log.e("AdsInformation", "${throwable.message}")
            nativeCallBack?.onAdFailedToLoad("${throwable.message}")
        }

        if (adsControl.isAppPurchased) {
            Log.e("AdsInformation", "${adsControl.ads?.type} onAdFailedToLoad -> Premium user")
            nativeCallBack?.onAdFailedToLoad("onAdFailedToLoad -> Premium user")
            return
        }

        if (adsControl.ads == null || adsControl.ads?.isEnabled == 0) {
            Log.e(
                "AdsInformation",
                "${adsControl.ads?.type} onAdFailedToLoad -> Remote config is off"
            )
            nativeCallBack?.onAdFailedToLoad("onAdFailedToLoad -> Remote config is off")
            return
        }

        if (adsControl.isInternetConnected.not()) {
            Log.e(
                "AdsInformation",
                "${adsControl.ads?.type} onAdFailedToLoad -> Internet is not connected"
            )
            nativeCallBack?.onAdFailedToLoad("onAdFailedToLoad -> Internet is not connected")
            return
        }

        if (activity == null) {
            Log.e("AdsInformation", "${adsControl.ads?.type} onAdFailedToLoad -> Context is null")
            nativeCallBack?.onAdFailedToLoad("onAdFailedToLoad -> Context is null")
            return
        }

        if (activity.isFinishing || activity.isDestroyed) {
            Log.e(
                "AdsInformation",
                "${adsControl.ads?.type} onAdFailedToLoad -> activity is finishing or destroyed"
            )
            nativeCallBack?.onAdFailedToLoad("onAdFailedToLoad -> activity is finishing or destroyed")
            return
        }

        if (adsControl.ads?.adID?.trim()?.isEmpty() == true) {
            Log.e("AdsInformation", "${adsControl.ads?.type} onAdFailedToLoad -> Ad id is empty")
            nativeCallBack?.onAdFailedToLoad("onAdFailedToLoad -> Ad id is empty")
            return
        }

        try {
            val existingAd = nativeAds[nativeLayoutType]

            if (existingAd == null) {
                CoroutineScope(Dispatchers.Main + handlerException).launch {
                    val builder: AdLoader.Builder =
                        AdLoader.Builder(activity, adsControl.ads!!.adID)
                    val adLoader =
                        builder.forNativeAd { unifiedNativeAd: NativeAd? ->
                            nativeAds[nativeLayoutType] = unifiedNativeAd
                        }
                            .withAdListener(object : AdListener() {
                                override fun onAdImpression() {
                                    super.onAdImpression()
                                    Log.d(
                                        "AdsInformation",
                                        "admob ${adsControl.ads?.type} onAdImpression"
                                    )
                                    nativeCallBack?.onAdImpression()
                                }

                                override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                                    Log.e(
                                        "AdsInformation",
                                        "admob ${adsControl.ads?.type} onAdFailedToLoad: ${loadAdError.message}"
                                    )
                                    nativeCallBack?.onAdFailedToLoad(loadAdError.message)
                                    nativeAds[nativeLayoutType] = null
                                    super.onAdFailedToLoad(loadAdError)
                                }

                                override fun onAdLoaded() {
                                    super.onAdLoaded()
                                    Log.i(
                                        "AdsInformation",
                                        "admob ${adsControl.ads?.type} onAdLoaded"
                                    )
                                    nativeCallBack?.onAdLoaded()
                                }

                            }).withNativeAdOptions(
                                com.google.android.gms.ads.nativead.NativeAdOptions.Builder()
                                    .setAdChoicesPlacement(
                                        NativeAdOptions.ADCHOICES_TOP_RIGHT
                                    ).build()
                            )
                            .build()
                    adLoader.loadAd(AdRequest.Builder().build())

                }
            } else {
                Log.i("AdsInformation", "${adsControl.ads?.type} is already onPreloaded")
                nativeCallBack?.onPreloaded()
            }
        } catch (ex: Exception) {
            Log.e("AdsInformation", "${ex.message}")
            nativeCallBack?.onAdFailedToLoad("${ex.message}")
        }
    }

    fun showNativeAd(
        activity: Activity?,
        adsPlaceHolder: FrameLayout,
        nativeLayoutType: NativeLayoutType,
        onAdShown: (() -> Unit)? = null,
        onAdFailed: (() -> Unit)? = null
    ) {
        if (isPremiumUser()) {
            Log.e("AdsInformation", "${nativeLayoutType.name} show -> Premium user")
            nativeAds[nativeLayoutType]?.destroy()
            nativeAds[nativeLayoutType] = null
            adsPlaceHolder.visibility = View.GONE
            onAdFailed?.invoke()
            return
        }
        activity?.let { mActivity ->
            try {
                if (!mActivity.isActivityExist()) {
                    onAdFailed?.invoke()
                    return
                }

                nativeAds[nativeLayoutType]?.let { ad ->
                    adsPlaceHolder.visibility = View.VISIBLE

                    val inflater = LayoutInflater.from(mActivity)

                    val adView: NativeAdView = when (nativeLayoutType) {
                        NativeLayoutType.SPLASH_LANGUAGE,
                        NativeLayoutType.ONBOARDING -> inflater.inflate(
                            R.layout.native_language,
                            null
                        ) as NativeAdView

                        NativeLayoutType.HOME -> inflater.inflate(
                            R.layout.native_home,
                            null
                        ) as NativeAdView

                    }

                    adsPlaceHolder.removeAllViews()
                    adsPlaceHolder.addView(adView)

                    when (nativeLayoutType) {
                        NativeLayoutType.SPLASH_LANGUAGE,
                        NativeLayoutType.ONBOARDING,
                        NativeLayoutType.HOME -> {
                            adView.mediaView = adView.findViewById(R.id.media_view)
                        }

                        else -> {}
                    }

                    adView.headlineView = adView.findViewById(R.id.ad_headline)
                    adView.bodyView = adView.findViewById(R.id.ad_body)
                    adView.callToActionView = adView.findViewById(R.id.ad_call_to_action)
                    adView.iconView = adView.findViewById(R.id.ad_app_icon)

                    (adView.headlineView as? TextView)?.apply {
                        text = ad.headline
                        isSelected = true
                    }

                    (adView.bodyView as? TextView)?.apply {
                        if (ad.body == null) {
                            visibility = View.INVISIBLE
                        } else {
                            visibility = View.VISIBLE
                            text = ad.body
                        }
                    }

                    (adView.callToActionView as? Button)?.apply {
                        if (ad.callToAction == null) {
                            visibility = View.GONE
                        } else {
                            visibility = View.VISIBLE
                            text = ad.callToAction
                        }
                    }

                    (adView.iconView as? ImageView)?.apply {
                        when (nativeLayoutType) {
                            NativeLayoutType.HOME -> {
                                visibility = View.GONE
                            }

                            else -> {
                                if (ad.icon == null) {
                                    visibility = View.GONE
                                } else {
                                    setImageDrawable(ad.icon?.drawable)
                                    visibility = View.VISIBLE
                                }
                            }
                        }

                    }

                    adView.setNativeAd(ad)

                    // Native successfully attached to view.
                    // Unit keeps this let-block non-null so the "?: run" below
                    // doesn't hide the ad when no onAdShown callback is passed.
                    onAdShown?.invoke()
                    Unit
                } ?: run {
                    adsPlaceHolder.visibility = View.GONE
                    onAdFailed?.invoke()
                }
            } catch (ex: Exception) {
                Log.e("AdsInformation", "displayNativeAd: ${ex.message}")
                onAdFailed?.invoke()
            }
        } ?: onAdFailed?.invoke()
    }

    fun isNativeLoaded(nativeLayoutType: NativeLayoutType): Boolean {
        return nativeAds[nativeLayoutType] != null
    }

    fun replaceAd(old: NativeLayoutType, new: NativeLayoutType) {
        nativeAds[new] = nativeAds[old]
        nativeAds[old] = null
    }


    /** Call once the ad's screen is gone: a native ad that is not destroyed keeps its WebView and tracking alive. */
    fun dismissNative(nativeLayoutType: NativeLayoutType) {
        nativeAds[nativeLayoutType]?.destroy()
        nativeAds[nativeLayoutType] = null
    }

}