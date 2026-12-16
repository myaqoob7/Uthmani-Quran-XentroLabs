package com.uthmani.quran.holyquran.presentation.startup

import androidx.lifecycle.lifecycleScope
import com.uthmani.quran.holyquran.R
import com.uthmani.quran.holyquran.ads.interstitial.AdmobInterstitial
import com.uthmani.quran.holyquran.ads.interstitial.callbacks.InterstitialOnShowCallBack
import com.uthmani.quran.holyquran.ads.interstitial.enums.InterType
import com.uthmani.quran.holyquran.ads.natives.AdmobNative
import com.uthmani.quran.holyquran.ads.natives.enums.NativeLayoutType
import com.uthmani.quran.holyquran.common.fcm.SonicFcmManager
import com.uthmani.quran.holyquran.common.firebase.EventsProvider.STARTUP_LANGUAGE_SCREEN
import com.uthmani.quran.holyquran.common.firebase.FirebaseUtils.postFirebaseEvent
import com.uthmani.quran.holyquran.data.offline.language.DpLanguages
import com.uthmani.quran.holyquran.databinding.FragmentStartupLanguageBinding
import com.uthmani.quran.holyquran.managers.koin.DiComponent
import com.uthmani.quran.holyquran.presentation.base.fragments.BaseFragment
import com.uthmani.quran.holyquran.presentation.extras.language.adapters.AdapterLanguage
import com.uthmani.quran.holyquran.presentation.extras.language.models.LanguageItem
import com.uthmani.quran.holyquran.utils.extentions.applyStatusBarPadding
import com.uthmani.quran.holyquran.utils.extentions.applySystemBarsPadding
import com.uthmani.quran.holyquran.utils.extentions.navigateTo
import com.uthmani.quran.holyquran.utils.listeners.RapidSafeListener.setOnRapidClickSafeListener
import kotlinx.coroutines.launch

class StartupLanguageFragment :
    BaseFragment<FragmentStartupLanguageBinding>(FragmentStartupLanguageBinding::inflate) {

    private val dpLanguages by lazy { DpLanguages() }
    private val diComponent by lazy { DiComponent() }

    private val admobNative by lazy { AdmobNative() }
    private val admobInterstitial by lazy { AdmobInterstitial() }

    private val adapterLanguage by lazy {
        AdapterLanguage { languageItem ->
            onLanguageSelected(languageItem)
        }
    }

    override fun onViewCreated() {
        binding.header.applyStatusBarPadding()
        binding.root.applySystemBarsPadding(top = false, bottom = true)
        STARTUP_LANGUAGE_SCREEN.postFirebaseEvent()
        initRecyclerView()
        setupClicks()
        showNativeAd()
    }

    private fun initRecyclerView() {
        binding.languageRecyclerview.adapter = adapterLanguage
        loadLanguages()
    }

    private fun loadLanguages() {
        val list = dpLanguages.getLanguagesList(diComponent.sharedPrefManager.appLanguageCode)
        adapterLanguage.submitList(list)
    }

    private fun onLanguageSelected(languageItem: LanguageItem) {
        val oldCode = diComponent.sharedPrefManager.appLanguageCode
        if (oldCode != languageItem.languageCode) {
            viewLifecycleOwner.lifecycleScope.launch {
                SonicFcmManager.updateLanguage(oldCode, languageItem.languageCode)
            }
        }
        diComponent.sharedPrefManager.appLanguageCode = languageItem.languageCode
        adapterLanguage.submitList(dpLanguages.getLanguagesList(languageItem.languageCode))
    }

    private fun setupClicks() {
        binding.btnContinue.setOnRapidClickSafeListener {
            // The selected language is applied on the onboarding screen, so it
            // is shown (and recreated) in the chosen language.
            showInterThen { moveToOnboarding() }
        }
    }

    private fun moveToOnboarding() {
        if (!isAdded) return
        navigateTo(
            R.id.startupLanguageFragment,
            StartupLanguageFragmentDirections.actionStartupLanguageFragmentToStartupOnboardingFragment()
        )
    }

    /** Native preloaded on the splash ("native_splash_language"). */
    private fun showNativeAd() {
        admobNative.showNativeAd(
            activity = activity,
            adsPlaceHolder = binding.adsPlaceHolder,
            nativeLayoutType = NativeLayoutType.SPLASH_LANGUAGE
        )
    }

    /** Splash first-time interstitial, if it is still unused. */
    private fun showInterThen(callback: () -> Unit) {
        admobInterstitial.showInterstitialAd(
            activity,
            InterType.SPLASH_FT,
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

    override fun onDestroyView() {
        // The ad is shown once; it is destroyed with the view that displays it.
        // When the device is turned the screen is rebuilt and shows the same ad again.
        if (activity?.isChangingConfigurations != true) {
            admobNative.dismissNative(NativeLayoutType.SPLASH_LANGUAGE)
        }
        binding.languageRecyclerview.adapter = null
        super.onDestroyView()
    }
}
