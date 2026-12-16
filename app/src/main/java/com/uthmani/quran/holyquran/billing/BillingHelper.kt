package com.uthmani.quran.holyquran.billing

import android.os.Handler
import android.os.Looper
import android.util.Log
import com.orbitalsonic.sonicinapp.data.entities.product.ProductDetail
import com.orbitalsonic.sonicinapp.data.entities.purchase.PurchaseDetail
import com.orbitalsonic.sonicinapp.presentation.enums.ProductType
import com.orbitalsonic.sonicinapp.presentation.interfaces.BillingConnectionListener
import com.orbitalsonic.sonicinapp.presentation.interfaces.BillingProductDetailsListener
import com.orbitalsonic.sonicinapp.presentation.interfaces.BillingPurchaseHistoryListener
import com.uthmani.quran.holyquran.billing.ids.SubscriptionIDs.PRODUCT_LIFETIME
import com.uthmani.quran.holyquran.billing.ids.SubscriptionIDs.inAppProductIdList
import com.uthmani.quran.holyquran.billing.ids.SubscriptionIDs.subsProductIdList
import com.uthmani.quran.holyquran.managers.koin.DiComponent

/**
 * Shared billing flow used by the startup activity and both premium screens:
 * connect -> restore purchase state -> cache product details.
 */
object BillingHelper {

    private const val TAG = "BillingTAG"
    private val mainHandler = Handler(Looper.getMainLooper())

    /**
     * @param onProducts called on the main thread with true once products are cached,
     * or false when the connection / product query failed.
     */
    fun connectAndFetch(diComponent: DiComponent, onProducts: ((Boolean) -> Unit)? = null) {
        diComponent.billingManager
            .setSubscriptions(subsProductIdList)
            .setConsumables(emptyList())
            .setNonConsumables(inAppProductIdList)
            .setListener(object : BillingConnectionListener {
                override fun onBillingClientConnected(isSuccess: Boolean, message: String) {
                    Log.d(TAG, "Connected: $isSuccess - $message")
                    mainHandler.post {
                        if (isSuccess) fetchData(diComponent, onProducts)
                        else onProducts?.invoke(false)
                    }
                }
            })
            .startConnection()
    }

    private fun fetchData(diComponent: DiComponent, onProducts: ((Boolean) -> Unit)?) {
        // Restore purchase state
        diComponent.billingManager.fetchPurchaseHistory(object : BillingPurchaseHistoryListener {
            override fun onSuccess(purchaseDetails: List<PurchaseDetail>) {
                val prefs = diComponent.sharedPrefManager
                var purchasedId = ""
                var lifetime = false
                purchaseDetails.forEach { purchase ->
                    when (purchase.productType) {
                        ProductType.subs -> if (purchase.productId in subsProductIdList) {
                            purchasedId = purchase.productId
                        }

                        ProductType.inapp -> if (purchase.productId == PRODUCT_LIFETIME) {
                            lifetime = true
                        }
                    }
                }
                prefs.isLifetimePurchased = lifetime
                prefs.isAppPurchased = lifetime || purchasedId.isNotEmpty()
                prefs.appSubsPurchasedProductID = purchasedId
                Log.d(TAG, "Purchased=${prefs.isAppPurchased}, Lifetime=$lifetime, Product=$purchasedId")
            }

            override fun onError(message: String) {
                Log.e(TAG, message)
            }
        })

        // Cache product details
        diComponent.billingManager.fetchProductDetails(object : BillingProductDetailsListener {
            override fun onSuccess(productDetails: List<ProductDetail>) {
                mainHandler.post {
                    diComponent.subscriptionViewModel.setProducts(productDetails)
                    onProducts?.invoke(diComponent.subscriptionViewModel.isEmpty().not())
                }
            }

            override fun onError(message: String) {
                Log.e(TAG, message)
                mainHandler.post { onProducts?.invoke(false) }
            }
        })
    }
}
