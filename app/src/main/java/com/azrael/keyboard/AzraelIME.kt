package com.azrael.keyboard

import android.inputmethodservice.InputMethodService
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.InputMethodManager

class AzraelIME : InputMethodService() {
    override fun onCreateInputView(): View = AzraelView(this) { code -> handle(code) }

    private fun handle(code: String) {
        val ic = currentInputConnection ?: return
        when (code) {
            "DEL" -> ic.deleteSurroundingText(1, 0)
            "ENTER" -> { ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER))
                         ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER)) }
            "SPACE" -> ic.commitText(" ", 1)
            "SETTINGS" -> (getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager).showInputMethodPicker()
            else -> ic.commitText(code, 1)
        }
    }
}
