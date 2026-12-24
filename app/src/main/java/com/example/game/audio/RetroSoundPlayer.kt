package com.example.game.audio

import android.media.AudioManager
import android.media.ToneGenerator

class RetroSoundPlayer {
    private val generator: ToneGenerator? = try {
        ToneGenerator(AudioManager.STREAM_MUSIC, 38)
    } catch (_: Throwable) {
        null
    }

    var enabled: Boolean = true

    fun playStep() = tone(ToneGenerator.TONE_PROP_BEEP, 28)
    fun playBump() = tone(ToneGenerator.TONE_SUP_ERROR, 55)
    fun playSelect() = tone(ToneGenerator.TONE_PROP_ACK, 55)
    fun playAttack() = tone(ToneGenerator.TONE_DTMF_D, 85)
    fun playSuperEffective() = tone(ToneGenerator.TONE_PROP_BEEP2, 130)
    fun playBallThrow() = tone(ToneGenerator.TONE_DTMF_9, 75)
    fun playCaught() = tone(ToneGenerator.TONE_CDMA_CONFIRM, 240)
    fun playHeal() = tone(ToneGenerator.TONE_SUP_CONFIRM, 210)
    fun playVictory() = tone(ToneGenerator.TONE_CDMA_HIGH_L, 260)

    private fun tone(type: Int, durationMs: Int) {
        if (!enabled) return
        try {
            generator?.startTone(type, durationMs)
        } catch (_: Throwable) {
            // Safe no-op on devices without audio sink
        }
    }

    fun release() {
        try {
            generator?.release()
        } catch (_: Throwable) {
        }
    }
}
