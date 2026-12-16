package com.uthmani.quran.holyquran.presentation.extras.premium

import android.view.View
import android.widget.TextView
import android.graphics.Color
import com.uthmani.quran.holyquran.R
import com.uthmani.quran.holyquran.billing.enums.InAppPlanType
import com.uthmani.quran.holyquran.billing.ids.SubscriptionIDs.PRODUCT_LIFETIME
import com.uthmani.quran.holyquran.billing.ids.SubscriptionIDs.PRODUCT_PREMIUM_MONTHLY
import com.uthmani.quran.holyquran.billing.ids.SubscriptionIDs.PRODUCT_PREMIUM_WEEKLY
import com.uthmani.quran.holyquran.billing.ids.SubscriptionIDs.PRODUCT_PREMIUM_YEARLY
import com.uthmani.quran.holyquran.common.firebase.EventsProvider.PREMIUM_INSIDE_SCREEN
import com.uthmani.quran.holyquran.common.firebase.FirebaseUtils.postFirebaseEvent
import com.uthmani.quran.holyquran.databinding.FragmentPremiumBinding
import com.uthmani.quran.holyquran.utils.listeners.RapidSafeListener.setOnRapidClickSafeListener
import com.uthmani.quran.holyquran.utils.extentions.applyStatusBarPadding
import com.uthmani.quran.holyquran.utils.extentions.popFrom
import com.uthmani.quran.holyquran.utils.utilities.privacyPolicy
import com.uthmani.quran.holyquran.utils.extentions.startSmoothShakeLoop

/** In-app premium screen (opened from Home and Settings): weekly / monthly / yearly plans plus a one-time lifetime purchase. */
class PremiumFragment : BasePremiumFragment<FragmentPremiumBinding>(FragmentPremiumBinding::inflate) {

    override val loadingView: View get() = binding.pbLoading
    override val errorView: View get() = binding.errorInclude.root
    override val retryView: View get() = binding.errorInclude.btnRetry
    override val buttonTitleView: TextView get() = binding.mtvButtonTitle
    override val trialTextView: TextView get() = binding.mtvTrialText
    override val fixedButtonTitleRes: Int = R.string.continue_text

    override fun contentViews(): List<View> = listOf(binding.scrollView)


    override fun onViewCreated() {
        // Main screens draw under the status bar; the premium screen pads its own top.
        binding.root.applyStatusBarPadding()
        selectedPlan = restoredPlan ?: InAppPlanType.YEARLY
        updateSelectionUI()
        setupClicks()
        loadProducts()
        binding.btnPurchase.startSmoothShakeLoop(viewLifecycleOwner.lifecycle)
        PREMIUM_INSIDE_SCREEN.postFirebaseEvent()
    }

    override fun bindProducts() {
        val vm = diComponent.subscriptionViewModel
        val weekly = vm.getProduct(PRODUCT_PREMIUM_WEEKLY)
        val monthly = vm.getProduct(PRODUCT_PREMIUM_MONTHLY)
        val yearly = vm.getProduct(PRODUCT_PREMIUM_YEARLY)

        binding.mtvPriceWeekly.text = weekly?.price.orEmpty()
        binding.mtvPriceMonthly.text = monthly?.price.orEmpty()
        binding.mtvPriceYearly.text = yearly?.price.orEmpty()

        // Lifetime is a one-time product; hide its row if Play didn't return it.
        val lifetime = vm.getProduct(PRODUCT_LIFETIME)
        binding.mtvPriceLifetime.text = lifetime?.price.orEmpty()
        val lifetimeVisibility = if (lifetime != null) View.VISIBLE else View.GONE
        binding.btnLifetime.visibility = lifetimeVisibility
        binding.mtvOfferLifetime.visibility = lifetimeVisibility
        if (lifetime == null && selectedPlan == InAppPlanType.LIFETIME) {
            selectedPlan = InAppPlanType.YEARLY
            updateSelectionUI()
        }
    }

    private fun setupClicks() {
        binding.btnBack.setOnRapidClickSafeListener { popFrom(R.id.premiumFragment) }
        binding.mtvAutoRenew.setOnRapidClickSafeListener { activity.privacyPolicy() }

        binding.btnWeekly.setOnClickListener { selectPlan(InAppPlanType.WEEKLY) }
        binding.btnMonthly.setOnClickListener { selectPlan(InAppPlanType.MONTHLY) }
        binding.btnYearly.setOnClickListener { selectPlan(InAppPlanType.YEARLY) }
        binding.btnLifetime.setOnClickListener { selectPlan(InAppPlanType.LIFETIME) }
        binding.btnPurchase.setOnClickListener { purchaseNow() }
    }

    private fun selectPlan(plan: InAppPlanType) {
        selectedPlan = plan
        updateSelectionUI()
        updatePurchaseButtonText()
        purchaseNow()
    }

    private fun updateSelectionUI() {
        val selectedColor = PLAN_SELECTED_COLOR
        val unselectedColor = Color.WHITE

        val rows = mapOf(
            InAppPlanType.WEEKLY to Triple(binding.btnWeekly, binding.mtvTitleWeekly, binding.mtvPriceWeekly),
            InAppPlanType.MONTHLY to Triple(binding.btnMonthly, binding.mtvTitleMonthly, binding.mtvPriceMonthly),
            InAppPlanType.YEARLY to Triple(binding.btnYearly, binding.mtvTitleYearly, binding.mtvPriceYearly),
            InAppPlanType.LIFETIME to Triple(binding.btnLifetime, binding.mtvTitleLifetime, binding.mtvPriceLifetime)
        )
        rows.forEach { (plan, views) ->
            val isSelected = plan == selectedPlan
            views.first.setBackgroundResource(
                if (isSelected) R.drawable.bg_premium_plan_selected else R.drawable.bg_premium_plan_unselected
            )
            val color = if (isSelected) selectedColor else unselectedColor
            views.second.setTextColor(color)
            views.third.setTextColor(color)
        }
    }

    companion object {
        private val PLAN_SELECTED_COLOR = Color.parseColor("#E3C377")
    }
}
