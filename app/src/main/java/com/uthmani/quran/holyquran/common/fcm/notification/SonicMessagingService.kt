package com.uthmani.quran.holyquran.common.fcm.notification

import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.uthmani.quran.holyquran.utils.helpers.permissions.hasNotificationPermission

class SonicMessagingService : FirebaseMessagingService() {

    override fun onMessageReceived(message: RemoteMessage) {

        if (hasNotificationPermission().not()) return

        val payload = NotificationPayloadMapper.from(message.data)
            ?: return

        NotificationSender.send(this, payload)
    }

    override fun onNewToken(p0: String) {
        super.onNewToken(p0)
    }
}