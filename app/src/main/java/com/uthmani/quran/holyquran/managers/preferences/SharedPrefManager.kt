package com.uthmani.quran.holyquran.managers.preferences

import android.content.SharedPreferences
import androidx.core.content.edit
import com.uthmani.quran.holyquran.billing.enums.OperationStatus
import com.uthmani.quran.holyquran.billing.ids.SubscriptionIDs
import java.util.Locale

private const val FIRST_TIME_ENTRANCE_KEY = "first_time_entrance"
private const val INAPP_PURCHASED_KEY = "inapp_purchased"
private const val INAPP_LIFETIME_PURCHASED_KEY = "inapp_lifetime_purchased"
private const val APP_PREMIUM_PRODUCT_PURCHASED_ID_KEY = "app_premium_product_purchased_id"
private const val APP_DARK_MODE_ENABLED = "app_dark_light_mode"

// Also read by LocaleHelper, keep the key in sync
const val APP_LANGUAGE_CODE_KEY = "app_language_code"
const val APP_PREFERENCES_NAME = "app_preferences"

class SharedPrefManager(private val sharedPreferences: SharedPreferences) {

    /**
     * 0 -> Dark
     * 1 -> Light
     * -1 -> System Default
     */
    var isAppDarkModeEnabled: Int
        get() = sharedPreferences.getInt(APP_DARK_MODE_ENABLED, -1)
        set(value) = sharedPreferences.edit { putInt(APP_DARK_MODE_ENABLED, value) }

    /**
     *   For Splash
     * */
    var isFirstTimeEnter: Boolean
        get() = sharedPreferences.getBoolean(FIRST_TIME_ENTRANCE_KEY, true)
        set(value) = sharedPreferences.edit { putBoolean(FIRST_TIME_ENTRANCE_KEY, value) }

    var appLanguageCode: String
        get() = sharedPreferences.getString(APP_LANGUAGE_CODE_KEY, Locale.getDefault().language)
            ?: Locale.getDefault().language
        set(value) = sharedPreferences.edit { putString(APP_LANGUAGE_CODE_KEY, value) }

    /**
     *   In-App purchase: true while the user has an active premium subscription
     *   or the lifetime product (hides all ads)
     * */
    var isAppPurchased: Boolean
        get() = sharedPreferences.getBoolean(INAPP_PURCHASED_KEY, false)
        set(value) = sharedPreferences.edit { putBoolean(INAPP_PURCHASED_KEY, value) }

    /**
     * Product ID of the currently purchased subscription
     */
    var appSubsPurchasedProductID: String
        get() = sharedPreferences.getString(APP_PREMIUM_PRODUCT_PURCHASED_ID_KEY, "") ?: ""
        set(value) = sharedPreferences.edit { putString(APP_PREMIUM_PRODUCT_PURCHASED_ID_KEY, value) }

    /**
     * True when the one-time lifetime product is owned
     */
    var isLifetimePurchased: Boolean
        get() = sharedPreferences.getBoolean(INAPP_LIFETIME_PURCHASED_KEY, false)
        set(value) = sharedPreferences.edit { putBoolean(INAPP_LIFETIME_PURCHASED_KEY, value) }

    /**
     *  - MANAGE  -> already owns this product (subscription or lifetime)
     *  - UPGRADE -> subscribed but with a different subscription product
     *  - ENROLL  -> not purchased yet
     */
    fun getAppOperationStatus(productId: String): OperationStatus {
        if (productId.isEmpty()) return OperationStatus.ENROLL
        if (productId == SubscriptionIDs.PRODUCT_LIFETIME) {
            return if (isLifetimePurchased) OperationStatus.MANAGE else OperationStatus.ENROLL
        }
        val subscribedId = appSubsPurchasedProductID
        return when {
            subscribedId.isEmpty() -> OperationStatus.ENROLL
            subscribedId == productId -> OperationStatus.MANAGE
            else -> OperationStatus.UPGRADE
        }
    }

}
