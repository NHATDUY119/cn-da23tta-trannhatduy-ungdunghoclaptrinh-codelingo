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
    var isSoundEnabled: Boolean = true

    init {
        try {
            toneGenerator = ToneGenerator(AudioManager.STREAM_MUSIC, 100)
        } catch (e: Exception) {
            Log.e("SoundPlayer", "Could not initialize ToneGenerator", e)
        }
    }

    fun playCorrect() {
        CoroutineScope(Dispatchers.IO).launch {
            if (!isSoundEnabled) return@launch
            try {
                // Gamification "Success / Level-Up" (4 nốt arpeggio đi lên tăng tiến)
                toneGenerator?.startTone(ToneGenerator.TONE_DTMF_3, 60)
                delay(70)
                toneGenerator?.startTone(ToneGenerator.TONE_DTMF_6, 60)
                delay(70)
                toneGenerator?.startTone(ToneGenerator.TONE_DTMF_9, 80)
                delay(90)
                toneGenerator?.startTone(ToneGenerator.TONE_DTMF_D, 200) // D là nốt cao nhất
            } catch (e: Exception) {
                Log.e("SoundPlayer", "Error playing correct sound", e)
            }
        }
    }

    fun playVictory() {
        CoroutineScope(Dispatchers.IO).launch {
            if (!isSoundEnabled) return@launch
            try {
                // Fanfare (Ta-Da!)
                toneGenerator?.startTone(ToneGenerator.TONE_DTMF_1, 100)
                delay(110)
                toneGenerator?.startTone(ToneGenerator.TONE_DTMF_5, 100)
                delay(110)
                toneGenerator?.startTone(ToneGenerator.TONE_DTMF_9, 100)
                delay(110)
                toneGenerator?.startTone(ToneGenerator.TONE_DTMF_D, 400)
            } catch (e: Exception) {
                Log.e("SoundPlayer", "Error playing victory sound", e)
            }
        }
    }

    fun playIncorrect() {
        CoroutineScope(Dispatchers.IO).launch {
            if (!isSoundEnabled) return@launch
            try {
                // Cyberpunk "Access Denied / System Error" (2 nốt đi xuống, âm thanh nặng)
                toneGenerator?.startTone(ToneGenerator.TONE_DTMF_A, 100)
                delay(120)
                toneGenerator?.startTone(ToneGenerator.TONE_DTMF_0, 250)
            } catch (e: Exception) {
                Log.e("SoundPlayer", "Error playing incorrect sound", e)
            }
        }
    }

    fun playClick() {
        CoroutineScope(Dispatchers.IO).launch {
            if (!isSoundEnabled) return@launch
            try {
                // Light key switch click
                toneGenerator?.startTone(ToneGenerator.TONE_PROP_PROMPT, 50)
            } catch (e: Exception) {
                Log.e("SoundPlayer", "Error playing click sound", e)
            }
        }
    }
}
