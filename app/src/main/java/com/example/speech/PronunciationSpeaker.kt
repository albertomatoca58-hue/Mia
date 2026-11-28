package com.example.speech

import android.content.Context
import android.speech.tts.TextToSpeech
import android.util.Log
import java.util.Locale

class PronunciationSpeaker(context: Context) {

    private var tts: TextToSpeech? = null
    private var isReady: Boolean = false

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val engine = tts ?: return@TextToSpeech
                val usResult = engine.setLanguage(Locale.US)
                if (usResult == TextToSpeech.LANG_MISSING_DATA ||
                    usResult == TextToSpeech.LANG_NOT_SUPPORTED
                ) {
                    val ukResult = engine.setLanguage(Locale.UK)
                    isReady = ukResult != TextToSpeech.LANG_MISSING_DATA &&
                        ukResult != TextToSpeech.LANG_NOT_SUPPORTED
                } else {
                    isReady = true
                }
            } else {
                Log.w("PronunciationSpeaker", "TextToSpeech init failed with status $status")
                isReady = false
            }
        }
    }

    fun speakEnglish(text: String, slow: Boolean = false) {
        val engine = tts ?: return
        if (!isReady) {
            Log.w("PronunciationSpeaker", "TextToSpeech not ready yet")
            return
        }
        engine.setSpeechRate(if (slow) 0.62f else 0.9f)
        engine.setPitch(1.05f)
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, text.hashCode().toString())
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        isReady = false
    }
}
