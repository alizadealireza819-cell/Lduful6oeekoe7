package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Lightweight synthesized retro-arcade PCM sound effects engine.
 * Generates crisp procedural tones offline without external audio assets.
 */
class SoundEngine {
    private val executor = Executors.newSingleThreadExecutor()
    @Volatile
    var isEnabled: Boolean = true

    private val sampleRate = 22050

    fun playLaser() {
        if (!isEnabled) return
        playAsync {
            synthesizeSweep(
                durationMs = 55,
                startFreq = 980.0,
                endFreq = 320.0,
                volume = 0.14f,
                squareMix = 0.35f,
            )
        }
    }

    fun playExplosion(heavy: Boolean = false) {
        if (!isEnabled) return
        playAsync {
            synthesizeNoiseBurst(
                durationMs = if (heavy) 240 else 120,
                volume = if (heavy) 0.32f else 0.2f,
            )
        }
    }

    fun playStarPickup() {
        if (!isEnabled) return
        playAsync {
            synthesizeSweep(
                durationMs = 95,
                startFreq = 660.0,
                endFreq = 1320.0,
                volume = 0.22f,
                squareMix = 0.1f,
            )
        }
    }

    fun playPowerUp() {
        if (!isEnabled) return
        playAsync {
            synthesizeArpeggio(
                freqs = doubleArrayOf(523.25, 659.25, 783.99, 1046.50),
                stepMs = 45,
                volume = 0.24f,
            )
        }
    }

    fun playPulseBomb() {
        if (!isEnabled) return
        playAsync {
            synthesizeSweep(
                durationMs = 320,
                startFreq = 520.0,
                endFreq = 90.0,
                volume = 0.35f,
                squareMix = 0.5f,
            )
        }
    }

    fun playDamage() {
        if (!isEnabled) return
        playAsync {
            synthesizeSweep(
                durationMs = 170,
                startFreq = 220.0,
                endFreq = 75.0,
                volume = 0.32f,
                squareMix = 0.7f,
            )
        }
    }

    fun playBossWarning() {
        if (!isEnabled) return
        playAsync {
            synthesizeArpeggio(
                freqs = doubleArrayOf(310.0, 220.0, 310.0, 220.0),
                stepMs = 95,
                volume = 0.26f,
            )
        }
    }

    private fun playAsync(block: () -> ShortArray) {
        try {
            executor.execute {
                if (!isEnabled) return@execute
                runCatching {
                    val samples = block()
                    writePcm(samples)
                }
            }
        } catch (_: Throwable) {
            // Ignore rejected tasks during shutdown
        }
    }

    private fun synthesizeSweep(
        durationMs: Int,
        startFreq: Double,
        endFreq: Double,
        volume: Float,
        squareMix: Float,
    ): ShortArray {
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / count
            val freq = startFreq + (endFreq - startFreq) * t
            phase += 2.0 * PI * freq / sampleRate
            val sine = sin(phase)
            val square = if (sine >= 0.0) 1.0 else -1.0
            val wave = sine * (1.0 - squareMix) + square * squareMix
            val env = exp(-t * 3.2) * (1.0 - t)
            out[i] = (wave * env * volume * Short.MAX_VALUE).toInt().coerceIn(-32767, 32767).toShort()
        }
        return out
    }

    private fun synthesizeNoiseBurst(durationMs: Int, volume: Float): ShortArray {
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        var lowpass = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / count
            val white = Random.nextDouble(-1.0, 1.0)
            lowpass = lowpass * 0.72 + white * 0.28
            val env = exp(-t * 4.0)
            out[i] = (lowpass * env * volume * Short.MAX_VALUE).toInt().coerceIn(-32767, 32767).toShort()
        }
        return out
    }

    private fun synthesizeArpeggio(
        freqs: DoubleArray,
        stepMs: Int,
        volume: Float,
    ): ShortArray {
        val stepSamples = (sampleRate * stepMs) / 1000
        val out = ShortArray(stepSamples * freqs.size)
        var phase = 0.0
        for (s in freqs.indices) {
            val freq = freqs[s]
            for (i in 0 until stepSamples) {
                val t = i.toDouble() / stepSamples
                phase += 2.0 * PI * freq / sampleRate
                val env = (1.0 - t * 0.6)
                val idx = s * stepSamples + i
                out[idx] = (sin(phase) * env * volume * Short.MAX_VALUE).toInt().coerceIn(-32767, 32767).toShort()
            }
        }
        return out
    }

    private fun writePcm(samples: ShortArray) {
        val byteCount = samples.size * 2
        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
        )
        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build(),
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build(),
            )
            .setBufferSizeInBytes(maxOf(minBuf, byteCount))
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        track.write(samples, 0, samples.size)
        track.play()
        val sleepMs = (samples.size * 1000L / sampleRate) + 25L
        Thread.sleep(sleepMs)
        track.stop()
        track.release()
    }

    fun release() {
        executor.shutdownNow()
    }
}
