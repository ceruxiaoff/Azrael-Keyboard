package com.azrael.keyboard

import android.inputmethodservice.InputMethodService
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Handler
import android.os.Looper
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.InputMethodManager
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

class AzraelIME : InputMethodService() {
    private val soundHandler = Handler(Looper.getMainLooper())

    override fun onCreateInputView(): View = AzraelView(this) { code -> handle(code) }

    // Original soft, short mechanical click inspired by the iPhone keyboard feel.
    // It is synthesized locally; no Apple audio file is used.
    private fun playKeyClick() {
        try {
            val sampleRate = 24000
            val sampleCount = (sampleRate * 0.028f).toInt()
            val pcm = ShortArray(sampleCount)
            for (i in pcm.indices) {
                val t = i.toDouble() / sampleRate
                val envelope = exp(-t * 155.0)
                val tone = 0.58 * sin(2.0 * PI * 3100.0 * t) +
                    0.24 * sin(2.0 * PI * 1750.0 * t) +
                    0.18 * Random.nextDouble(-1.0, 1.0)
                pcm[i] = (tone * envelope * 5200.0).toInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }

            val attributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            val format = AudioFormat.Builder()
                .setSampleRate(sampleRate)
                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                .build()
            val track = AudioTrack.Builder()
                .setAudioAttributes(attributes)
                .setAudioFormat(format)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .setBufferSizeInBytes(pcm.size * 2)
                .build()

            track.write(pcm, 0, pcm.size, AudioTrack.WRITE_BLOCKING)
            track.play()
            soundHandler.postDelayed({
                try {
                    track.stop()
                } catch (_: IllegalStateException) {
                }
                track.release()
            }, 90L)
        } catch (_: Exception) {
            // Sound is optional: typing must continue even if audio is unavailable.
        }
    }

    private fun handle(code: String) {
        playKeyClick()
        val ic = currentInputConnection ?: return
        when (code) {
            "DEL" -> ic.deleteSurroundingText(1, 0)
            "ENTER" -> {
                ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER))
                ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER))
            }
            "SPACE" -> ic.commitText(" ", 1)
            "SETTINGS" -> (getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager).showInputMethodPicker()
            else -> ic.commitText(code, 1)
        }
    }
}
