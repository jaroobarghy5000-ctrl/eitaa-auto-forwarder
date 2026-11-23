
package com.karatamir.eitaaautoforwarder

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.provider.Settings
import android.graphics.Color
import android.text.InputType
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {

    private lateinit var tokenInput: EditText
    private lateinit var chatInput: EditText
    private lateinit var messageView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val botPrefs = getSharedPreferences("bot_settings", MODE_PRIVATE)
        val msgPrefs = getSharedPreferences("eitaa_messages", MODE_PRIVATE)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(25, 30, 25, 30)
            setBackgroundColor(Color.WHITE)
        }

        val title = TextView(this).apply {
            text = "انتقال خودکار پیام‌های ایتا"
            textSize = 22f
            setTextColor(Color.BLACK)
            gravity = Gravity.CENTER
        }

        tokenInput = EditText(this).apply {
            hint = "توکن ربات"
            inputType = InputType.TYPE_CLASS_TEXT or
                InputType.TYPE_TEXT_VARIATION_PASSWORD
            setSingleLine(true)
            setText(botPrefs.getString("bot_token", ""))
        }

        chatInput = EditText(this).apply {
            hint = "شناسه گروه مقصد"
            setSingleLine(true)
            setText(botPrefs.getString("chat_id", ""))
        }

        val saveButton = Button(this).apply {
            text = "ذخیره تنظیمات ربات"
            setOnClickListener {
                val token = tokenInput.text.toString().trim()
                val chat = chatInput.text.toString().trim()

                if (token.isBlank() || chat.isBlank()) {
                    messageView.text = "هر دو قسمت را وارد کن"
                } else {
                    botPrefs.edit()
                        .putString("bot_token", token)
                        .putString("chat_id", chat)
                        .apply()

                    messageView.text = "تنظیمات ربات ذخیره شد"
                }
            }
        }

        val messageTitle = TextView(this).apply {
            text = "\nآخرین پیام دریافتی از ایتا:"
            textSize = 18f
            setTextColor(Color.BLACK)
        }

        messageView = TextView(this).apply {
            text = "هنوز پیامی دریافت نشده است"
            textSize = 16f
            setTextColor(Color.DKGRAY)
            setPadding(0, 15, 0, 15)
        }

        val refreshButton = Button(this).apply {
            text = "بررسی آخرین پیام"
            setOnClickListener {
                showLastMessage()
            }
        }

        val permissionButton = Button(this).apply {
            text = "تنظیم دسترسی اعلان‌ها"
            setOnClickListener {
                startActivity(
                    Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
                )
            }
        }

        layout.addView(title)
        layout.addView(tokenInput)
        layout.addView(chatInput)
        layout.addView(saveButton)
        layout.addView(messageTitle)
        layout.addView(messageView)
        layout.addView(refreshButton)
        layout.addView(permissionButton)

        setContentView(layout)

        showLastMessage()
    }

    private fun showLastMessage() {
        val prefs = getSharedPreferences("eitaa_messages", MODE_PRIVATE)

        val title = prefs.getString("last_title", "")
        val sender = prefs.getString("last_sender", "")
        val message = prefs.getString("last_message", "")

        messageView.text = if (message.isNullOrBlank()) {
            "هنوز پیامی دریافت نشده است"
        } else {
            "گروه یا عنوان: $title\n" +
            "فرستنده: $sender\n\n" +
            "متن پیام:\n$message"
        }
    }

    override fun onResume() {
        super.onResume()
        if (::messageView.isInitialized) {
            showLastMessage()
        }
    }
}
