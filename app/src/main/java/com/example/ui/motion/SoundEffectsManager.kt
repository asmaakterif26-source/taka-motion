package com.example.ui.motion

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Lightweight PCM tone synthesizer for subtle opt-in UI sound effects (no raw audio assets needed).
 */
object SoundEffectsManager {
    private val scope = CoroutineScope(Dispatchers.Default)

    fun playCoinChime(enabled: Boolean) {
        if (!enabled) return
        playNotes(listOf(880.0 to 70, 1174.66 to 110), volume = 0.14)
    }

    fun playSuccessTone(enabled: Boolean) {
        if (!enabled) return
        playNotes(listOf(587.33 to 65, 880.0 to 120), volume = 0.12)
    }

    fun playKeyTick(enabled: Boolean) {
        if (!enabled) return
        playNotes(listOf(520.0 to 25), volume = 0.06)
    }

    fun playWarningTone(enabled: Boolean) {
        if (!enabled) return
        playNotes(listOf(330.0 to 80, 261.63 to 110), volume = 0.12)
    }

    private fun playNotes(notes: List<Pair<Double, Int>>, volume: Double) {
        scope.launch {
            runCatching {
                val sampleRate = 22050
                val totalSamples = notes.sumOf { (sampleRate * it.second) / 1000 }
                if (totalSamples <= 0) return@runCatching
                val buffer = ShortArray(totalSamples)
                var offset = 0
                for ((freq, ms) in notes) {
                    val count = (sampleRate * ms) / 1000
                    for (i in 0 until count) {
                        val env = exp(-4.5 * i.toDouble() / count.coerceAtLeast(1))
                        val sample = sin(2.0 * PI * freq * i / sampleRate) * volume * env
                        buffer[offset + i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                    }
                    offset += count
                }
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setSampleRate(sampleRate)
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(buffer.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(buffer, 0, buffer.size)
                track.play()
                kotlinx.coroutines.delay(notes.sumOf { it.second }.toLong() + 120L)
                track.release()
            }
        }
    }
}
