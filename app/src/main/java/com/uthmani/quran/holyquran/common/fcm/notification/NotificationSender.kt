package com.uthmani.quran.holyquran.common.fcm.notification

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.drawable.Drawable
import android.view.View
import android.widget.RemoteViews
import androidx.core.app.NotificationCompat
import com.bumptech.glide.Glide
import com.bumptech.glide.request.target.CustomTarget
import com.bumptech.glide.request.transition.Transition
import com.uthmani.quran.holyquran.R
import com.uthmani.quran.holyquran.common.fcm.models.NotificationPayload
import kotlin.math.abs

object NotificationSender {

    fun send(context: Context, payload: NotificationPayload) {

        // Re-engagement rule
        if (payload is NotificationPayload.Reengagement) {
            val days = payload.days.toIntOrNull() ?: return
            if (!shouldSendNotification(context, days)) return
        }

        // Ensure notification channel exists (O+)
        NotificationChannelHelper.create(context)

        showNotification(context, payload)
    }

    private fun showNotification(context: Context, payload: NotificationPayload) {

        val intent = NotificationNavigation.create(context, payload)
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)

        val pendingIntent = PendingIntent.getActivity(
            context,
            System.currentTimeMillis().toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // -----------------------------
        // Determine system dark/light mode
        // -----------------------------
        val isDarkMode = when (context.resources.configuration.uiMode and
                Configuration.UI_MODE_NIGHT_MASK) {
            Configuration.UI_MODE_NIGHT_YES -> true
            else -> false
        }

        val textColor = if (isDarkMode) Color.WHITE
        else Color.BLACK

        // -----------------------------
        // RemoteViews setup
        // -----------------------------
        val remoteViews = RemoteViews(context.packageName, R.layout.firebase_notification_view)
        remoteViews.setTextViewText(R.id.tv_title, payload.title)
        remoteViews.setTextViewText(R.id.tv_body, payload.body)

        // Apply text color based on theme
        remoteViews.setTextColor(R.id.tv_title, textColor)
        remoteViews.setTextColor(R.id.tv_body, textColor)

        val channelId = context.getString(R.string.default_notification_channel_id)

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_fcm_notification_small)
            .setOnlyAlertOnce(true)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setCustomContentView(remoteViews)
            .setCustomBigContentView(remoteViews)
            .setPriority(NotificationCompat.PRIORITY_HIGH)

        val manager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val notificationId =
            (System.currentTimeMillis() % Int.MAX_VALUE).toInt()

        // Show notification immediately (text only)
        manager.notify(notificationId, builder.build())

        // -----------------------------
        // Load ICON image
        // -----------------------------
        payload.icon?.let { iconUrl ->
            Glide.with(context)
                .asBitmap()
                .load(iconUrl)
                .into(object : CustomTarget<Bitmap>() {
                    override fun onResourceReady(
                        resource: Bitmap,
                        transition: Transition<in Bitmap>?
                    ) {
                        remoteViews.setViewVisibility(R.id.iv_icon, View.VISIBLE)
                        remoteViews.setImageViewBitmap(R.id.iv_icon, resource)
                        manager.notify(notificationId, builder.build())
                    }

                    override fun onLoadCleared(placeholder: Drawable?) {}
                })
        }

        // -----------------------------
        // Load FEATURE image
        // -----------------------------
        payload.feature?.let { featureUrl ->
            Glide.with(context)
                .asBitmap()
                .load(featureUrl)
                .into(object : CustomTarget<Bitmap>() {
                    override fun onResourceReady(
                        resource: Bitmap,
                        transition: Transition<in Bitmap>?
                    ) {
                        remoteViews.setViewVisibility(R.id.iv_feature, View.VISIBLE)
                        remoteViews.setImageViewBitmap(R.id.iv_feature, resource)
                        manager.notify(notificationId, builder.build())
                    }

                    override fun onLoadCleared(placeholder: Drawable?) {}
                })
        }
    }

    // --------------------------------
    // Re-engagement helpers
    // --------------------------------
    private fun shouldSendNotification(context: Context, days: Int): Boolean {
        if (days == 0) return false

        val daysSpent = getDaysSpent(context)
        val target = abs(days)

        return if (days < 0) {
            daysSpent == target
        } else {
            daysSpent >= target
        }
    }

    private fun getDaysSpent(context: Context): Int {
        val prefs = context.getSharedPreferences("app_preferences", Context.MODE_PRIVATE)
        val dateTime = prefs.getLong("reengagement_date", 0L)
        if (dateTime == 0L) return 0

        val diffMillis = System.currentTimeMillis() - dateTime
        return (diffMillis / (1000 * 60 * 60 * 24)).toInt()
    }
}



