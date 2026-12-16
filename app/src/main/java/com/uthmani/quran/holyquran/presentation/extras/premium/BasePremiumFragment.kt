package com.uthmani.quran.holyquran.presentation.extras.premium

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.TextView
import androidx.lifecycle.lifecycleScope
import androidx.viewbinding.ViewBinding
import com.orbitalsonic.sonicinapp.presentation.interfaces.BillingPurchaseListener
import com.uthmani.quran.holyquran.R
import com.uthmani.quran.holyquran.billing.BillingHelper
import com.uthmani.quran.holyquran.billing.enums.InAppPlanType
import com.uthmani.quran.holyquran.billing.enums.OperationStatus
import com.uthmani.quran.holyquran.billing.ids.SubscriptionIDs.PRODUCT_LIFETIME
import com.uthmani.quran.holyquran.billing.ids.SubscriptionIDs.PRODUCT_PREMIUM_MONTHLY
import com.uthmani.quran.holyquran.billing.ids.SubscriptionIDs.PRODUCT_PREMIUM_WEEKLY
import com.uthmani.quran.holyquran.billing.ids.SubscriptionIDs.PRODUCT_PREMIUM_YEARLY
import com.uthmani.quran.holyquran.billing.ids.SubscriptionIDs.PLAN_PREMIUM_MONTHLY
import com.uthmani.quran.holyquran.billing.ids.SubscriptionIDs.PLAN_PREMIUM_WEEKLY
import com.uthmani.quran.holyquran.billing.ids.SubscriptionIDs.PLAN_PREMIUM_YEARLY
import com.uthmani.quran.holyquran.common.fcm.SonicFcmManager
import com.uthmani.quran.holyquran.managers.koin.DiComponent
import com.uthmani.quran.holyquran.utils.utilities.openSubscriptions
import com.uthmani.quran.holyquran.utils.extentions.showToast
import com.uthmani.quran.holyquran.presentation.MainActivity
import com.uthmani.quran.holyquran.presentation.base.fragments.BaseFragment
import kotlinx.coroutines.launch

/**
 * Shared premium logic for the startup premium and the in-app premium screens:
 * loading products, purchase / upgrade / manage, and the purchase button text.
 */
abstract class BasePremiumFragment<T : ViewBinding>(
    bindingFactory: (LayoutInflater) -> T
) : BaseFragment<T>(bindingFactory) {

    protected val diComponent by lazy { DiComponent() }

    protected var selectedPlan = InAppPlanType.MONTHLY

    /** Plan restored after rotation / recreation, null on first open. */
    protected var restoredPlan: InAppPlanType? = null
        private set

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        restoredPlan = savedInstanceState?.getString(KEY_SELECTED_PLAN)
            ?.let { runCatching { InAppPlanType.valueOf(it) }.getOrNull() }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(KEY_SELECTED_PLAN, selectedPlan.name)
    }

    protected abstract val loadingView: View
    protected abstract val errorView: View
    protected abstract val retryView: View
    protected abstract val buttonTitleView: TextView
    protected abstract val trialTextView: TextView

    /** Views shown once products are loaded. */
    protected abstract fun contentViews(): List<View>

    /** Fill prices / offers from the cached products. */
    protected abstract fun bindProducts()

    protected fun loadProducts() {
        retryView.setOnClickListener { loadProducts() }
        if (diComponent.subscriptionViewModel.isEmpty()) {
            showState(isLoading = true)
            BillingHelper.connectAndFetch(diComponent) { success ->
                if (!isAdded || view == null) return@connectAndFetch
                if (success) onProductsReady() else showState(isLoading = false, isError = true)
            }
        } else {
            onProductsReady()
        }
    }

    private fun onProductsReady() {
        try {
            bindProducts()
            updatePurchaseButtonText()
            showState(isLoading = false)
        } catch (e: Exception) {
            Log.e(TAG, "bindProducts error", e)
            showState(isLoading = false, isError = true)
        }
    }

    private fun showState(isLoading: Boolean, isError: Boolean = false) {
        loadingView.visibility = if (isLoading) View.VISIBLE else View.GONE
        errorView.visibility = if (isError) View.VISIBLE else View.GONE
        val contentVisibility = if (!isLoading && !isError) View.VISIBLE else View.GONE
        contentViews().forEach { it.visibility = contentVisibility }
    }

    protected fun productIdOf(plan: InAppPlanType): String = when (plan) {
        InAppPlanType.WEEKLY -> PRODUCT_PREMIUM_WEEKLY
        InAppPlanType.MONTHLY -> PRODUCT_PREMIUM_MONTHLY
        InAppPlanType.YEARLY -> PRODUCT_PREMIUM_YEARLY
        InAppPlanType.LIFETIME -> PRODUCT_LIFETIME
    }

    private fun planIdOf(plan: InAppPlanType): String = when (plan) {
        InAppPlanType.WEEKLY -> PLAN_PREMIUM_WEEKLY
        InAppPlanType.MONTHLY -> PLAN_PREMIUM_MONTHLY
        InAppPlanType.YEARLY -> PLAN_PREMIUM_YEARLY
        InAppPlanType.LIFETIME -> ""
    }

    private fun periodTextOf(plan: InAppPlanType): String = when (plan) {
        InAppPlanType.WEEKLY -> getString(R.string.week)
        InAppPlanType.MONTHLY -> getString(R.string.month)
        InAppPlanType.YEARLY -> getString(R.string.year)
        InAppPlanType.LIFETIME -> getString(R.string.lifetime)
    }

    // --------------------------------------------------------------------
    // Purchase
    // --------------------------------------------------------------------

    protected fun purchaseNow() {
        val productId = productIdOf(selectedPlan)
        val prefs = diComponent.sharedPrefManager
        if (prefs.isLifetimePurchased) {
            // Lifetime owners already have everything; nothing to buy or manage.
            activity.showToast(getString(R.string.you_have_lifetime_access))
            return
        }
        if (selectedPlan == InAppPlanType.LIFETIME) {
            makeLifetimePurchase()
            return
        }
        when (prefs.getAppOperationStatus(productId)) {
            OperationStatus.ENROLL -> makePurchase(productId)
            OperationStatus.UPGRADE -> makeUpgrade(productId)
            OperationStatus.MANAGE -> activity.openSubscriptions()
        }
    }

    private fun makePurchase(productId: String) {
        val activity = activity ?: return
        diComponent.billingManager.purchaseSubs(
            activity,
            productId,
            planIdOf(selectedPlan),
            purchaseListener(productId)
        )
    }

    /** One-time (non-consumable) purchase, same flow as the Naat Ringtone app. */
    private fun makeLifetimePurchase() {
        val activity = activity ?: return
        diComponent.billingManager.purchaseInApp(
            activity,
            PRODUCT_LIFETIME,
            object : BillingPurchaseListener {
                override fun onPurchaseResult(message: String) {
                    activity.runOnUiThread { onLifetimePurchased() }
                }

                override fun onError(message: String) {
                    Log.e(TAG, message)
                }
            }
        )
    }

    private fun onLifetimePurchased() {
        diComponent.sharedPrefManager.isLifetimePurchased = true
        diComponent.sharedPrefManager.isAppPurchased = true
        activity?.lifecycleScope?.launch { SonicFcmManager.updatePremium() }
        if (!isAdded) return
        activity.showToast(getString(R.string.thanks_for_purchase))
        restartMain()
    }

    private fun makeUpgrade(productId: String) {
        val activity = activity ?: return
        diComponent.billingManager.updateSubs(
            activity,
            oldProductId = diComponent.sharedPrefManager.appSubsPurchasedProductID,
            productId = productId,
            planId = planIdOf(selectedPlan),
            purchaseListener(productId)
        )
    }

    private fun purchaseListener(productId: String) = object : BillingPurchaseListener {
        override fun onPurchaseResult(message: String) {
            activity?.runOnUiThread { onPurchased(productId) }
        }

        override fun onError(message: String) {
            Log.e(TAG, message)
        }
    }

    private fun onPurchased(productId: String) {
        diComponent.sharedPrefManager.isAppPurchased = true
        diComponent.sharedPrefManager.appSubsPurchasedProductID = productId
        activity?.lifecycleScope?.launch { SonicFcmManager.updatePremium() }
        if (!isAdded) return
        activity.showToast(getString(R.string.thanks_for_subscription))
        restartMain()
    }

    /** Opens a fresh MainActivity so every screen drops its ads. */
    protected fun restartMain() {
        activity?.apply {
            startActivity(
                Intent(this, MainActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            )
            finish()
        }
    }

    // --------------------------------------------------------------------
    // Button text
    // --------------------------------------------------------------------

    /** When set, the purchase button always shows this title instead of the plan-based one. */
    protected open val fixedButtonTitleRes: Int? = null

    protected fun updatePurchaseButtonText() {
        applyPurchaseTexts()
        fixedButtonTitleRes?.let { buttonTitleView.setText(it) }
    }

    @SuppressLint("SetTextI18n")
    private fun applyPurchaseTexts() {
        val productId = productIdOf(selectedPlan)
        val product = diComponent.subscriptionViewModel.getProduct(productId)
        val trialDays = product?.trialDays ?: 0

        if (diComponent.sharedPrefManager.isLifetimePurchased) {
            buttonTitleView.text = getString(R.string.lifetime)
            trialTextView.text = getString(R.string.you_have_lifetime_access)
            return
        }
        if (selectedPlan == InAppPlanType.LIFETIME) {
            buttonTitleView.text = getString(R.string.get_premium)
            trialTextView.text = getString(R.string.pay_once_own_forever)
            return
        }

        when (diComponent.sharedPrefManager.getAppOperationStatus(productId)) {
            OperationStatus.ENROLL -> {
                if (trialDays > 0) {
                    buttonTitleView.text = getString(R.string.start_free_trial)
                    trialTextView.text =
                        "$trialDays ${getString(R.string.days_free_trial_then)} ${product?.price.orEmpty()}/${periodTextOf(selectedPlan)}"
                } else {
                    buttonTitleView.text = getString(R.string.get_premium)
                    trialTextView.text = getString(R.string.unlock_all_premium_features)
                }
            }

            OperationStatus.UPGRADE -> {
                buttonTitleView.text = getString(R.string.upgrade)
                trialTextView.text = getString(R.string.get_more_premium_benefits)
            }

            OperationStatus.MANAGE -> {
                buttonTitleView.text = getString(R.string.manage_subscription)
                trialTextView.text = getString(R.string.view_subscription)
            }
        }
    }

    companion object {
        private const val TAG = "BillingTAG"
        private const val KEY_SELECTED_PLAN = "selected_plan"
    }
}
