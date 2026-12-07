package com.kaixgen.keyboard.ime

import android.inputmethodservice.InputMethodService
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import androidx.compose.runtime.*
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.*
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner

class AllInOneImeService : InputMethodService(),
    LifecycleOwner,
    ViewModelStoreOwner,
    SavedStateRegistryOwner {

    private val lifecycleRegistry = LifecycleRegistry(this)
    private val store = ViewModelStore()
    private val savedStateRegistryController = SavedStateRegistryController.create(this)

    override val lifecycle: Lifecycle get() = lifecycleRegistry
    override val viewModelStore: ViewModelStore get() = store
    override val savedStateRegistry: SavedStateRegistry get() = savedStateRegistryController.savedStateRegistry

    var currentMode by mutableStateOf(KeyboardMode.STANDARD)
    var isShifted by mutableStateOf(false)
    var isCtrlActive by mutableStateOf(false)
    var isHinglishEnabled by mutableStateOf(true)
    var activeFontStyle by mutableStateOf(FontStyle.NORMAL)
    var currentWordBuffer by mutableStateOf("")
    var hinglishSuggestion by mutableStateOf<String?>(null)

    private val autoClosePairs = mapOf(
        "(" to ")", "{" to "}", "[" to "]", "<" to ">", "\"" to "\"", "'" to "'"
    )

    override fun onCreate() {
        super.onCreate()
        savedStateRegistryController.performRestore(null)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
    }

    override fun onCreateInputView(): View {
        window?.window?.decorView?.let { decor ->
            decor.setViewTreeLifecycleOwner(this)
            decor.setViewTreeViewModelStoreOwner(this)
            decor.setViewTreeSavedStateRegistryOwner(this)
        }
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)

        return ComposeView(this).apply {
            setContent {
                KeyboardRootView(service = this@AllInOneImeService)
            }
        }
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        isCtrlActive = false
        currentWordBuffer = ""
        hinglishSuggestion = null
    }

    override fun onDestroy() {
        super.onDestroy()
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        store.clear()
    }

    fun commitCharacter(raw: String) {
        val ic = currentInputConnection ?: return
        val ch = if (isShifted && raw.length == 1) raw.uppercase() else raw

        if (currentMode == KeyboardMode.CODING && isCtrlActive && ch.length == 1) {
            sendCtrlShortcut(ch.uppercase()[0])
            isCtrlActive = false
            return
        }

        if (currentMode == KeyboardMode.CODING && autoClosePairs.containsKey(ch)) {
            val closing = autoClosePairs[ch].orEmpty()
            ic.commitText(ch + closing, 1)
            sendNavigationKey(KeyEvent.KEYCODE_DPAD_LEFT)
            return
        }

        val out = if (currentMode == KeyboardMode.FONTS) FontMapper.transform(ch, activeFontStyle) else ch
        ic.commitText(out, 1)

        if (currentMode == KeyboardMode.STANDARD && isHinglishEnabled && ch.length == 1 && ch[0].isLetter()) {
            currentWordBuffer += ch
            hinglishSuggestion = HinglishDictionary.translate(currentWordBuffer)
        } else {
            currentWordBuffer = ""
            hinglishSuggestion = null
        }

        if (isShifted) isShifted = false
    }

    fun applyHinglishSuggestion() {
        val ic = currentInputConnection ?: return
        val hindi = hinglishSuggestion ?: return
        if (currentWordBuffer.isNotEmpty()) {
            ic.deleteSurroundingText(currentWordBuffer.length, 0)
        }
        ic.commitText("$hindi ", 1)
        currentWordBuffer = ""
        hinglishSuggestion = null
    }

    fun commitSpace() {
        val ic = currentInputConnection ?: return
        ic.commitText(" ", 1)
        currentWordBuffer = ""
        hinglishSuggestion = null
    }

    fun handleBackspace() {
        val ic = currentInputConnection ?: return
        ic.deleteSurroundingText(1, 0)
        if (currentWordBuffer.isNotEmpty()) {
            currentWordBuffer = currentWordBuffer.dropLast(1)
            hinglishSuggestion = if (currentWordBuffer.isNotEmpty()) HinglishDictionary.translate(currentWordBuffer) else null
        }
    }

    fun handleEnter() {
        sendNavigationKey(KeyEvent.KEYCODE_ENTER)
        currentWordBuffer = ""
        hinglishSuggestion = null
    }

    fun insertText(text: String) {
        currentInputConnection?.commitText(text, 1)
    }

    fun sendNavigationKey(keyCode: Int) {
        currentInputConnection?.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, keyCode))
        currentInputConnection?.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, keyCode))
    }

    fun sendCtrlShortcut(upperChar: Char) {
        val keyCode = KeyEvent.keyCodeFromString("KEYCODE_$upperChar")
        if (keyCode != KeyEvent.KEYCODE_UNKNOWN) {
            currentInputConnection?.sendKeyEvent(KeyEvent(0, 0, KeyEvent.ACTION_DOWN, keyCode, 0, KeyEvent.META_CTRL_ON))
            currentInputConnection?.sendKeyEvent(KeyEvent(0, 0, KeyEvent.ACTION_UP, keyCode, 0, KeyEvent.META_CTRL_ON))
        }
    }

    fun openImePicker() {
        val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        imm.showInputMethodPicker()
    }
    }
