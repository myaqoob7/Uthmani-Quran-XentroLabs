package com.uthmani.quran.holyquran.presentation.base.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.fragment.app.Fragment
import androidx.viewbinding.ViewBinding
import com.uthmani.quran.holyquran.ads.banners.AdmobBanner
import com.uthmani.quran.holyquran.ads.banners.enums.BannerPosition
import com.uthmani.quran.holyquran.ads.utils.constants.AdsProviderType.bannerFeatures
import com.uthmani.quran.holyquran.managers.koin.DiComponent

abstract class BaseFragment<T : ViewBinding>(private val bindingFactory: (LayoutInflater) -> T) :
    Fragment() {

    /**
     * These properties are only valid between onCreateView and onDestroyView
     * @property binding
     *          -> after onCreateView
     *          -> before onDestroyView
     */
    var _binding: T? = null
    val binding get() = _binding!!

    private var hasInitializedRootView = false

    /** "banner_features" banner of this screen, if it shows one. */
    private var featureBanner: AdmobBanner? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = bindingFactory(layoutInflater)
        onCreateView()
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        if (!hasInitializedRootView) {
            hasInitializedRootView = true
            onSingleViewCreated()
        }
        onViewCreated()
    }

    open fun onSingleViewCreated() {}

    abstract fun onViewCreated()

    open fun onCreateView() {}

    override fun onResume() {
        super.onResume()
        featureBanner?.bannerOnResume()
    }

    override fun onPause() {
        featureBanner?.bannerOnPause()
        super.onPause()
    }

    /**
     * Loads the shared "banner_features" banner into [adsPlaceHolder].
     * A banner left from an earlier view of this fragment is destroyed first.
     */
    protected fun loadFeatureBanner(adsPlaceHolder: FrameLayout) {
        destroyFeatureBanner()
        val banner = AdmobBanner()
        featureBanner = banner
        banner.loadBannerAds(
            activity = activity,
            adsPlaceHolder = adsPlaceHolder,
            adsControl = DiComponent().adsViewModel.getAdConfig(bannerFeatures),
            bannerPosition = BannerPosition.BOTTOM
        )
    }

    private fun destroyFeatureBanner() {
        featureBanner?.bannerOnDestroy()
        featureBanner = null
    }

    override fun onDestroyView() {
        // The banner sits in this view; keeping it after the view is gone leaks its WebView.
        destroyFeatureBanner()
        _binding = null
        super.onDestroyView()
    }

    override fun onDestroy() {
        destroyFeatureBanner()
        super.onDestroy()
    }

}
