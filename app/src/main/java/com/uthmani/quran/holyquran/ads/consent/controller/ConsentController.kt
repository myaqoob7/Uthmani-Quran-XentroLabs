package com.uthmani.quran.holyquran.ads.consent.controller


import android.app.Activity
import android.util.Log
import com.google.android.ump.ConsentDebugSettings
import com.google.android.ump.ConsentForm
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentInformation.ConsentStatus
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import com.uthmani.quran.holyquran.BuildConfig
import com.uthmani.quran.holyquran.ads.consent.callbacks.ConsentCallback


class ConsentController(private val activity: Activity) {

    private var consentInformation: ConsentInformation? = null
    private var consentCallback: ConsentCallback? = null

    val canRequestAds: Boolean get() = consentInformation?.canRequestAds() ?: false

    fun initConsent(@Debug("Device Id is only use for DEBUG") deviceId: String, callback: ConsentCallback?) {
        this.consentCallback = callback

        val isDebug = BuildConfig.DEBUG

        val debugSettings = ConsentDebugSettings.Builder(activity)
            .setDebugGeography(ConsentDebugSettings.DebugGeography.DEBUG_GEOGRAPHY_EEA)
            .addTestDeviceHashedId(deviceId)
            .build()

        val params = if (isDebug) {
            Log.d("ConsentFormTAG", "Debug parameters setConsentDebugSettings")
            ConsentRequestParameters.Builder().setConsentDebugSettings(debugSettings).build()
        } else {
            Log.d("ConsentFormTAG", "Release parameters setTagForUnderAgeOfConsent")
            ConsentRequestParameters.Builder().setTagForUnderAgeOfConsent(false).build()
        }

        consentInformation = UserMessagingPlatform.getConsentInformation(activity).also {
            if (isDebug) {
                Log.d("ConsentFormTAG", "Consent Form reset() in Debug")
                it.reset()
            } else {
                Log.d("ConsentFormTAG", "All is OK not Reset in release")
            }

            Log.d("ConsentFormTAG", "Consent ready for initialization")
            it.requestConsentInfoUpdate(activity, params, {
                Log.d("ConsentFormTAG", "Consent successfully initialized")
                Log.d("ConsentFormTAG", "is Consent Form Available: ${it.isConsentFormAvailable}")
                if (it.isConsentFormAvailable) {
                    when (consentInformation?.consentStatus) {
                        ConsentStatus.REQUIRED -> {
                            Log.d("ConsentFormTAG", "consentStatus: REQUIRED")
                            loadConsentForm()
                        }

                        ConsentStatus.NOT_REQUIRED -> {
                            consentCallback?.onAdsLoad(canRequestAds)
                            Log.d("ConsentFormTAG", "consentStatus: NOT_REQUIRED")
                        }

                        ConsentStatus.OBTAINED -> {
                            consentCallback?.onAdsLoad(canRequestAds)
                            Log.d("ConsentFormTAG", "consentStatus: OBTAINED")
                        }

                        ConsentStatus.UNKNOWN -> {
                            consentCallback?.onAdsLoad(canRequestAds)
                            Log.d("ConsentFormTAG", "consentStatus: UNKNOWN")
                        }

                        else -> {
                            Log.d("ConsentFormTAG", "consentInformation is null")
                        }
                    }
                    when (consentInformation?.privacyOptionsRequirementStatus) {
                        ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED -> {
                            consentCallback?.onPolicyStatus(true)
                            Log.d("ConsentFormTAG", "privacyOptionsRequirementStatus: REQUIRED")
                        }

                        ConsentInformation.PrivacyOptionsRequirementStatus.NOT_REQUIRED -> {
                            consentCallback?.onPolicyStatus(false)
                            Log.d("ConsentFormTAG", "privacyOptionsRequirementStatus: NOT_REQUIRED")
                        }

                        ConsentInformation.PrivacyOptionsRequirementStatus.UNKNOWN -> {
                            consentCallback?.onPolicyStatus(false)
                            Log.d("ConsentFormTAG", "privacyOptionsRequirementStatus: UNKNOWN")
                        }

                        else -> {
                            consentCallback?.onPolicyStatus(false)
                            Log.d("ConsentFormTAG", "consentInformation is null")
                        }
                    }

                } else {
                    consentCallback?.onAdsLoad(canRequestAds)
                }
            }, { error ->
                consentCallback?.onAdsLoad(canRequestAds)
                Log.e("ConsentFormTAG", "initializationError: ${error.message}")
            })
        }
    }

    private fun loadConsentForm() {
        UserMessagingPlatform.loadConsentForm(activity, { consentForm ->
            Log.d("ConsentFormTAG", "Consent Form Load Successfully")
            showConsentForm(consentForm)
        }) { formError ->
            consentCallback?.onAdsLoad(canRequestAds)
            Log.e("ConsentFormTAG", "Consent Form Load to Fail: ${formError.message}")
        }
    }

    private fun showConsentForm(consentForm: ConsentForm) {
        consentCallback?.onConsentFormShow()
        Log.i("ConsentFormTAG", "consent form show")
        consentForm.show(activity) { formError ->
            consentCallback?.onConsentFormDismissed()
            consentCallback?.onAdsLoad(canRequestAds)
            Log.i("ConsentFormTAG", "consent Form Dismissed")
            formError?.let {
                Log.e("ConsentFormTAG", "Consent Form Show to fail: ${it.message}")
            } ?: run {
                checkConsentAndPrivacyStatus()
            }
        }
    }

    private fun checkConsentAndPrivacyStatus() {
        Log.d("ConsentFormTAG", "check Consent And Privacy Status After Form Dismissed")
        when (consentInformation?.consentStatus) {
            ConsentStatus.REQUIRED -> {
                Log.d("ConsentFormTAG", "consentStatus: REQUIRED")
            }

            ConsentStatus.NOT_REQUIRED -> {
                Log.d("ConsentFormTAG", "consentStatus: NOT_REQUIRED")
            }

            ConsentStatus.OBTAINED -> {
                Log.d("ConsentFormTAG", "consentStatus: OBTAINED")
            }

            ConsentStatus.UNKNOWN -> {
                Log.d("ConsentFormTAG", "consentStatus: UNKNOWN")
            }

            else -> {
                Log.d("ConsentFormTAG", "consentInformation is null")
            }
        }
        when (consentInformation?.privacyOptionsRequirementStatus) {
            ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED -> {
                Log.d("ConsentFormTAG", "privacyOptionsRequirementStatus: REQUIRED")
            }

            ConsentInformation.PrivacyOptionsRequirementStatus.NOT_REQUIRED -> {
                Log.d("ConsentFormTAG", "privacyOptionsRequirementStatus: NOT_REQUIRED")
            }

            ConsentInformation.PrivacyOptionsRequirementStatus.UNKNOWN -> {
                Log.d("ConsentFormTAG", "privacyOptionsRequirementStatus: UNKNOWN")
            }

            else -> {
                Log.d("ConsentFormTAG", "consentInformation is null")
            }
        }
    }

    annotation class Debug(val message: String = "For Debug Feature")
}