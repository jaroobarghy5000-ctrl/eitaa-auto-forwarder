
package com.karatamir.eitaaautoforwarder

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.app.Notification
import android.util.Log
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

class NotificationService : NotificationListenerService() {

    companion object {
        private const val TAG = "EitaaForwarder"
        private const val EITAA_PACKAGE = "ir.eitaa.messenger"
        private const val TARGET_GROUP = "بازار خرید و فروش"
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

        val groupName = if (conversation.isNotBlank()) {
            conversation
        } else {
            sender
        }

        if (groupName.trim() != TARGET_GROUP) return

        val message = extras.getCharSequence(
            Notification.EXTRA_BIG_TEXT
        )?.toString()
            ?: extras.getCharSequence(
                Notification.EXTRA_TEXT
            )?.toString()
            ?: ""

        if (message.isBlank()) return

        val prefs = getSharedPreferences(
            "eitaa_messages",
            MODE_PRIVATE
        )

        prefs.edit()
            .putString("last_title", groupName)
            .putString("last_sender", sender)
            .putString("last_message", message)
            .apply()

        val fingerprint = sbn.key + "|" + message

        if (prefs.getString("last_sent_fingerprint", "") == fingerprint) {
            return
        }

        Thread {
            sendToEitaa(message, fingerprint)
        }.start()
    }

    private fun sendToEitaa(message: String, fingerprint: String) {

        val botPrefs = getSharedPreferences(
            "bot_settings",
            MODE_PRIVATE
        )

        val token = botPrefs.getString("bot_token", "") ?: ""
        val chatId = botPrefs.getString("chat_id", "") ?: ""

        if (token.isBlank() || chatId.isBlank()) return

        var connection: HttpURLConnection? = null

        try {
            val url = URL(
                "https://eitaayar.ir/api/$token/sendMessage"
            )

            connection = url.openConnection() as HttpURLConnection

            connection.requestMethod = "POST"
            connection.connectTimeout = 15000
            connection.readTimeout = 15000
            connection.doOutput = true
            connection.setRequestProperty(
                "Content-Type",
                "application/x-www-form-urlencoded; charset=UTF-8"
            )

            val data =
                "chat_id=${URLEncoder.encode(chatId, "UTF-8")}" +
                "&text=${URLEncoder.encode(message, "UTF-8")}"

            connection.outputStream.use {
                it.write(data.toByteArray(Charsets.UTF_8))
            }

            val response = connection.inputStream
                .bufferedReader()
                .use { it.readText() }

            Log.d(TAG, "Eitaa response: $response")

            if (response.contains("\"ok\":true")) {
                getSharedPreferences(
                    "eitaa_messages",
                    MODE_PRIVATE
                ).edit()
                    .putString("last_sent_fingerprint", fingerprint)
                    .putString("last_send_status", "ارسال موفق")
                    .apply()
            } else {
                getSharedPreferences(
                    "eitaa_messages",
                    MODE_PRIVATE
                ).edit()
                    .putString("last_send_status", "ارسال ناموفق: $response")
                    .apply()
            }

        } catch (e: Exception) {
            Log.e(TAG, "Send failed", e)

            getSharedPreferences(
                "eitaa_messages",
                MODE_PRIVATE
            ).edit()
                .putString("last_send_status", "خطا: ${e.message}")
                .apply()

        } finally {
            connection?.disconnect()
        }
    }
}
