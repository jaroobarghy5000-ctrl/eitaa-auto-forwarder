
package com.karatamir.eitaaautoforwarder

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.app.Notification
import android.util.Log

class NotificationService : NotificationListenerService() {

    companion object {
        private const val TAG = "EitaaForwarder"
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {

        // فقط اعلان‌های ایتا
        val packageName = sbn.packageName
        if (!packageName.contains("eitaa", ignoreCase = true)) {
            return
        }

        val extras = sbn.notification.extras

        val title = extras.getCharSequence(
            Notification.EXTRA_TITLE
        )?.toString() ?: ""

        val message = extras.getCharSequence(
            Notification.EXTRA_BIG_TEXT
        )?.toString()
            ?: extras.getCharSequence(
                Notification.EXTRA_TEXT
            )?.toString()
            ?: ""

        if (message.isBlank()) return

        getSharedPreferences(
            "eitaa_messages",
            MODE_PRIVATE
        ).edit()
            .putString("last_title", title)
            .putString("last_message", message)
            .putString("last_package", packageName)
            .apply()

        Log.d(TAG, "Eitaa notification saved")
    }
}
