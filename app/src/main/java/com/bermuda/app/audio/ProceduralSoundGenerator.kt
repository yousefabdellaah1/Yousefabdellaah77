package com.bermuda.app.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/**
 * Generates seamless, gapless offline ambient nature audio loops using Android AudioTrack PCM.
 * This guarantees every built-in sound profile works immediately offline with zero broken links
 * and minimal APK footprint, while user-imported MP3/WAV/M4A/OGG files play through Media3 ExoPlayer.
 */
class ProceduralSoundTrack(
    val soundId: String,
    private val profile: String
) {
    private val sampleRate = 22050
    private val bufferSize = sampleRate * 4 // 4-second seamless loop buffer
    private var audioTrack: AudioTrack? = null
    private var workerThread: Thread? = null
    private val isRunning = AtomicBoolean(false)

    @Volatile
    private var volume: Float = 0.6f

    @Volatile
    private var isMuted: Boolean = false

    fun setVolume(newVolume: Float) {
        volume = newVolume.coerceIn(0f, 1f)
        applyGain()
    }

    fun setMuted(muted: Boolean) {
        isMuted = muted
        applyGain()
    }

    private fun applyGain() {
        val gain = if (isMuted) 0f else volume
        runCatching { audioTrack?.setVolume(gain) }
    }

    fun start() {
        if (isRunning.getAndSet(true)) return
        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(4096)

        val pcm = generateProfileLoop(profile, bufferSize, sampleRate)

        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setTransferMode(AudioTrack.MODE_STREAM)
            .setBufferSizeInBytes(minBuf * 2)
            .build()

        audioTrack = track
        applyGain()
        track.play()

        workerThread = Thread({
            var offset = 0
            val chunkSize = 2048
            while (isRunning.get()) {
                val toWrite = minOf(chunkSize, pcm.size - offset)
                val written = runCatching { track.write(pcm, offset, toWrite) }.getOrDefault(-1)
                if (written < 0) break
                offset = (offset + toWrite) % pcm.size
            }
        }, "bermuda-synth-$soundId").apply {
            isDaemon = true
            start()
        }
    }

    fun stop() {
        if (!isRunning.getAndSet(false)) return
        runCatching { workerThread?.interrupt() }
        workerThread = null
        runCatching {
            audioTrack?.pause()
            audioTrack?.flush()
            audioTrack?.stop()
            audioTrack?.release()
        }
        audioTrack = null
    }

    companion object {
        private fun generateProfileLoop(profile: String, length: Int, sr: Int): ShortArray {
            val out = ShortArray(length)
            val rnd = Random(profile.hashCode())
            var b0 = 0.0
            var b1 = 0.0
            var b2 = 0.0
            var last = 0.0

            val floats = DoubleArray(length)
            for (i in 0 until length) {
                val white = rnd.nextDouble(-1.0, 1.0)
                val t = i.toDouble() / sr
                val phase = (i.toDouble() / length) * 2.0 * PI

                // Pink-noise approximation for organic nature base
                b0 = 0.997 * b0 + white * 0.029
                b1 = 0.985 * b1 + white * 0.032
                b2 = 0.950 * b2 + white * 0.048
                val pink = (b0 + b1 + b2 + white * 0.08) * 1.4

                // Smooth brown noise for water/wind/thunder rumble
                last = (last + 0.025 * white) / 1.025
                val brown = last * 3.2

                val sample = when (profile) {
                    "RAIN_LIGHT" -> pink * 0.28 + white * 0.06
                    "RAIN_HEAVY" -> pink * 0.48 + white * 0.14 + brown * 0.12
                    "RAIN_WINDOW" -> pink * 0.34 + (if (rnd.nextDouble() > 0.997) white * 0.45 else 0.0)
                    "RAIN_TREES" -> pink * 0.36 * (0.75 + 0.25 * sin(phase * 2))
                    "RAIN_ROOF" -> pink * 0.40 + brown * 0.22
                    "THUNDER" -> brown * (0.45 + 0.45 * sin(phase).coerceAtLeast(0.0)) + pink * 0.08
                    "OCEAN" -> brown * (0.28 + 0.55 * (0.5 + 0.5 * sin(phase))) + pink * (0.08 + 0.12 * (0.5 + 0.5 * sin(phase)))
                    "RIVER" -> brown * 0.40 + pink * 0.26
                    "WATERFALL" -> pink * 0.46 + brown * 0.32
                    "FOUNTAIN" -> pink * 0.30 + white * 0.10 * (0.7 + 0.3 * sin(phase * 4))
                    "STREAM" -> pink * 0.28 + brown * 0.20 * (0.7 + 0.3 * sin(phase * 3))
                    "DROPS" -> {
                        val dropTrigger = ((i % (sr / 2)) < 900)
                        val dropEnv = if (dropTrigger) sin(((i % (sr / 2)) / 900.0) * PI) else 0.0
                        brown * 0.08 + sin(2.0 * PI * 920.0 * t) * dropEnv * 0.26
                    }
                    "BIRDS" -> {
                        val window = (i % (sr * 2))
                        val chirp = if (window in 4000..7500) {
                            val freq = 2400.0 + 900.0 * sin(window / 320.0)
                            sin(2.0 * PI * freq * t) * sin((window - 4000) / 3500.0 * PI) * 0.16
                        } else 0.0
                        pink * 0.10 + chirp
                    }
                    "FOREST" -> pink * 0.18 + brown * 0.16 * (0.65 + 0.35 * sin(phase * 2))
                    "LEAVES" -> pink * 0.26 * (0.6 + 0.4 * sin(phase * 3))
                    "WIND" -> brown * (0.25 + 0.45 * (0.5 + 0.5 * sin(phase * 2)))
                    "GARDEN" -> pink * 0.16 + brown * 0.10
                    "MORNING" -> pink * 0.14 + (if (i % (sr * 2) in 8000..10800) sin(2.0 * PI * 2700.0 * t) * 0.09 else 0.0)
                    "NIGHT" -> brown * 0.20 + pink * 0.08
                    "CRICKETS" -> {
                        val pulse = if ((i / 1400) % 2 == 0) 1.0 else 0.0
                        pink * 0.06 + sin(2.0 * PI * 4100.0 * t) * pulse * 0.045 * (0.5 + 0.5 * sin(phase * 6))
                    }
                    "NIGHT_WIND" -> brown * (0.30 + 0.40 * (0.5 + 0.5 * sin(phase)))
                    "CAFE" -> brown * 0.32 + pink * 0.16
                    "LIBRARY" -> brown * 0.14 + pink * 0.05
                    "FIREPLACE" -> {
                        val crackle = if (rnd.nextDouble() > 0.9965) rnd.nextDouble(-0.55, 0.55) else 0.0
                        brown * 0.36 + crackle
                    }
                    "CITY_RAIN" -> brown * 0.28 + pink * 0.28 + white * 0.05
                    else -> pink * 0.25
                }
                floats[i] = sample
            }

            // Crossfade tail into head for click-free seamless looping
            val fadeSamples = minOf(2048, length / 8)
            for (i in 0 until fadeSamples) {
                val alpha = i.toDouble() / fadeSamples
                val blended = floats[length - fadeSamples + i] * (1.0 - alpha) + floats[i] * alpha
                floats[i] = blended
            }

            for (i in 0 until length) {
                out[i] = (floats[i].coerceIn(-0.92, 0.92) * Short.MAX_VALUE).toInt().toShort()
            }
            return out
        }
    }
}
