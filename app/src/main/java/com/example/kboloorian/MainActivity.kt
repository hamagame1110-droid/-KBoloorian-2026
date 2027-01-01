package com.example.kboloorian

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.inputmethod.InputMethodManager
import android.content.Context
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private val bg = 0xFF111318.toInt()
    private val panel = 0xFF20242C.toInt()
    private val ink = 0xFFF1F3F6.toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(26, 42, 26, 24)
            setBackgroundColor(bg)
        }
        root.addView(TextView(this).apply {
            text = "KBoloorian"
            textSize = 30f
            setTextColor(ink)
            gravity = Gravity.CENTER
            typeface = android.graphics.Typeface.DEFAULT_BOLD
        }, LinearLayout.LayoutParams(-1, -2))
        root.addView(TextView(this).apply {
            text = "Sorani Kurdish  •  English"
            textSize = 15f
            setTextColor(0xFF9AA3B2.toInt())
            gravity = Gravity.CENTER
            setPadding(0, 10, 0, 34)
        })
        root.addView(TextView(this).apply {
            text = "A clean, dark keyboard with rounded keys, designed for comfortable Sorani Kurdish and English typing."
            textSize = 16f
            setTextColor(ink)
            gravity = Gravity.CENTER
            setPadding(12, 18, 12, 28)
        })
        root.addView(actionButton("1. Enable KBoloorian") {
            startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
        })
        root.addView(actionButton("2. Choose KBoloorian") {
            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.showInputMethodPicker()
        })
        root.addView(actionButton("Keyboard settings") {
            startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
        })
        root.addView(TextView(this).apply {
            text = "After enabling it, open any text field and select KBoloorian from the keyboard picker."
            textSize = 13f
            setTextColor(0xFF8D96A5.toInt())
            gravity = Gravity.CENTER
            setPadding(8, 28, 8, 0)
        })
        setContentView(root)
    }

    private fun actionButton(label: String, action: () -> Unit) = Button(this).apply {
        text = label
        isAllCaps = false
        textSize = 15f
        setTextColor(ink)
        setBackgroundColor(panel)
        setOnClickListener { action() }
        layoutParams = LinearLayout.LayoutParams(-1, 58).apply { bottomMargin = 12 }
    }
}
