package com.uthmani.quran.holyquran.presentation.startup.premium

import android.view.View
import android.widget.TextView
import com.uthmani.quran.holyquran.R
import com.uthmani.quran.holyquran.billing.enums.InAppPlanType
import com.uthmani.quran.holyquran.billing.ids.SubscriptionIDs.PRODUCT_PREMIUM_MONTHLY
import com.uthmani.quran.holyquran.common.firebase.EventsProvider.SPLASH_PREMIUM_SCREEN
import com.uthmani.quran.holyquran.common.firebase.FirebaseUtils.postFirebaseEvent
import com.uthmani.quran.holyquran.databinding.FragmentStartupPremiumBinding
import com.uthmani.quran.holyquran.utils.listeners.RapidSafeListener.setOnRapidClickSafeListener
import com.uthmani.quran.holyquran.utils.utilities.privacyPolicy
import com.uthmani.quran.holyquran.utils.extentions.applySystemBarsPadding
import com.uthmani.quran.holyquran.utils.extentions.goBackPressed
import com.uthmani.quran.holyquran.utils.extentions.startSmoothShakeLoop
import com.uthmani.quran.holyquran.presentation.extras.premium.BasePremiumFragment
import com.uthmani.quran.holyquran.presentation.startup.StartupActivity

/** Premium offer shown during startup (after onboarding on first run, after splash later). */
class StartupPremiumFragment :
    BasePremiumFragment<FragmentStartupPremiumBinding>(FragmentStartupPremiumBinding::inflate) {

    override val loadingView: View get() = binding.pbLoading
    override val errorView: View get() = binding.errorInclude.root
    override val retryView: View get() = binding.errorInclude.btnRetry
    override val buttonTitleView: TextView get() = binding.mtvButtonTitle
    override val trialTextView: TextView get() = binding.mtvTrialText
    override val fixedButtonTitleRes: Int = R.string.continue_text

    override fun contentViews(): List<View> =
        listOf(binding.scrollView, binding.btnPurchase, binding.mtvAutoRenew)


    override fun onViewCreated() {
        binding.root.applySystemBarsPadding()
        selectedPlan = InAppPlanType.MONTHLY
        setupClicks()
        loadProducts()
        binding.btnPurchase.startSmoothShakeLoop(viewLifecycleOwner.lifecycle)
        SPLASH_PREMIUM_SCREEN.postFirebaseEvent()
    }

    override fun bindProducts() {
        val vm = diComponent.subscriptionViewModel
        val monthly = vm.getProduct(PRODUCT_PREMIUM_MONTHLY)
        binding.mtvPrice.text = monthly?.price.orEmpty()
    }

    private fun setupClicks() {
        binding.btnBack.setOnRapidClickSafeListener { closePremium() }
        goBackPressed { closePremium() }
        binding.mtvAutoRenew.setOnRapidClickSafeListener { activity.privacyPolicy() }
        binding.priceContainer.setOnClickListener { purchaseNow() }
        binding.btnPurchase.setOnClickListener { purchaseNow() }
    }

    private fun closePremium() {
        (activity as? StartupActivity)?.moveActivity() ?: restartMain()
    }
}
