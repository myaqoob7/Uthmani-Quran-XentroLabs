package com.uthmani.quran.holyquran.presentation.startup

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.animation.DecelerateInterpolator
import android.view.animation.OvershootInterpolator
import com.uthmani.quran.holyquran.BuildConfig
import com.uthmani.quran.holyquran.R
import com.uthmani.quran.holyquran.ads.AdsInitializer
import com.uthmani.quran.holyquran.ads.consent.callbacks.ConsentCallback
import com.uthmani.quran.holyquran.ads.consent.controller.ConsentController
import com.uthmani.quran.holyquran.ads.consent.utils.ConsentCountries
import com.uthmani.quran.holyquran.ads.interstitial.AdmobInterstitial
import com.uthmani.quran.holyquran.ads.interstitial.callbacks.InterstitialOnLoadCallBack
import com.uthmani.quran.holyquran.ads.interstitial.callbacks.InterstitialOnShowCallBack
import com.uthmani.quran.holyquran.ads.interstitial.enums.InterType
import com.uthmani.quran.holyquran.ads.natives.AdmobNative
import com.uthmani.quran.holyquran.ads.natives.callbacks.NativeCallBack
import com.uthmani.quran.holyquran.ads.natives.enums.NativeLayoutType
import com.uthmani.quran.holyquran.ads.utils.constants.AdsProviderType.interSplashFt
import com.uthmani.quran.holyquran.ads.utils.constants.AdsProviderType.interSplashSt
import com.uthmani.quran.holyquran.ads.utils.constants.AdsProviderType.nativeSplashLanguage
import com.uthmani.quran.holyquran.common.firebase.EventsProvider.SPLASH_FIRST_TIME_SCREEN
import com.uthmani.quran.holyquran.common.firebase.EventsProvider.SPLASH_SECOND_TIME_SCREEN
import com.uthmani.quran.holyquran.common.firebase.FirebaseUtils.postFirebaseEvent
import com.uthmani.quran.holyquran.databinding.FragmentStartupBinding
import com.uthmani.quran.holyquran.managers.koin.DiComponent
import com.uthmani.quran.holyquran.presentation.base.fragments.BaseFragment
import com.uthmani.quran.holyquran.utils.extentions.applySystemBarsPadding
import com.uthmani.quran.holyquran.utils.extentions.launchWhenResumed
import com.uthmani.quran.holyquran.utils.extentions.navigateTo
import com.uthmani.quran.holyquran.utils.helpers.withDelay

/**
 * Splash: Firebase Remote Config (ads JSON) + UMP consent, then the splash interstitial and
 * (first run) the language native are loaded. Moves on once everything is ready, or after
 * at most [MAX_WAIT_SECONDS] seconds.
 */
class StartupFragment :
    BaseFragment<FragmentStartupBinding>(FragmentStartupBinding::inflate) {

    private var mCounter: Int = 0
    private var mHandler: Handler? = Handler(Looper.getMainLooper())
    private val remoteRunner = Runnable { checkTimer() }

    private var isInterAdLoaded = false
    private var isNativeAdLoaded = false
    private var isFirebaseFetchSuccessfully = false
    private var isConsentFetched = false
    private var isConsentShown = false
    private var isMoving = false

    /** Turning the device recreated this screen after it had already decided to move on. */
    private var wasMovingBeforeRecreate = false

    private val diComponent by lazy { DiComponent() }

    private val admobNative by lazy { AdmobNative() }
    private val admobInterstitial by lazy { AdmobInterstitial() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        wasMovingBeforeRecreate = savedInstanceState?.getBoolean(KEY_IS_MOVING) == true
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(KEY_IS_MOVING, isMoving)
    }

    override fun onViewCreated() {
        initAnimations()
        if (wasMovingBeforeRecreate) {
            // The splash interstitial was already shown (or skipped) before the screen was
            // turned; loading and showing it again would show the user a second ad.
            isMoving = true
            launchWhenResumed { moveDecision() }
            return
        }
        getRemoteConfigValues()
        initConsentSdk()
        if (diComponent.sharedPrefManager.isFirstTimeEnter) {
            SPLASH_FIRST_TIME_SCREEN.postFirebaseEvent()
        } else {
            SPLASH_SECOND_TIME_SCREEN.postFirebaseEvent()
        }
    }

    private fun initAnimations() {
        binding.apply {
            root.applySystemBarsPadding()

            // The system splash shows the same emblem on the same emerald; carry it on.
            pattern.alpha = 0f
            pattern.animate().alpha(1f).setDuration(900).start()

            vGlow.alpha = 0f
            vGlow.scaleX = 0.7f
            vGlow.scaleY = 0.7f
            vGlow.animate().alpha(1f).scaleX(1f).scaleY(1f)
                .setDuration(1100)
                .setInterpolator(DecelerateInterpolator())
                .start()

            ivLogo.scaleX = 0.7f
            ivLogo.scaleY = 0.7f
            ivLogo.alpha = 0f
            ivLogo.animate()
                .scaleX(1f).scaleY(1f).alpha(1f)
                .setDuration(700)
                .setInterpolator(OvershootInterpolator(1.3f))
                .start()

            listOf(mtvAppName, mtvArabic, mtvTagline, mtvBismillah).forEachIndexed { index, view ->
                view.alpha = 0f
                view.translationY = 28f
                view.animate()
                    .alpha(1f).translationY(0f)
                    .setStartDelay(260L + index * 110L)
                    .setDuration(520)
                    .setInterpolator(DecelerateInterpolator())
                    .start()
            }

            listOf(pbLoading, mtvLoading).forEach { view ->
                view.alpha = 0f
                view.animate().alpha(1f).setStartDelay(800).setDuration(400).start()
            }
        }
    }

    private fun getRemoteConfigValues() {
        diComponent.remoteConfiguration.checkRemoteConfig { _ ->
            isFirebaseFetchSuccessfully = true
            if (isConsentFetched) {
                loadAds()
            }
        }
    }

    /**
     * Search "addTestDeviceHashedId" in logcat after running the application
     * and past that device id for debug
     */
    private fun initConsentSdk() {
        val isConsentRequired = BuildConfig.DEBUG ||
                context?.let { ConsentCountries.isConsentRequired(it) } ?: true
        if (diComponent.internetManager.isInternetConnected.not() || isConsentRequired.not()) {
            isConsentFetched = true
            if (isFirebaseFetchSuccessfully) {
                loadAds()
            }
            return
        }
        activity?.let {
            ConsentController(it).apply {
                initConsent("9156F00E3949139D3B272AF4D0173CF90", object : ConsentCallback {
                    override fun onAdsLoad(canRequestAd: Boolean) {
                        isConsentFetched = true
                        mCounter = 0
                        if (isFirebaseFetchSuccessfully) {
                            loadAds()
                        }
                    }

                    override fun onConsentFormShow() {
                        isConsentShown = true
                        stopHandler()
                    }

                    override fun onConsentFormDismissed() {
                        isConsentShown = false
                        resumeHandler()
                    }
                })
            }
        }
    }

    private fun checkTimer() {
        mHandler?.removeCallbacks(remoteRunner)
        if (mCounter < MAX_WAIT_SECONDS) {
            mCounter++
            if (isFirebaseFetchSuccessfully && isConsentFetched && isInterAdLoaded && isNativeAdLoaded) {
                moveNext()
            } else {
                mHandler?.postDelayed(remoteRunner, 1000)
            }
        } else {
            moveNext()
        }
    }

    private fun moveNext(timeMilli: Long = 500) {
        if (isConsentShown || isMoving) return
        isMoving = true
        stopHandler()
        withDelay(timeMilli) {
            if (!isAdded) return@withDelay
            launchWhenResumed {
                showInterThen {
                    moveDecision()
                }
            }
        }
    }

    private fun moveDecision() {
        if (diComponent.sharedPrefManager.isFirstTimeEnter) {
            firstTimeEnter()
        } else {
            secondTimeEnter()
        }
    }

    private fun firstTimeEnter() {
        launchWhenResumed {
            if (isAdded) {
                try {
                    navigateTo(
                        R.id.startupFragment,
                        StartupFragmentDirections.actionStartupFragmentToStartupLanguageFragment()
                    )
                } catch (ex: Exception) {
                    ex.printStackTrace()
                }
            }
        }
    }

    private fun secondTimeEnter() {
        launchWhenResumed {
            try {
                val startupActivity = activity as? StartupActivity ?: return@launchWhenResumed
                if (startupActivity.canShowStartupPremium()) {
                    navigateTo(
                        R.id.startupFragment,
                        StartupFragmentDirections.actionStartupFragmentToStartupPremiumFragment()
                    )
                } else {
                    startupActivity.moveActivity()
                }
            } catch (ex: Exception) {
                ex.printStackTrace()
            }
        }
    }

    private fun loadAds() {
        if (isAdded) {
            AdsInitializer.initialize(requireContext())
            loadLanguageNative()
            loadSplashInter()
        }
    }

    private fun loadLanguageNative() {
        if (diComponent.sharedPrefManager.isFirstTimeEnter) {
            Log.d("AdsInformation", "Call Language Native")
            admobNative.loadNativeAds(
                activity = activity,
                adsControl = diComponent.adsViewModel.getAdConfig(nativeSplashLanguage),
                nativeLayoutType = NativeLayoutType.SPLASH_LANGUAGE,
                object : NativeCallBack {
                    override fun onAdFailedToLoad(adError: String) {
                        isNativeAdLoaded = true
                    }

                    override fun onAdLoaded() {
                        isNativeAdLoaded = true
                    }

                    override fun onPreloaded() {
                        isNativeAdLoaded = true
                    }
                }
            )
        } else {
            isNativeAdLoaded = true
        }
    }

    private fun loadSplashInter() {
        Log.d("AdsInformation", "Request Splash Inter")
        val isFirstTime = diComponent.sharedPrefManager.isFirstTimeEnter
        val interTypeAd = if (isFirstTime) InterType.SPLASH_FT else InterType.SPLASH_ST
        val interIdType = if (isFirstTime) interSplashFt else interSplashSt
        admobInterstitial.loadInterstitialAd(
            activity = activity,
            adsControl = diComponent.adsViewModel.getAdConfig(interIdType),
            interType = interTypeAd,
            object : InterstitialOnLoadCallBack {
                override fun onAdFailedToLoad(adError: String) {
                    isInterAdLoaded = true
                }

                override fun onAdLoaded() {
                    isInterAdLoaded = true
                }

                override fun onPreloaded() {
                    isInterAdLoaded = true
                }
            }
        )
    }

    private fun showInterThen(callback: () -> Unit) {
        val interTypeAd =
            if (diComponent.sharedPrefManager.isFirstTimeEnter) InterType.SPLASH_FT else InterType.SPLASH_ST
        admobInterstitial.showInterstitialAd(
            activity,
            interTypeAd,
            object : InterstitialOnShowCallBack {
                override fun onAdDismissedFullScreenContent() {
                    callback()
                }

                override fun onAdFailedToShowFullScreenContent() {
                    callback()
                }
            }
        )
    }

    override fun onPause() {
        stopHandler()
        super.onPause()
    }

    override fun onResume() {
        super.onResume()
        resumeHandler()
    }

    private fun stopHandler() {
        mHandler?.removeCallbacks(remoteRunner)
    }

    private fun resumeHandler() {
        if (isMoving) return
        mHandler?.removeCallbacks(remoteRunner)
        mHandler?.post(remoteRunner)
    }

    override fun onDestroy() {
        stopHandler()
        mHandler = null
        super.onDestroy()
    }

    companion object {
        private const val MAX_WAIT_SECONDS = 12
        private const val KEY_IS_MOVING = "startup_is_moving"
    }
}
