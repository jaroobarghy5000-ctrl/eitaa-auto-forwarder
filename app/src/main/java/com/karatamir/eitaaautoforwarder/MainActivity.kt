
package com.karatamir.eitaaautoforwarder

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.provider.Settings
import android.graphics.Color
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Button

class MainActivity : Activity() {

    private lateinit var messageView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(30, 40, 30, 40)
            setBackgroundColor(Color.WHITE)
        }

        val title = TextView(this).apply {
            text = "انتقال خودکار پیام‌های ایتا"
            textSize = 22f
            setTextColor(Color.BLACK)
            gravity = Gravity.CENTER
        }

        val status = TextView(this).apply {
            text = "\nوضعیت: آماده دریافت اعلان‌ها"
            textSize = 17f
            setTextColor(Color.rgb(0, 130, 0))
            gravity = Gravity.CENTER
        }

        messageView = TextView(this).apply {
            text = "\nهنوز پیامی دریافت نشده است"
            textSize = 16f
            setTextColor(Color.DKGRAY)
            gravity = Gravity.CENTER
        }

        val refreshButton = Button(this).apply {
            text = "بررسی آخرین پیام"
            setOnClickListener {
                showLastMessage()
            }
        }

        val settingsButton = Button(this).apply {
            text = "تنظیم دسترسی اعلان‌ها"
            setOnClickListener {
                startActivity(
                    Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
                )
            }
        }

        layout.addView(title)
        layout.addView(status)
        layout.addView(messageView)
        layout.addView(refreshButton)
        layout.addView(settingsButton)

        setContentView(layout)

        showLastMessage()
    }

    private fun showLastMessage() {
        val prefs = getSharedPreferences(
            "eitaa_messages",
            MODE_PRIVATE
        )

        val title = prefs.getString("last_title", "")
        val message = prefs.getString("last_message", "")

        messageView.text = if (message.isNullOrBlank()) {
            "هنوز پیامی دریافت نشده است"
        } else {
            "فرستنده یا گروه: $title\n\nآخرین پیام:\n$message"
        }
    }

    override fun onResume() {
        super.onResume()
        if (::messageView.isInitialized) {
            showLastMessage()
        }
    }
}
