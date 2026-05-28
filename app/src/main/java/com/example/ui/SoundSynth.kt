package com.example.ui

import android.media.AudioManager
import android.media.ToneGenerator

object SoundSynth {
    private var toneGen: ToneGenerator? = null

    init {
        try {
            // Use standard music stream at comfortable volume
            toneGen = ToneGenerator(AudioManager.STREAM_MUSIC, 70)
        } catch (e: Exception) {
            // Graceful fallback if device audio limits creation
        }
    }

    fun playTerminalClick() {
        execute {
            toneGen?.startTone(ToneGenerator.TONE_PROP_BEEP, 30)
        }
    }

    fun playGlitchWarning() {
        execute {
            toneGen?.startTone(ToneGenerator.TONE_PROP_BEEP2, 180)
        }
    }

    fun playAnomalyTone() {
        execute {
            toneGen?.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 350)
        }
    }

    fun playEerieStatic() {
        execute {
            toneGen?.startTone(ToneGenerator.TONE_CDMA_PIP, 250)
        }
    }

    fun playUnlockTone() {
        execute {
            toneGen?.startTone(ToneGenerator.TONE_CDMA_HIGH_L, 400)
        }
    }

    private fun execute(action: () -> Unit) {
        Thread {
            try {
                action()
            } catch (e: Exception) {
                // Ignore any thread/playback disruptions
            }
        }.start()
    }
}
