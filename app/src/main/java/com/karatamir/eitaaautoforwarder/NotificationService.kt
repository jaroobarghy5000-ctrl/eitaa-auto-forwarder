
package com.karatamir.eitaaautoforwarder

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.app.Notification

class NotificationService : NotificationListenerService() {

    companion object {
        private const val EITAA_PACKAGE = "ir.eitaa.messenger"
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {

        if (sbn.packageName != EITAA_PACKAGE) return

        val extras = sbn.notification.extras

        val sender = extras.getCharSequence(
            Notification.EXTRA_TITLE
        )?.toString() ?: ""

        val conversation = extras.getCharSequence(
            "android.conversationTitle"
        )?.toString() ?: ""

        val message = extras.getCharSequence(
            Notification.EXTRA_BIG_TEXT
        )?.toString()
            ?: extras.getCharSequence(
                Notification.EXTRA_TEXT
            )?.toString()
            ?: ""

        if (message.isBlank()) return

        val groupName = if (conversation.isNotBlank()) {
            conversation
        } else {
            sender
        }

        getSharedPreferences(
            "eitaa_messages",
            MODE_PRIVATE
        ).edit()
            .putString("last_title", groupName)
            .putString("last_sender", sender)
            .putString("last_message", message)
            .putString("last_package", sbn.packageName)
            .apply()
    }
}
