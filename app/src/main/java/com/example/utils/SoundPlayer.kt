package com.example.utils

import android.media.AudioManager
import android.media.ToneGenerator
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

object SoundPlayer {
    private var toneGenerator: ToneGenerator? = null

    init {
        try {
            toneGenerator = ToneGenerator(AudioManager.STREAM_MUSIC, 100)
        } catch (e: Exception) {
            Log.e("SoundPlayer", "Could not initialize ToneGenerator", e)
        }
    }

    fun playCorrect() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // High double mechanical click / chime sound
                toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 100)
                delay(120)
                toneGenerator?.startTone(ToneGenerator.TONE_PROP_ACK, 120)
            } catch (e: Exception) {
                Log.e("SoundPlayer", "Error playing correct sound", e)
            }
        }
    }

    fun playIncorrect() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Low buzzer / critical double buzz sound
                toneGenerator?.startTone(ToneGenerator.TONE_PROP_NACK, 250)
            } catch (e: Exception) {
                Log.e("SoundPlayer", "Error playing incorrect sound", e)
            }
        }
    }

    fun playClick() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Light key switch click
                toneGenerator?.startTone(ToneGenerator.TONE_PROP_PROMPT, 50)
            } catch (e: Exception) {
                Log.e("SoundPlayer", "Error playing click sound", e)
            }
        }
    }
}
