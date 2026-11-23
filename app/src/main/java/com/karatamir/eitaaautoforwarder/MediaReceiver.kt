package com.karatamir.eitaaautoforwarder

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID

class MediaReceiver : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        receiveMedia(intent)
    }

    private fun receiveMedia(intent: Intent?) {
        if (intent == null) {
            finish()
            return
        }

        val uris = mutableListOf<Uri>()

        when (intent.action) {
            Intent.ACTION_SEND -> {
                val uri = intent.getParcelableExtra<Uri>(Intent.EXTRA_STREAM)
                if (uri != null) uris.add(uri)
            }

            Intent.ACTION_SEND_MULTIPLE -> {
                val list = intent.getParcelableArrayListExtra<Uri>(
                    Intent.EXTRA_STREAM
                )
                if (list != null) uris.addAll(list)
            }
        }

        if (uris.isEmpty()) {
            Toast.makeText(this, "فایلی دریافت نشد", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        val folder = File(filesDir, "shared_media")
        folder.mkdirs()

        Thread {
            var savedCount = 0
            var sentCount = 0

            for (uri in uris) {
                try {
                    val mime = contentResolver.getType(uri)
                        ?: "application/octet-stream"

                    val file = File(
                        folder,
                        "media_${System.currentTimeMillis()}_${UUID.randomUUID()}"
                    )

                    contentResolver.openInputStream(uri)?.use { input ->
                        file.outputStream().use { output ->
                            input.copyTo(output)
                        }
                    }

                    if (file.exists() && file.length() > 0) {
                        savedCount++

                        if (sendFile(file, mime)) {
                            sentCount++
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }

            runOnUiThread {
                Toast.makeText(
                    this,
                    "$savedCount فایل ذخیره شد؛ $sentCount فایل ارسال شد",
                    Toast.LENGTH_LONG
                ).show()
                finish()
            }
        }.start()
    }

    private fun sendFile(file: File, mime: String): Boolean {
        val prefs = getSharedPreferences("bot_settings", MODE_PRIVATE)
        val token = prefs.getString("bot_token", "") ?: ""
        val chatId = prefs.getString("chat_id", "") ?: ""

        if (token.isBlank() || chatId.isBlank()) return false

        var connection: HttpURLConnection? = null

        try {
            val boundary = "----Eitaa${UUID.randomUUID()}"

            val url = URL("https://eitaayar.ir/api/$token/sendFile")
            connection = url.openConnection() as HttpURLConnection

            connection.requestMethod = "POST"
            connection.connectTimeout = 20000
            connection.readTimeout = 30000
            connection.doOutput = true

            connection.setRequestProperty(
                "Content-Type",
                "multipart/form-data; boundary=$boundary"
            )

            connection.outputStream.use { output ->

                fun writeText(value: String) {
                    output.write(value.toByteArray(Charsets.UTF_8))
                }

                writeText("--$boundary\r\n")
                writeText(
                    "Content-Disposition: form-data; name=\"chat_id\"\r\n\r\n"
                )
                writeText("$chatId\r\n")

                writeText("--$boundary\r\n")
                writeText(
                    "Content-Disposition: form-data; name=\"file\"; filename=\"${file.name}\"\r\n"
                )
                writeText("Content-Type: $mime\r\n\r\n")

                file.inputStream().use { input ->
                    input.copyTo(output)
                }

                writeText("\r\n--$boundary--\r\n")
                output.flush()
            }

            val code = connection.responseCode

            val response = (
                if (code in 200..299) connection.inputStream
                else connection.errorStream
            )?.bufferedReader()?.use { it.readText() } ?: ""

            return code in 200..299 &&
                (response.contains("\"ok\":true") ||
                 response.contains("\"ok\": true"))

        } catch (e: Exception) {
            e.printStackTrace()
            return false
        } finally {
            connection?.disconnect()
        }
    }
}
