package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class SoundEffectPlayer {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val sampleRate = 22050

    fun playSelect(enabled: Boolean) {
        if (!enabled) return
        playTone(startFreq = 540.0, endFreq = 780.0, durationMs = 75, volume = 0.28)
    }

    fun playPour(enabled: Boolean) {
        if (!enabled) return
        scope.launch {
            // Cascading water-droplet chime series
            val freqs = listOf(420.0, 520.0, 640.0, 760.0)
            val totalSamples = (sampleRate * 0.28).toInt()
            val pcm = ShortArray(totalSamples)
            for (i in 0 until totalSamples) {
                val t = i.toDouble() / sampleRate
                val step = ((t / 0.28) * freqs.size).toInt().coerceIn(0, freqs.lastIndex)
                val f = freqs[step] + sin(t * 28.0) * 35.0
                val env = exp(-t * 6.5) * sin(PI * (i.toDouble() / totalSamples))
                val sample = sin(2.0 * PI * f * t) * env * 0.35
                pcm[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
            writePcm(pcm)
        }
    }

    fun playInvalid(enabled: Boolean) {
        if (!enabled) return
        playTone(startFreq = 240.0, endFreq = 160.0, durationMs = 110, volume = 0.25)
    }

    fun playTubeComplete(enabled: Boolean) {
        if (!enabled) return
        scope.launch {
            playChord(listOf(523.25, 659.25, 783.99), durationMs = 240, volume = 0.26)
        }
    }

    fun playWinFanfare(enabled: Boolean) {
        if (!enabled) return
        scope.launch {
            val notes = listOf(523.25, 659.25, 783.99, 1046.5)
            val noteSamples = (sampleRate * 0.11).toInt()
            val total = noteSamples * notes.size
            val pcm = ShortArray(total)
            for ((idx, freq) in notes.withIndex()) {
                val offset = idx * noteSamples
                for (i in 0 until noteSamples) {
                    val t = i.toDouble() / sampleRate
                    val env = exp(-t * 8.0)
                    val sample = sin(2.0 * PI * freq * t) * env * 0.34
                    pcm[offset + i] = (sample * Short.MAX_VALUE).toInt().toShort()
                }
            }
            writePcm(pcm)
        }
    }

    fun playCoin(enabled: Boolean) {
        if (!enabled) return
        playTone(startFreq = 987.77, endFreq = 1318.51, durationMs = 140, volume = 0.28)
    }

    private fun playTone(startFreq: Double, endFreq: Double, durationMs: Int, volume: Double) {
        scope.launch {
            val count = (sampleRate * durationMs / 1000.0).toInt().coerceAtLeast(1)
            val pcm = ShortArray(count)
            var phase = 0.0
            for (i in 0 until count) {
                val frac = i.toDouble() / count
                val freq = startFreq + (endFreq - startFreq) * frac
                phase += 2.0 * PI * freq / sampleRate
                val env = exp(-frac * 3.5) * (1.0 - frac * 0.3)
                val sample = sin(phase) * env * volume
                pcm[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
            writePcm(pcm)
        }
    }

    private fun playChord(freqs: List<Double>, durationMs: Int, volume: Double) {
        val count = (sampleRate * durationMs / 1000.0).toInt().coerceAtLeast(1)
        val pcm = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val env = exp(-t * 7.0)
            var sum = 0.0
            for (f in freqs) {
                sum += sin(2.0 * PI * f * t)
            }
            val sample = (sum / freqs.size) * env * volume
            pcm[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        writePcm(pcm)
    }

    private fun writePcm(pcm: ShortArray) {
        try {
            val bufferSize = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(pcm.size * 2)

            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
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
                .setBufferSizeInBytes(bufferSize)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(pcm, 0, pcm.size)
            track.play()
            Thread.sleep((pcm.size * 1000L / sampleRate) + 40L)
            track.release()
        } catch (_: Throwable) {
            // AudioTrack may be unavailable in headless unit tests
        }
    }
}
