package com.bermuda.app.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.net.Uri
import android.os.Handler
import android.os.Looper
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.bermuda.app.core.model.SoundTrackMixEntry
import com.bermuda.app.data.local.SoundEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

data class AudioEngineState(
    val activeEntries: List<SoundTrackMixEntry> = emptyList(),
    val isPlaying: Boolean = false,
    val sleepTimerRemainingSeconds: Int? = null
)

/**
 * Unified multi-track audio mixer engine supporting both:
 * 1. Offline built-in ambient profiles via ProceduralSoundTrack (zero network / zero missing assets)
 * 2. User-imported MP3/WAV/M4A/OGG files via Media3 ExoPlayer with REPEAT_MODE_ONE seamless looping
 */
class AmbientAudioEngine(private val context: Context) {

    private val mainHandler = Handler(Looper.getMainLooper())
    private val synthTracks = mutableMapOf<String, ProceduralSoundTrack>()
    private val exoPlayers = mutableMapOf<String, ExoPlayer>()
    private var soundCatalog: Map<String, SoundEntity> = emptyMap()

    private val _state = MutableStateFlow(AudioEngineState())
    val state: StateFlow<AudioEngineState> = _state.asStateFlow()

    private var sleepTimerRunnable: Runnable? = null

    fun updateCatalog(sounds: List<SoundEntity>) {
        soundCatalog = sounds.associateBy { it.id }
    }

    fun toggleTrack(sound: SoundEntity, defaultVolume: Float = 0.65f) {
        val current = _state.value.activeEntries.toMutableList()
        val existingIdx = current.indexOfFirst { it.soundId == sound.id }
        if (existingIdx >= 0) {
            removeTrack(sound.id)
        } else {
            val entry = SoundTrackMixEntry(soundId = sound.id, volume = defaultVolume, isMuted = false)
            current.add(entry)
            startTrackInternal(sound, entry)
            _state.value = _state.value.copy(
                activeEntries = current,
                isPlaying = true
            )
            AmbientAudioService.startOrUpdate(context, isPlaying = true, activeCount = current.size)
        }
    }

    fun setTrackVolume(soundId: String, volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        val updated = _state.value.activeEntries.map {
            if (it.soundId == soundId) it.copy(volume = clamped) else it
        }
        _state.value = _state.value.copy(activeEntries = updated)
        synthTracks[soundId]?.setVolume(clamped)
        mainHandler.post {
            exoPlayers[soundId]?.volume = if (updated.find { it.soundId == soundId }?.isMuted == true) 0f else clamped
        }
    }

    fun toggleTrackMute(soundId: String) {
        val updated = _state.value.activeEntries.map {
            if (it.soundId == soundId) it.copy(isMuted = !it.isMuted) else it
        }
        val entry = updated.find { it.soundId == soundId } ?: return
        _state.value = _state.value.copy(activeEntries = updated)
        synthTracks[soundId]?.setMuted(entry.isMuted)
        mainHandler.post {
            exoPlayers[soundId]?.volume = if (entry.isMuted) 0f else entry.volume
        }
    }

    fun removeTrack(soundId: String) {
        synthTracks.remove(soundId)?.stop()
        mainHandler.post {
            exoPlayers.remove(soundId)?.apply {
                stop()
                release()
            }
        }
        val updated = _state.value.activeEntries.filterNot { it.soundId == soundId }
        val playing = updated.isNotEmpty() && _state.value.isPlaying
        _state.value = _state.value.copy(activeEntries = updated, isPlaying = playing)
        if (updated.isEmpty()) {
            AmbientAudioService.stop(context)
        } else {
            AmbientAudioService.startOrUpdate(context, isPlaying = playing, activeCount = updated.size)
        }
    }

    fun applyMix(entries: List<SoundTrackMixEntry>) {
        stopAllInternal()
        val valid = mutableListOf<SoundTrackMixEntry>()
        entries.forEach { entry ->
            val sound = soundCatalog[entry.soundId] ?: return@forEach
            valid.add(entry)
            startTrackInternal(sound, entry)
        }
        val playing = valid.isNotEmpty()
        _state.value = _state.value.copy(activeEntries = valid, isPlaying = playing)
        if (playing) {
            AmbientAudioService.startOrUpdate(context, isPlaying = true, activeCount = valid.size)
        } else {
            AmbientAudioService.stop(context)
        }
    }

    fun togglePlayPause() {
        val current = _state.value
        if (current.activeEntries.isEmpty()) return
        val newPlaying = !current.isPlaying
        if (newPlaying) {
            current.activeEntries.forEach { entry ->
                val sound = soundCatalog[entry.soundId] ?: return@forEach
                if (!synthTracks.containsKey(entry.soundId) && !exoPlayers.containsKey(entry.soundId)) {
                    startTrackInternal(sound, entry)
                }
            }
            mainHandler.post {
                exoPlayers.values.forEach { it.play() }
            }
        } else {
            synthTracks.values.forEach { it.stop() }
            synthTracks.clear()
            mainHandler.post {
                exoPlayers.values.forEach { it.pause() }
            }
        }
        _state.value = current.copy(isPlaying = newPlaying)
        AmbientAudioService.startOrUpdate(context, isPlaying = newPlaying, activeCount = current.activeEntries.size)
    }

    fun stopAll() {
        stopAllInternal()
        cancelSleepTimer()
        _state.value = AudioEngineState()
        AmbientAudioService.stop(context)
    }

    fun startSleepTimer(minutes: Int) {
        cancelSleepTimer()
        if (minutes <= 0) return
        _state.value = _state.value.copy(sleepTimerRemainingSeconds = minutes * 60)
        val tick = object : Runnable {
            override fun run() {
                val rem = (_state.value.sleepTimerRemainingSeconds ?: return) - 1
                if (rem <= 0) {
                    stopAll()
                } else {
                    _state.value = _state.value.copy(sleepTimerRemainingSeconds = rem)
                    mainHandler.postDelayed(this, 1000L)
                }
            }
        }
        sleepTimerRunnable = tick
        mainHandler.postDelayed(tick, 1000L)
    }

    fun cancelSleepTimer() {
        sleepTimerRunnable?.let { mainHandler.removeCallbacks(it) }
        sleepTimerRunnable = null
        _state.value = _state.value.copy(sleepTimerRemainingSeconds = null)
    }

    fun playCalmChime(isStartChime: Boolean) {
        Thread({
            runCatching {
                val sr = 22050
                val durationSec = 0.65
                val count = (sr * durationSec).toInt()
                val samples = ShortArray(count)
                val freq = if (isStartChime) 528.0 else 396.0
                for (i in 0 until count) {
                    val t = i.toDouble() / sr
                    val env = exp(-4.2 * t)
                    samples[i] = (sin(2.0 * PI * freq * t) * env * 0.45 * Short.MAX_VALUE).toInt().toShort()
                }
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sr)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .setBufferSizeInBytes(samples.size * 2)
                    .build()
                track.write(samples, 0, samples.size)
                track.play()
                Thread.sleep(750)
                track.stop()
                track.release()
            }
        }, "bermuda-chime").apply { isDaemon = true; start() }
    }

    private fun startTrackInternal(sound: SoundEntity, entry: SoundTrackMixEntry) {
        val localPath = sound.localFilePath
        if (sound.isCustom && !localPath.isNullOrBlank() && File(localPath).exists()) {
            mainHandler.post {
                val player = ExoPlayer.Builder(context).build().apply {
                    setMediaItem(MediaItem.fromUri(Uri.fromFile(File(localPath))))
                    repeatMode = Player.REPEAT_MODE_ONE
                    volume = if (entry.isMuted) 0f else entry.volume
                    prepare()
                    playWhenReady = true
                }
                exoPlayers[sound.id]?.release()
                exoPlayers[sound.id] = player
            }
        } else {
            val profile = sound.synthProfile ?: "RAIN_LIGHT"
            val track = ProceduralSoundTrack(sound.id, profile).apply {
                setVolume(entry.volume)
                setMuted(entry.isMuted)
                start()
            }
            synthTracks[sound.id]?.stop()
            synthTracks[sound.id] = track
        }
    }

    private fun stopAllInternal() {
        synthTracks.values.forEach { it.stop() }
        synthTracks.clear()
        mainHandler.post {
            exoPlayers.values.forEach {
                runCatching {
                    it.stop()
                    it.release()
                }
            }
            exoPlayers.clear()
        }
    }
}
