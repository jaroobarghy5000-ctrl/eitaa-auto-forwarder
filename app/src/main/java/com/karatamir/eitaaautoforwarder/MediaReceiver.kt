
package com.karatamir.eitaaautoforwarder

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import java.io.File

class MediaReceiver : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        receiveMedia(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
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
                val uri = intent.getParcelableExtra<Uri>(
                    Intent.EXTRA_STREAM
                )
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
            Toast.makeText(
                this,
                "فایلی دریافت نشد",
                Toast.LENGTH_LONG
            ).show()
            finish()
            return
        }

        val folder = File(filesDir, "shared_media")
        folder.mkdirs()

        var savedCount = 0

        for (uri in uris) {
            try {
                val mime = contentResolver.getType(uri) ?: "application/octet-stream"
                val extension = when {
                    mime.contains("image") -> ".jpg"
                    mime.contains("video") -> ".mp4"
                    mime.contains("audio") -> ".audio"
                    else -> ".file"
                }

                val file = File(
                    folder,
                    "media_${System.currentTimeMillis()}_$savedCount$extension"
                )

                contentResolver.openInputStream(uri)?.use { input ->
                    file.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }

                if (file.exists() && file.length() > 0) {
                    savedCount++
                }

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        Toast.makeText(
            this,
            "$savedCount فایل دریافت و ذخیره شد",
            Toast.LENGTH_LONG
        ).show()

        finish()
    }
}
