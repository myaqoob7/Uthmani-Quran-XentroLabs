package com.uthmani.quran.holyquran.ads.utils.models.response

import com.google.gson.annotations.SerializedName
import androidx.annotation.Keep

/**
 * Data class representing premium feature states in the app.
 */
@Keep
data class Premium(
    /**
     * Indicates if the user is shown the premium option for the first time.
     * 0 = off, 1 = on
     */
    @SerializedName("firstTimePremium") val firstTimePremium: Int,

    /**
     * Indicates the second time premium prompt.
     * 0 = off, 1 = on, 2 = on with counter enabled — tracks how many times shown within 24 hours
     */
    @SerializedName("secondTimePremium") var secondTimePremium: Int,

    /**
     * Counter for how many times the second time premium prompt has been shown.
     */
    @SerializedName("premiumCounter") var premiumCounter: Int,

)
