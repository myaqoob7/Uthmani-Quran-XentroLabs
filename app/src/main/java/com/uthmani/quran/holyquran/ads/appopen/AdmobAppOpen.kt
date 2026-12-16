package com.uthmani.quran.holyquran.ads.appopen

import android.app.Activity
import android.app.Application
import android.app.Application.ActivityLifecycleCallbacks
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.OnLifecycleEvent
import androidx.lifecycle.ProcessLifecycleOwner
import com.uthmani.quran.holyquran.ads.utils.constants.AdsConstants.isAppOpenLoading
import com.uthmani.quran.holyquran.ads.utils.constants.AdsConstants.mAppOpenAd
import com.uthmani.quran.holyquran.ads.utils.constants.AdsProviderType.appOpen
import com.uthmani.quran.holyquran.managers.koin.DiComponent
import com.uthmani.quran.holyquran.presentation.dialogs.LoadingDialog
import com.uthmani.quran.holyquran.presentation.startup.StartupActivity
import com.google.android.gms.ads.AdActivity
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.appopen.AppOpenAd
import com.google.android.gms.ads.appopen.AppOpenAd.AppOpenAdLoadCallback
import java.util.Date

class AdmobAppOpen(private val application: Application) : LifecycleObserver,
    ActivityLifecycleCallbacks {

    private var currentActivity: Activity? = null
    private var loadTime: Long = 0
    private val diComponent by lazy { DiComponent() }
    private val loadingDialog by lazy { LoadingDialog() }
    // Read fresh each time so a purchase (or new remote config) takes effect immediately.
    private val adsControl get() = diComponent.adsViewModel.getAdConfig(appOpen)

    @OnLifecycleEvent(Lifecycle.Event.ON_START)
    fun onStart() {
        showAdIfAvailable()
    }

    fun appOpenInit() {
        Log.d("AdsInformation", "App-Open Initialize")
    }

    fun fetchAd() {
        if (isAdAvailable) return

        val loadCallback = object : AppOpenAdLoadCallback() {
            override fun onAdLoaded(appOpenAd: AppOpenAd) {
                isAppOpenLoading = false
                mAppOpenAd = appOpenAd
                Log.i("AdsInformation", "AppOpenAd loaded successfully")

                mAppOpenAd?.fullScreenContentCallback = object : FullScreenContentCallback() {
                    override fun onAdDismissedFullScreenContent() {
                        Log.d("AdsInformation", "AppOpenAd dismissed")
                        mAppOpenAd = null
//                        fetchAd()
                    }

                    override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                        Log.e("AdsInformation", "Failed to show AppOpenAd: $adError")
                        mAppOpenAd = null
                    }

                    override fun onAdShowedFullScreenContent() {
                        Log.d("AdsInformation", "AppOpenAd displayed")
                    }
                }

                loadTime = Date().time

                // The user is waiting on the loading screen: close it now, which shows the ad.
                if (loadingDialog.isShowing()) loadingDialog.hide()
            }

            override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                isAppOpenLoading = false
                mAppOpenAd = null
                Log.e("AdsInformation", "Failed to load AppOpenAd: $loadAdError")
                if (loadingDialog.isShowing()) loadingDialog.hide()
            }
        }

        if (adsControl.isAppPurchased.not() && adsControl.ads?.isEnabled == 1) {
            if (mAppOpenAd == null && !isAppOpenLoading) {
                isAppOpenLoading = true
                try {
                    AppOpenAd.load(
                        application,
                        adsControl.ads!!.adID,
                        AdRequest.Builder().build(),
                        loadCallback
                    )
                } catch (e: Exception) {
                    isAppOpenLoading = false
                    Log.e("AdsInformation", "Error loading AppOpenAd", e)
                }
            }
        }
    }

    private fun showAdIfAvailable() {
        if (!adsControl.isAppPurchased && adsControl.ads?.isEnabled == 1) {
            if (currentActivity.isExcludedFromAds()) return
            if (currentActivity == null) return
            try {
                if (isAdAvailable) {
                    currentActivity?.apply {
                        mAppOpenAd?.show(this)
                    }
                } else if (diComponent.internetManager.isInternetConnected) {
                    // Like the sample: load the ad behind a full-screen loading screen,
                    // then show it when the screen closes (ad loaded, failed or timed out).
                    fetchAd()
                    if (!isAppOpenLoading && !isAdAvailable) return
                    loadingDialog.show(currentActivity) {
                        val activity = currentActivity
                        if (isAdAvailable && activity != null &&
                            !activity.isFinishing && !activity.isDestroyed &&
                            !activity.isExcludedFromAds()
                        ) {
                            mAppOpenAd?.show(activity)
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e("AdsInformation", "Error showing AppOpenAd", e)
            }
        }
    }

    private fun Activity?.isExcludedFromAds(): Boolean {
        return this is StartupActivity || this is AdActivity
    }

    private fun wasLoadTimeLessThanNHoursAgo(): Boolean {
        val elapsedTime = Date().time - loadTime
        val fourHoursInMillis = 4 * 60 * 60 * 1000
        return elapsedTime < fourHoursInMillis
    }

    private val isAdAvailable: Boolean
        get() = mAppOpenAd != null && wasLoadTimeLessThanNHoursAgo()

    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {
        if (activity is AdActivity) {
            if (Build.VERSION.SDK_INT > Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                WindowCompat.setDecorFitsSystemWindows(activity.window, false)
                WindowInsetsControllerCompat(
                    activity.window,
                    activity.window.decorView
                ).let { controller ->
                    controller.hide(WindowInsetsCompat.Type.navigationBars())
                    controller.systemBarsBehavior =
                        WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                }
            }
        }
    }

    override fun onActivityStarted(activity: Activity) {
        currentActivity = activity
    }

    override fun onActivityResumed(activity: Activity) {
        currentActivity = activity
    }

    override fun onActivityStopped(activity: Activity) {
        currentActivity = null
    }

    override fun onActivityPaused(activity: Activity) {}

    override fun onActivitySaveInstanceState(activity: Activity, bundle: Bundle) {}

    override fun onActivityDestroyed(activity: Activity) {
        // The loading screen is a window on this activity; never leak it.
        if (loadingDialog.isShownOn(activity)) loadingDialog.hide()
        if (currentActivity === activity) currentActivity = null
    }

    init {
        application.registerActivityLifecycleCallbacks(this)
        ProcessLifecycleOwner.get().lifecycle.addObserver(this)
    }
}
