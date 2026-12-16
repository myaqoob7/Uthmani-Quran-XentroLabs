package com.uthmani.quran.holyquran.common.fcm.notification

import android.content.Context
import android.content.Intent
import androidx.core.net.toUri
import com.uthmani.quran.holyquran.common.fcm.models.NotificationPayload
import com.uthmani.quran.holyquran.presentation.startup.StartupActivity

object NotificationNavigation {

    fun create(context: Context, payload: NotificationPayload): Intent {

        return when (payload) {

            is NotificationPayload.General ->
                context.packageManager.getLaunchIntentForPackage(
                    context.packageName
                ) ?: Intent(context, StartupActivity::class.java)

            is NotificationPayload.Reengagement ->
                context.packageManager.getLaunchIntentForPackage(
                    context.packageName
                ) ?: Intent(context, StartupActivity::class.java)

            is NotificationPayload.ExternalLink ->
                Intent(Intent.ACTION_VIEW, payload.url.toUri())
        }
    }
}
