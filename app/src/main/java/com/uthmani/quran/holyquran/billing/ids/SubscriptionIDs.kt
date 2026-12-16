package com.uthmani.quran.holyquran.billing.ids

object SubscriptionIDs {

    /**
     * Product & Plan id for app premium member
     */
    const val PRODUCT_PREMIUM_WEEKLY = "product_premium_weekly"
    const val PLAN_PREMIUM_WEEKLY = "plan-premium-weekly"

    const val PRODUCT_PREMIUM_MONTHLY = "product_premium_monthly"
    const val PLAN_PREMIUM_MONTHLY = "plan-premium-monthly"

    const val PRODUCT_PREMIUM_YEARLY = "product_premium_yearly"
    const val PLAN_PREMIUM_YEARLY = "plan-premium-yearly"

    /**
     * One-time (non-consumable) product for lifetime premium
     */
    const val PRODUCT_LIFETIME = "product_lifetime"

    /**
     * lists of product ids
     */
    val subsProductIdList = listOf(
        PRODUCT_PREMIUM_WEEKLY,
        PRODUCT_PREMIUM_MONTHLY,
        PRODUCT_PREMIUM_YEARLY
    )

    val inAppProductIdList = listOf(
        PRODUCT_LIFETIME
    )
}
