package com.uthmani.quran.holyquran.ads.consent.utils

import android.content.Context
import android.telephony.TelephonyManager
import android.util.Log

/**
 * Decides on the device whether the UMP consent form can be needed, so the
 * consent SDK (≈3 s) is only started for users in regulated regions.
 *
 * Country is read from the SIM, then the mobile network, then the device locale.
 * If no country can be found, consent is treated as required (safe default).
 */
object ConsentCountries {

    /** ISO 3166-1 alpha-2 codes (lowercase) where Google asks for consent: EEA + UK + Switzerland. */
    private val consentRequiredCountries = setOf(
        // European Union
        "at", // Austria
        "be", // Belgium
        "bg", // Bulgaria
        "hr", // Croatia
        "cy", // Cyprus
        "cz", // Czech Republic
        "dk", // Denmark
        "ee", // Estonia
        "fi", // Finland
        "fr", // France
        "de", // Germany
        "gr", // Greece
        "hu", // Hungary
        "ie", // Ireland
        "it", // Italy
        "lv", // Latvia
        "lt", // Lithuania
        "lu", // Luxembourg
        "mt", // Malta
        "nl", // Netherlands
        "pl", // Poland
        "pt", // Portugal
        "ro", // Romania
        "sk", // Slovakia
        "si", // Slovenia
        "es", // Spain
        "se", // Sweden
        // Rest of the EEA
        "is", // Iceland
        "li", // Liechtenstein
        "no", // Norway
        // Others
        "gb", // United Kingdom
        "ch", // Switzerland
    )

    fun isConsentRequired(context: Context): Boolean {
        val country = countryIso(context)
        val required = country == null || country in consentRequiredCountries
        Log.d("ConsentFormTAG", "Country: ${country ?: "unknown"}, consent required: $required")
        return required
    }

    private fun countryIso(context: Context): String? {
        val telephonyManager =
            context.getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager
        return listOfNotNull(
            telephonyManager?.simCountryIso,
            telephonyManager?.networkCountryIso,
            context.resources.configuration.locales[0]?.country,
        ).map { it.trim().lowercase() }.firstOrNull { it.length == 2 }
    }
}
