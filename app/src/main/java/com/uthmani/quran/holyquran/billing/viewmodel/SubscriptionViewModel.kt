package com.uthmani.quran.holyquran.billing.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.uthmani.quran.holyquran.billing.model.AppPremiumProductDetail
import com.orbitalsonic.sonicinapp.data.entities.product.ProductDetail
import com.orbitalsonic.sonicinapp.data.entities.product.RecurringMode

class SubscriptionViewModel : ViewModel() {

    private val _productDetails =
        MutableLiveData<Map<String, AppPremiumProductDetail>>()

    val productDetails: LiveData<Map<String, AppPremiumProductDetail>>
        get() = _productDetails

    fun setProducts(pdList: List<ProductDetail>) {
        val map = mutableMapOf<String, AppPremiumProductDetail>()

        pdList.forEach { productDetail ->
            //Log.i("BillingManagerTag", "productDetail: $productDetail")
            if (productDetail.pricingDetails.isEmpty()) return@forEach

            var freeTrialDays = 0
            var originalPrice = ""
            var priceMicros = 0L
            var currencyCode = ""

            productDetail.pricingDetails.forEach { pricingPhase ->
                if (pricingPhase.recurringMode == RecurringMode.FREE) {
                    freeTrialDays = pricingPhase.freeTrialPeriod
                } else if (pricingPhase.recurringMode == RecurringMode.ORIGINAL) {
                    originalPrice = pricingPhase.price
                    priceMicros = pricingPhase.priceAmountMicros
                    currencyCode = pricingPhase.currencyCode
                }
            }

            //Log.d("BillingManagerTag", "${productDetail.productId}: $freeTrialDays")

            /* map[productDetail.productId] =
                 AppPremiumProductDetail(
                     productId = productDetail.productId,
                     planId = productDetail.planId,
                     price = originalPrice,
                     priceMicros = priceMicros,
                     currencyCode = currencyCode,
                     trialDays = freeTrialDays
                 )*/

            val existing = map[productDetail.productId]
            map[productDetail.productId] =
                AppPremiumProductDetail(
                    productId = productDetail.productId,
                    planId = productDetail.planId.ifEmpty { existing?.planId.orEmpty() },
                    price = originalPrice.ifEmpty { existing?.price.orEmpty() },
                    priceMicros = if (priceMicros != 0L) priceMicros else existing?.priceMicros
                        ?: 0L,
                    currencyCode = currencyCode.ifEmpty { existing?.currencyCode.orEmpty() },
                    trialDays = if (freeTrialDays != 0) freeTrialDays else existing?.trialDays ?: 0
                )
        }

        _productDetails.value = map
    }

    fun getProduct(productId: String): AppPremiumProductDetail? {
        return _productDetails.value?.get(productId)
    }

    fun isEmpty(): Boolean = _productDetails.value.isNullOrEmpty()

}