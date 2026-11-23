
package com.karatamir.eitaaautoforwarder

import android.app.Activity
import android.os.Bundle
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

        val prefs = getSharedPreferences(
            "bot_settings", MODE_PRIVATE
        )

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 35, 28, 35)
            setBackgroundColor(Color.WHITE)
        }

        val title = TextView(this).apply {
            text = "تنظیمات ربات ایتا"
            textSize = 23f
            setTextColor(Color.BLACK)
            gravity = Gravity.CENTER
        }

        tokenInput = EditText(this).apply {
            hint = "توکن ربات"
            inputType = InputType.TYPE_CLASS_TEXT or
                InputType.TYPE_TEXT_VARIATION_PASSWORD
            setSingleLine(true)
            setText(prefs.getString("bot_token", ""))
        }

        chatInput = EditText(this).apply {
            hint = "شناسه گروه مقصد"
            inputType = InputType.TYPE_CLASS_TEXT
            setSingleLine(true)
            setText(prefs.getString("chat_id", ""))
        }

        val saveButton = Button(this).apply {
            text = "ذخیره تنظیمات"
            setOnClickListener {
                val token = tokenInput.text.toString().trim()
                val chat = chatInput.text.toString().trim()

                if (token.isBlank() || chat.isBlank()) {
                    messageView.text =
                        "لطفاً هر دو قسمت را پر کن"
                } else {
                    prefs.edit()
                        .putString("bot_token", token)
                        .putString("chat_id", chat)
                        .apply()

                    messageView.text =
                        "تنظیمات ذخیره شد"
                }
            }
        }

        messageView = TextView(this).apply {
            text = "توکن و شناسه گروه را وارد کن"
            textSize = 16f
            setTextColor(Color.DKGRAY)
            gravity = Gravity.CENTER
        }

        layout.addView(title)
        layout.addView(tokenInput)
        layout.addView(chatInput)
        layout.addView(saveButton)
        layout.addView(messageView)

        setContentView(layout)
    }
}
