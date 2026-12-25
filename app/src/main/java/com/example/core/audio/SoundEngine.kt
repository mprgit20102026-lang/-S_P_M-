package com.example.core.audio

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

/**
 * Fully offline procedural harmonic sound synthesizer for SMART PLAY MAHN.
 * Generates soft crystalline chimes and subtle tactile feedback without external MP3 assets.
 */
class SoundEngine {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    @Volatile var enabled: Boolean = true

    fun playTap() = playChord(doubleArrayOf(520.0), durationMs = 60, volume = 0.14)
    fun playToggle(active: Boolean) = playChord(
        if (active) doubleArrayOf(660.0, 880.0) else doubleArrayOf(440.0),
        durationMs = 80,
        volume = 0.15
    )
    fun playHint() = playChord(doubleArrayOf(587.33, 880.0), durationMs = 180, volume = 0.16)
    fun playSuccess() = playArpeggio(doubleArrayOf(523.25, 659.25, 783.99, 1046.50), noteMs = 95, volume = 0.22)
    fun playDiscovery() = playArpeggio(doubleArrayOf(440.0, 554.37, 659.25, 880.0, 1108.73), noteMs = 110, volume = 0.24)
    fun playError() = playChord(doubleArrayOf(220.0, 207.65), durationMs = 190, volume = 0.18)

    private fun playChord(frequencies: DoubleArray, durationMs: Int, volume: Double) {
        if (!enabled) return
        scope.launch {
            runCatching {
                val sampleRate = 22050
                val numSamples = (sampleRate * durationMs) / 1000
                val pcm = ShortArray(numSamples)
                for (i in 0 until numSamples) {
                    val t = i.toDouble() / sampleRate
                    val envelope = exp(-t * 14.0).coerceIn(0.0, 1.0)
                    var sample = 0.0
                    for (freq in frequencies) {
                        sample += sin(2.0 * PI * freq * t)
                    }
                    sample /= frequencies.size.coerceAtLeast(1)
                    pcm[i] = (sample * envelope * volume * Short.MAX_VALUE).toInt()
                        .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }
                playPcm(pcm, sampleRate)
            }
        }
    }

    private fun playArpeggio(frequencies: DoubleArray, noteMs: Int, volume: Double) {
        if (!enabled) return
        scope.launch {
            runCatching {
                val sampleRate = 22050
                val noteSamples = (sampleRate * noteMs) / 1000
                val tailSamples = (sampleRate * 260) / 1000
                val totalSamples = noteSamples * frequencies.size + tailSamples
                val pcm = ShortArray(totalSamples)
                frequencies.forEachIndexed { idx, freq ->
                    val start = idx * noteSamples
                    val length = noteSamples + tailSamples
                    for (j in 0 until length) {
                        val pos = start + j
                        if (pos >= totalSamples) break
                        val t = j.toDouble() / sampleRate
                        val attack = (t / 0.01).coerceIn(0.0, 1.0)
                        val decay = exp(-t * 8.5)
                        val value = sin(2.0 * PI * freq * t) * attack * decay * volume * 0.65
                        val mixed = pcm[pos] + (value * Short.MAX_VALUE).toInt()
                        pcm[pos] = mixed.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                    }
                }
                playPcm(pcm, sampleRate)
            }
        }
    }

    private fun playPcm(pcm: ShortArray, sampleRate: Int) {
        val byteBufferSize = pcm.size * 2
        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(byteBufferSize)

        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(minBuf)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        track.write(pcm, 0, pcm.size)
        track.play()
        val sleepMs = ((pcm.size.toLong() * 1000L) / sampleRate) + 40L
        Thread.sleep(sleepMs)
        track.stop()
        track.release()
    }
}
