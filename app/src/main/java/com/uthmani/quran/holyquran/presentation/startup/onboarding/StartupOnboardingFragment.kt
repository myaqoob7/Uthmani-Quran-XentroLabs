package com.uthmani.quran.holyquran.presentation.startup.onboarding

import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import androidx.core.content.ContextCompat
import androidx.viewpager2.widget.ViewPager2
import com.uthmani.quran.holyquran.R
import com.uthmani.quran.holyquran.ads.natives.AdmobNative
import com.uthmani.quran.holyquran.ads.natives.callbacks.NativeCallBack
import com.uthmani.quran.holyquran.ads.natives.enums.NativeLayoutType
import com.uthmani.quran.holyquran.ads.utils.constants.AdsProviderType.nativeOnboarding
import com.uthmani.quran.holyquran.ads.utils.constants.AdsProviderType.nativeSplashLanguage
import com.uthmani.quran.holyquran.ads.utils.models.AdsControl
import com.uthmani.quran.holyquran.common.firebase.EventsProvider.STARTUP_ONBOARDING_SCREEN
import com.uthmani.quran.holyquran.common.firebase.FirebaseUtils.postFirebaseEvent
import com.uthmani.quran.holyquran.managers.koin.DiComponent
import com.uthmani.quran.holyquran.databinding.FragmentStartupOnboardingBinding
import com.uthmani.quran.holyquran.utils.listeners.RapidSafeListener.setOnRapidClickSafeListener
import com.uthmani.quran.holyquran.utils.extentions.applySystemBarsPadding
import com.uthmani.quran.holyquran.utils.extentions.navigateTo
import com.uthmani.quran.holyquran.presentation.base.fragments.BaseFragment
import com.uthmani.quran.holyquran.presentation.startup.StartupActivity
import com.uthmani.quran.holyquran.utils.helpers.LocaleHelper

/**
 * First-run onboarding: Splash -> Language -> Onboarding -> Main.
 * Shows only a native ad (no interstitial).
 */
class StartupOnboardingFragment :
    BaseFragment<FragmentStartupOnboardingBinding>(FragmentStartupOnboardingBinding::inflate) {

    private val diComponent by lazy { DiComponent() }
    private val admobNative by lazy { AdmobNative() }

    private val pages = OnboardingPage.pages
    private var currentPage = 0
    private var isRestored = false

    private val pageCallback = object : ViewPager2.OnPageChangeCallback() {
        override fun onPageSelected(position: Int) {
            currentPage = position
            updateIndicator(position)
            updateButtons(position)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        isRestored = savedInstanceState != null
        currentPage = savedInstanceState?.getInt(KEY_PAGE) ?: 0
    }

    override fun onViewCreated() {
        // Apply the language picked on the previous screen. This recreates the
        // activity once and this screen comes back in the chosen language.
        val languageCode = diComponent.sharedPrefManager.appLanguageCode
        val currentCode = resources.configuration.locales[0]?.language
        if (!currentCode.equals(languageCode, ignoreCase = true)) {
            LocaleHelper.applyLanguage(requireContext().applicationContext)
        }

        if (!isRestored) STARTUP_ONBOARDING_SCREEN.postFirebaseEvent()
        binding.root.applySystemBarsPadding()

        setupPager()
        setupClicks()
        showNativeAd()
    }

    private fun setupPager() {
        binding.onboardPager.adapter = OnboardingPagerAdapter(pages)
        binding.onboardPager.offscreenPageLimit = 1
        buildIndicator()
        binding.onboardPager.registerOnPageChangeCallback(pageCallback)
        binding.onboardPager.setCurrentItem(currentPage, false)
        updateIndicator(currentPage)
        updateButtons(currentPage)
    }

    private fun setupClicks() {
        binding.btnNext.setOnRapidClickSafeListener {
            val next = binding.onboardPager.currentItem + 1
            if (next < pages.size) {
                binding.onboardPager.currentItem = next
            } else {
                finishOnboarding()
            }
        }
    }

    private fun finishOnboarding() {
        diComponent.sharedPrefManager.isFirstTimeEnter = false
        val startupActivity = activity as? StartupActivity ?: return
        if (startupActivity.canShowStartupPremium()) {
            navigateTo(
                R.id.startupOnboardingFragment,
                StartupOnboardingFragmentDirections.actionStartupOnboardingFragmentToStartupPremiumFragment()
            )
        } else {
            startupActivity.moveActivity()
        }
    }

    private fun buildIndicator() {
        val container = binding.onboardIndicator
        container.removeAllViews()
        val size = resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._6sdp)
        val gap = resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._3sdp)
        repeat(pages.size) {
            val dot = View(requireContext())
            dot.layoutParams = LinearLayout.LayoutParams(size, size).apply {
                marginStart = gap
                marginEnd = gap
            }
            container.addView(dot)
        }
    }

    private fun updateIndicator(position: Int) {
        val container = binding.onboardIndicator
        val size = resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._6sdp)
        val activeWidth = resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._18sdp)
        for (i in 0 until container.childCount) {
            val dot = container.getChildAt(i)
            val active = i == position
            dot.background = ContextCompat.getDrawable(
                requireContext(),
                if (active) R.drawable.bg_onboard_dot_active else R.drawable.bg_onboard_dot
            )
            val lp = dot.layoutParams as LinearLayout.LayoutParams
            lp.width = if (active) activeWidth else size
            dot.layoutParams = lp
        }
    }

    private fun updateButtons(position: Int) {
        val isLast = position == pages.lastIndex
        binding.btnNext.setText(if (isLast) R.string.get_started else R.string.next)
    }

    /**
     * Same native setup as the language screen, but loaded here: the ad space
     * stays reserved (empty) and the ad is shown as soon as it loads.
     */
    private fun showNativeAd() {
        admobNative.loadShowNativeAds(
            activity = activity,
            adsPlaceHolder = binding.adsPlaceHolder,
            adsControl = onboardingAdsControl(),
            nativeLayoutType = NativeLayoutType.ONBOARDING,
            nativeCallBack = object : NativeCallBack {
                override fun onAdFailedToLoad(adError: String) {
                    if (isAdded && view != null) binding.adsPlaceHolder.visibility = View.GONE
                }
            }
        )
    }

    /** "native_onboarding" from remote config; falls back to the language native's unit. */
    private fun onboardingAdsControl(): AdsControl {
        val own = diComponent.adsViewModel.getAdConfig(nativeOnboarding)
        return if (own.ads != null) own else diComponent.adsViewModel.getAdConfig(nativeSplashLanguage)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(KEY_PAGE, currentPage)
    }

    override fun onDestroyView() {
        binding.onboardPager.unregisterOnPageChangeCallback(pageCallback)
        super.onDestroyView()
    }

    override fun onDestroy() {
        // Keep the ad across the language recreate; drop it once onboarding is left for good.
        if (activity?.isChangingConfigurations != true) {
            admobNative.dismissNative(NativeLayoutType.ONBOARDING)
        }
        super.onDestroy()
    }

    companion object {
        private const val KEY_PAGE = "onboarding_page"
    }
}
