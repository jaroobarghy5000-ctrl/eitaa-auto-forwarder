
package com.karatamir.eitaaautoforwarder

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.app.Notification
import android.util.Log

class NotificationService : NotificationListenerService() {

    companion object {
        private const val TAG = "EitaaForwarder"

        // شناسه بسته ایتا
        private const val EITAA_PACKAGE = "ir.eitaa.messenger"
    }

    override fun onNotificationPosted(
        sbn: StatusBarNotification
    ) {
        if (sbn.packageName != EITAA_PACKAGE) return

        val extras = sbn.notification.extras

        val title = extras.getCharSequence(
            Notification.EXTRA_TITLE
        )?.toString() ?: ""

        val message = extras.getCharSequence(
            Notification.EXTRA_TEXT
        )?.toString() ?: ""

        if (message.isBlank()) return

        getSharedPreferences(
            "eitaa_messages",
            MODE_PRIVATE
        ).edit()
            .putString("last_title", title)
            .putString("last_message", message)
            .apply()

        Log.d(TAG, "New Eitaa notification received")
    }
}
