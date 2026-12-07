package com.example.allinonekeyboard.ime

import android.inputmethodservice.InputMethodService
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.LinearLayout
import android.widget.TextView

class AllInOneImeService : InputMethodService() {

    private var currentMode: KeyboardMode = KeyboardMode.STANDARD
    private var isCtrlActive: Boolean = false
    private var isBoldFontActive: Boolean = false
    private lateinit var rootContainer: LinearLayout

    private val autoClosePairs = mapOf(
        "(" to ")",
        "{" to "}",
        "[" to "]",
        "<" to ">",
        "\"" to "\"",
        "'" to "'"
    )

    override fun onCreateInputView(): View {
        rootContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        renderCurrentMode()
        return rootContainer
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        isCtrlActive = false
        renderCurrentMode()
    }

    fun switchMode(mode: KeyboardMode) {
        currentMode = mode
        isCtrlActive = false
        renderCurrentMode()
    }

    fun handleKeyInput(charText: String) {
        val ic = currentInputConnection ?: return

        if (currentMode == KeyboardMode.CODING && isCtrlActive && charText.length == 1) {
            sendCtrlShortcut(charText.uppercase()[0])
            isCtrlActive = false
            return
        }

        if (currentMode == KeyboardMode.CODING && autoClosePairs.containsKey(charText)) {
            val closing = autoClosePairs[charText].orEmpty()
            ic.commitText(charText + closing, 1)
            ic.commitText("", -1)
            return
        }

        val output = if (currentMode == KeyboardMode.FONTS && isBoldFontActive && charText.length == 1) {
            FontMapper.toBoldSerif(charText[0])
        } else {
            charText
        }
        ic.commitText(output, 1)
    }

    fun sendNavigationKey(keyCode: Int) {
        currentInputConnection?.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, keyCode))
        currentInputConnection?.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, keyCode))
    }

    private fun sendCtrlShortcut(upperChar: Char) {
        val keyCode = KeyEvent.keyCodeFromString("KEYCODE_$upperChar")
        if (keyCode != KeyEvent.KEYCODE_UNKNOWN) {
            val down = KeyEvent(0, 0, KeyEvent.ACTION_DOWN, keyCode, 0, KeyEvent.META_CTRL_ON)
            val up = KeyEvent(0, 0, KeyEvent.ACTION_UP, keyCode, 0, KeyEvent.META_CTRL_ON)
            currentInputConnection?.sendKeyEvent(down)
            currentInputConnection?.sendKeyEvent(up)
        }
    }

    private fun renderCurrentMode() {
        if (!::rootContainer.isInitialized) return
        rootContainer.removeAllViews()
        val placeholder = TextView(this).apply {
            text = "Active Mode: ${currentMode.name}"
            setPadding(32, 48, 32, 48)
        }
        rootContainer.addView(placeholder)
    }
}
