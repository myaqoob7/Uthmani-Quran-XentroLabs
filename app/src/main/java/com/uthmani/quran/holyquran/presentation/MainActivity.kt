package com.uthmani.quran.holyquran.presentation

import android.Manifest
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.os.Build
import android.util.Log
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import com.uthmani.quran.holyquran.R
import com.uthmani.quran.holyquran.ads.banners.AdmobBanner
import com.uthmani.quran.holyquran.ads.banners.callbacks.BannerCallBack
import com.uthmani.quran.holyquran.ads.banners.enums.BannerPosition
import com.uthmani.quran.holyquran.ads.interstitial.AdmobInterstitial
import com.uthmani.quran.holyquran.ads.interstitial.callbacks.InterstitialOnShowCallBack
import com.uthmani.quran.holyquran.ads.interstitial.enums.InterType
import com.uthmani.quran.holyquran.ads.utils.constants.AdsConstants.totalAllCounter
import com.uthmani.quran.holyquran.ads.utils.constants.AdsProviderType.bannerHome
import com.uthmani.quran.holyquran.ads.utils.constants.AdsProviderType.interAll
import com.uthmani.quran.holyquran.common.fcm.SonicFcmManager
import com.uthmani.quran.holyquran.common.firebase.EventsProvider.MAIN_SCREEN
import com.uthmani.quran.holyquran.common.firebase.FirebaseUtils.postFirebaseEvent
import com.uthmani.quran.holyquran.databinding.ActivityMainBinding
import com.uthmani.quran.holyquran.managers.koin.DiComponent
import com.uthmani.quran.holyquran.presentation.base.activities.BaseActivity
import com.uthmani.quran.holyquran.presentation.dialogs.exitDialog
import com.uthmani.quran.holyquran.utils.extentions.goBackPressed
import com.uthmani.quran.holyquran.utils.extentions.launchWhenResumed
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : BaseActivity<ActivityMainBinding>(ActivityMainBinding::inflate) {

    private var navController: NavController? = null
    private val diComponent by lazy { DiComponent() }

    private var isBannerShown = false
    private val admobBanner by lazy { AdmobBanner() }
    private val admobInterstitial by lazy { AdmobInterstitial() }

    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreated() {
        initInsets()
        initNavController()
        initNavListener()
        keepHomeBannerOnHomeOnly()
        loadAds()

        lifecycleScope.launch(Dispatchers.Default) {
            SonicFcmManager.setupFcm(this@MainActivity)
        }
        MAIN_SCREEN.postFirebaseEvent()
        lifecycleScope.launch {
            delay(2000)
            launchWhenResumed { requestNotificationPermission() }
        }

        goBackPressed {
            backPressDecision()
        }
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            when {
                ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED -> Unit

                else -> {
                    launchWhenResumed {
                        try {
                            requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } catch (ex: Exception) {
                            ex.printStackTrace()
                        }
                    }
                }
            }
        }
    }

    /**
     * Screens draw under the status bar (the home header is green up to the top edge),
     * so only the side and bottom insets are applied here. Each screen pads its own top
     * with applyStatusBarPadding().
     */
    private fun initInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            // In landscape the navigation bar and the camera cutout sit at the sides
            val sides = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            val bottom = if (insets.isVisible(WindowInsetsCompat.Type.ime())) {
                insets.getInsets(WindowInsetsCompat.Type.ime()).bottom
            } else systemBars.bottom
            view.setPadding(sides.left, 0, sides.right, bottom)
            insets
        }
        ViewCompat.requestApplyInsets(binding.root)
    }

    private fun initNavController() {
        navController =
            (supportFragmentManager.findFragmentById(binding.mainNavHostFragment.id) as NavHostFragment).navController
    }

    private val navDestinationListener =
        NavController.OnDestinationChangedListener { _, destination, _ ->
            // Every screen has the dark illustrated header, so the status bar icons stay light
            val isLightTheme = resources.getBoolean(R.bool.isLightTheme)
            WindowInsetsControllerCompat(window, window.decorView).apply {
                isAppearanceLightStatusBars = false
                isAppearanceLightNavigationBars = isLightTheme
            }
            val isLandscape =
                resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
            // In landscape the side inset (camera cutout, navigation bar) shows this
            // background: it matches the dark home panel and premium screen there
            binding.root.setBackgroundColor(
                ContextCompat.getColor(
                    this,
                    when {
                        !isLandscape -> R.color.background
                        destination.id == R.id.premiumFragment -> R.color.premium_background
                        destination.id == R.id.quranFragment -> R.color.heroEnd
                        else -> R.color.background
                    }
                )
            )
            // "banner_home" belongs to the home screen only
            if (destination.id == R.id.quranFragment) showBanner() else hideBanner()
        }

    private fun initNavListener() {
        navController?.addOnDestinationChangedListener(navDestinationListener)
    }

    private fun backPressDecision() {
        when (navController?.currentDestination?.id) {
            R.id.quranFragment -> exitDialog { finish() }
            else -> navController?.popBackStack()
        }
    }

    // --------------------------------------------------------------------
    // Ads
    // --------------------------------------------------------------------

    private fun loadAds() {
        loadHomeBanner()
        initAppOpen()
    }

    private fun hideBanner() {
        binding.adsPlaceHolder.visibility = View.GONE
    }

    private fun showBanner() {
        if (isBannerShown) {
            binding.adsPlaceHolder.visibility = View.VISIBLE
        }
    }

    private fun loadHomeBanner() {
        if (diComponent.internetManager.isInternetConnected.not() || diComponent.sharedPrefManager.isAppPurchased) return

        Log.d("AdsInformation", "Call Home Banner")
        admobBanner.loadBannerAds(
            activity = this@MainActivity,
            adsPlaceHolder = binding.adsPlaceHolder,
            adsControl = diComponent.adsViewModel.getAdConfig(bannerHome),
            bannerPosition = BannerPosition.BOTTOM,
            bannerCallBack = object : BannerCallBack {
                override fun onAdFailedToLoad(adError: String) {
                    isBannerShown = false
                }

                override fun onAdLoaded() {
                    isBannerShown = true
                    applyHomeBannerVisibility()
                }
            }
        )
        // Loading makes the holder visible; apply the current screen's rule again.
        applyHomeBannerVisibility()
    }

    /**
     * The home banner belongs to the home screen only. Inner screens show their own banner,
     * so whatever makes the home holder visible (a late ad load, a recreated activity),
     * hide it again on any other screen. Otherwise two banners stack there.
     */
    private fun keepHomeBannerOnHomeOnly() {
        val holder = binding.adsPlaceHolder
        holder.viewTreeObserver.addOnGlobalLayoutListener {
            if (holder.visibility == View.VISIBLE &&
                navController?.currentDestination?.id != R.id.quranFragment
            ) {
                holder.visibility = View.GONE
            }
        }
    }

    private fun applyHomeBannerVisibility() {
        if (isFinishing || isDestroyed) return
        if (navController?.currentDestination?.id == R.id.quranFragment) showBanner() else hideBanner()
    }

    private fun initAppOpen() {
        // Only create the app open manager here. The ad is not preloaded;
        // it is loaded when the app comes back to the foreground.
        diComponent.admobAppOpen.appOpenInit()
    }

    /**
     * "inter_all", called after a home item is clicked: shows the interstitial when it is
     * ready, otherwise counts the click and loads it once the remote counter is reached.
     */
    fun onHomeItemInter() {
        if (isFinishing || isDestroyed) return
        if (admobInterstitial.isInterstitialLoaded(InterType.INTER_ALL)) {
            showInterAll()
        } else {
            loadInterAll()
        }
    }

    private fun showInterAll() {
        admobInterstitial.showInterstitialAd(
            this,
            InterType.INTER_ALL,
            object : InterstitialOnShowCallBack {
                override fun onAdFailedToShowFullScreenContent() {
                    loadInterAll()
                }
            }
        )
    }

    private fun loadInterAll() {
        val adConfig = diComponent.adsViewModel.getAdConfig(interAll)
        adConfig.ads?.let { ad ->
            admobInterstitial.apply {
                val splashType = when {
                    isInterstitialLoaded(InterType.SPLASH_FT) -> InterType.SPLASH_FT
                    isInterstitialLoaded(InterType.SPLASH_ST) -> InterType.SPLASH_ST
                    else -> null
                }
                splashType?.let {
                    replaceAd(it, InterType.INTER_ALL)
                    Log.i("AdsInformation", "$splashType is already loaded")
                }
                if (isInterstitialLoaded(InterType.INTER_ALL)) {
                    Log.i("AdsInformation", "INTER_ALL is already loaded")
                    totalAllCounter = 1
                    return
                }

                if (totalAllCounter >= ad.counter) {
                    totalAllCounter = 1
                    Log.d("AdsInformation", "Request INTER_ALL Inter")
                    loadInterstitialAd(
                        activity = this@MainActivity,
                        adsControl = adConfig,
                        interType = InterType.INTER_ALL
                    )
                } else {
                    totalAllCounter += 1
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        admobBanner.bannerOnResume()
    }

    override fun onPause() {
        admobBanner.bannerOnPause()
        super.onPause()
    }

    override fun onDestroy() {
        navController?.removeOnDestinationChangedListener(navDestinationListener)
        admobBanner.bannerOnDestroy()
        super.onDestroy()
    }
}
