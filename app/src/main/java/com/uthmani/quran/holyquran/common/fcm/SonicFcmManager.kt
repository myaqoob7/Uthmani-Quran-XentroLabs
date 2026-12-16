package com.uthmani.quran.holyquran.common.fcm

import android.content.Context
import com.google.firebase.messaging.FirebaseMessaging
import com.uthmani.quran.holyquran.common.fcm.sealed.TokenType
import com.uthmani.quran.holyquran.common.fcm.topic.FcmTopics
import com.uthmani.quran.holyquran.managers.koin.DiComponent

object SonicFcmManager {

    suspend fun setupFcm(context: Context) {
        ensureReengagementDate(context)

        messaging().apply {
            subscribeToTopic(FcmTopics.getTopic(TokenType.AllUsers))
            subscribeToTopic(FcmTopics.getTopic(TokenType.Language(languageCode())))
            subscribeToTopic(FcmTopics.getTopic(TokenType.Country(context)))

            if (isPremium()) {
                subscribeToTopic(FcmTopics.getTopic(TokenType.PremiumUsers))
                unsubscribeFromTopic(FcmTopics.getTopic(TokenType.NonPremiumUsers))
            } else {
                subscribeToTopic(FcmTopics.getTopic(TokenType.NonPremiumUsers))
                unsubscribeFromTopic(FcmTopics.getTopic(TokenType.PremiumUsers))
            }
        }
    }

    suspend fun updateLanguage(old: String, new: String) {
        messaging().apply {
            subscribeToTopic(FcmTopics.getTopic(TokenType.Language(new)))
            unsubscribeFromTopic(FcmTopics.getTopic(TokenType.Language(old)))
        }
    }

    suspend fun updatePremium() {
        messaging().apply {
            if (isPremium()) {
                subscribeToTopic(FcmTopics.getTopic(TokenType.PremiumUsers))
                unsubscribeFromTopic(FcmTopics.getTopic(TokenType.NonPremiumUsers))
            } else {
                subscribeToTopic(FcmTopics.getTopic(TokenType.NonPremiumUsers))
                unsubscribeFromTopic(FcmTopics.getTopic(TokenType.PremiumUsers))
            }
        }
    }

    private fun messaging(): FirebaseMessaging = FirebaseMessaging.getInstance()

    private fun languageCode(): String {
        return DiComponent().sharedPrefManager.appLanguageCode
    }

    private fun isPremium(): Boolean = DiComponent().sharedPrefManager.isAppPurchased

    private fun ensureReengagementDate(context: Context) {
        val prefs = context.getSharedPreferences("app_preferences", Context.MODE_PRIVATE)
        if (prefs.getLong("reengagement_date", 0L) == 0L) {
            prefs.edit().putLong("reengagement_date", System.currentTimeMillis()).apply()
        }
    }
}
