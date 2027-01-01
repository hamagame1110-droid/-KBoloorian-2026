package com.example.kboloorian

import android.inputmethodservice.InputMethodService
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.LinearLayout
import android.widget.TextView

class KBoloorianIME : InputMethodService() {
    private var kurdish = true
    private var symbols = false
    private var caps = false
    private lateinit var keyboard: LinearLayout
    private val surface = Color.rgb(24, 27, 33)
    private val keyColor = Color.rgb(49, 54, 63)
    private val special = Color.rgb(67, 74, 85)
    private val textColor = Color.rgb(242, 244, 247)

    private val ckbRows = listOf(
        listOf("ق","و","ە","ر","ت","ی","ئ","ح","ۆ","پ"),
        listOf("ا","س","د","ف","گ","ه","ژ","ک","ل"),
        listOf("⇧","ز","خ","ج","ڤ","ب","ن","م","⌫")
    )
    private val enRows = listOf(
        listOf("q","w","e","r","t","y","u","i","o","p"),
        listOf("a","s","d","f","g","h","j","k","l"),
        listOf("⇧","z","x","c","v","b","n","m","⌫")
    )
    private val symbolRows = listOf(
        listOf("1","2","3","4","5","6","7","8","9","0"),
        listOf("@","#","$","%","&","-","+","(",")"),
        listOf("=", "*", "\"", "'", ":", ";", "!", "?", "⌫")
    )

    override fun onCreateInputView(): View {
        keyboard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(4, 7, 4, 8)
            setBackgroundColor(surface)
        }
        buildKeyboard()
        return keyboard
    }

    private fun buildKeyboard() {
        keyboard.removeAllViews()
        val toolbar = LinearLayout(this).apply {
            gravity = Gravity.CENTER_VERTICAL
            orientation = LinearLayout.HORIZONTAL
            setPadding(3, 0, 3, 5)
        }
        listOf("KB", "Cut", "Copy", "Paste", "⋯").forEachIndexed { i, label ->
            toolbar.addView(key(label, if (i == 0) special else surface, 12f) {
                when (i) {
                    1 -> currentInputConnection?.performContextMenuAction(android.R.id.cut)
                    2 -> currentInputConnection?.performContextMenuAction(android.R.id.copy)
                    3 -> currentInputConnection?.performContextMenuAction(android.R.id.paste)
                    4 -> currentInputConnection?.performContextMenuAction(android.R.id.selectAll)
                }
            }, LinearLayout.LayoutParams(0, 38, if (i == 0) 1.3f else 1f).apply { setMargins(2, 0, 2, 0) })
        }
        keyboard.addView(toolbar)
        val rows = if (symbols) symbolRows else if (kurdish) ckbRows else enRows.map { row -> row.map { if (caps) it.uppercase() else it } }
        rows.forEachIndexed { index, row ->
            val line = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
            }
            row.forEach { value ->
                val isSpecial = value in listOf("⇧", "⌫")
                line.addView(key(value, if (isSpecial) special else keyColor, 17f) { handleKey(value) },
                    LinearLayout.LayoutParams(0, 48, 1f).apply { setMargins(2, 3, 2, 3) })
            }
            keyboard.addView(line)
        }
        val bottom = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
        val bottomKeys = listOf("123" to 1.2f, "🌐" to 1f, "," to .7f, "space" to 4.2f, "." to .7f, "↵" to 1.2f)
        bottomKeys.forEach { (v, weight) ->
            bottom.addView(key(v, if (v == "space") keyColor else special, if (v == "space") 13f else 16f) {
                when (v) {
                    "123" -> { symbols = !symbols; buildKeyboard() }
                    "🌐" -> { kurdish = !kurdish; symbols = false; buildKeyboard() }
                    "space" -> currentInputConnection?.commitText(" ", 1)
                    "," , "." -> currentInputConnection?.commitText(v, 1)
                    "↵" -> enter()
                }
            }, LinearLayout.LayoutParams(0, 48, weight).apply { setMargins(2, 3, 2, 0) })
        }
        keyboard.addView(bottom)
    }

    private fun key(label: String, color: Int, size: Float, action: () -> Unit, params: LinearLayout.LayoutParams? = null): TextView {
        return TextView(this).apply {
            text = label
            textSize = size
            setTextColor(textColor)
            gravity = Gravity.CENTER
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            background = GradientDrawable().apply {
                setColor(color)
                cornerRadius = dp(9).toFloat()
            }
            isClickable = true
            isFocusable = true
            setOnClickListener { action() }
            if (params != null) layoutParams = params
        }
    }

    private fun handleKey(value: String) {
        when (value) {
            "⌫" -> {
                val connection = currentInputConnection ?: return
                try { connection.deleteSurroundingTextInCodePoints(1, 0) }
                catch (_: Throwable) { connection.deleteSurroundingText(1, 0) }
            }
            "⇧" -> { caps = !caps; buildKeyboard() }
            else -> {
                currentInputConnection?.commitText(value, 1)
                if (caps && !kurdish && !symbols) { caps = false; buildKeyboard() }
            }
        }
    }

    private fun enter() {
        val connection = currentInputConnection ?: return
        val action = currentInputEditorInfo?.imeOptions?.and(EditorInfo.IME_MASK_ACTION) ?: EditorInfo.IME_ACTION_NONE
        if (action != EditorInfo.IME_ACTION_NONE && action != EditorInfo.IME_ACTION_UNSPECIFIED) {
            connection.performEditorAction(action)
        } else connection.commitText("\n", 1)
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
