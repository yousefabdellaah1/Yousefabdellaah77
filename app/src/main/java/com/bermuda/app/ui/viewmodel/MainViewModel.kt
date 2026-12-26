package com.bermuda.app.ui.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.bermuda.app.audio.AudioEngineState
import com.bermuda.app.core.di.AppContainer
import com.bermuda.app.core.model.AppLanguage
import com.bermuda.app.core.model.AppSettings
import com.bermuda.app.core.model.ClockConfig
import com.bermuda.app.core.model.ClockStyle
import com.bermuda.app.core.model.FocusMode
import com.bermuda.app.core.model.LiveWallpaperEffect
import com.bermuda.app.core.model.SoundCategory
import com.bermuda.app.core.model.SoundTrackMixEntry
import com.bermuda.app.core.model.TaskPriority
import com.bermuda.app.core.model.WallpaperCategory
import com.bermuda.app.core.util.DateTimeUtils
import com.bermuda.app.data.local.FocusSessionEntity
import com.bermuda.app.data.local.NoteEntity
import com.bermuda.app.data.local.SceneEntity
import com.bermuda.app.data.local.SoundEntity
import com.bermuda.app.data.local.SoundMixEntity
import com.bermuda.app.data.local.TaskEntity
import com.bermuda.app.data.local.WallpaperEntity
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.UUID

data class FocusTimerUiState(
    val mode: FocusMode = FocusMode.POMODORO,
    val isRunning: Boolean = false,
    val isBreakPhase: Boolean = false,
    val currentSessionIndex: Int = 1,
    val totalSessions: Int = 4,
    val targetSeconds: Int = 25 * 60,
    val remainingOrElapsedSeconds: Int = 25 * 60,
    val label: String = "Deep Focus"
)

class MainViewModel(private val container: AppContainer) : ViewModel() {

    private val repo = container.repository
    private val audioEngine = container.audioEngine
    private val fileImporter = container.fileImportManager
    private val backupManager = container.backupManager
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    val settings: StateFlow<AppSettings> = repo.settings.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), AppSettings()
    )
    val tasks: StateFlow<List<TaskEntity>> = repo.tasks.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )
    val notes: StateFlow<List<NoteEntity>> = repo.notes.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )
    val sounds: StateFlow<List<SoundEntity>> = repo.sounds.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )
    val mixes: StateFlow<List<SoundMixEntity>> = repo.mixes.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )
    val customWallpapers: StateFlow<List<WallpaperEntity>> = repo.customWallpapers.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )
    val favoriteWallpaperIds: StateFlow<List<String>> = repo.favoriteWallpaperIds.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )
    val focusSessions: StateFlow<List<FocusSessionEntity>> = repo.focusSessions.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )
    val scenes: StateFlow<List<SceneEntity>> = repo.scenes.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )
    val audioState: StateFlow<AudioEngineState> = audioEngine.state

    private val _focusState = MutableStateFlow(FocusTimerUiState())
    val focusState: StateFlow<FocusTimerUiState> = _focusState.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages = _messages.asSharedFlow()

    private var timerJob: Job? = null
    private var autoPlayTriggered = false

    init {
        viewModelScope.launch {
            repo.ensureSeedData()
        }
        viewModelScope.launch {
            repo.sounds.collect { list ->
                audioEngine.updateCatalog(list)
                val currentSettings = repo.settings.first()
                if (!autoPlayTriggered && currentSettings.autoPlaySoundOnOpen && list.isNotEmpty()) {
                    autoPlayTriggered = true
                    val mixId = currentSettings.lastActiveMixId?.toLongOrNull()
                    if (mixId != null) {
                        val savedMix = repo.mixes.first().find { it.id == mixId }
                        if (savedMix != null) {
                            applyMix(savedMix)
                        }
                    } else {
                        list.firstOrNull { it.id == "snd_rain_light" }?.let { audioEngine.toggleTrack(it, 0.45f) }
                    }
                }
            }
        }
    }

    private fun isArabic(): Boolean = settings.value.language == AppLanguage.ARABIC
    private fun emitMessage(ar: String, en: String) {
        _messages.tryEmit(if (isArabic()) ar else en)
    }

    // Settings
    fun updateSettings(transform: (AppSettings) -> AppSettings) {
        viewModelScope.launch { repo.updateSettings(transform) }
    }

    fun updateClockConfig(transform: (ClockConfig) -> ClockConfig) {
        viewModelScope.launch {
            repo.updateSettings { it.copy(clockConfig = transform(it.clockConfig)) }
        }
    }

    // Audio & Mixer
    fun toggleSound(sound: SoundEntity) = audioEngine.toggleTrack(sound)
    fun setTrackVolume(soundId: String, volume: Float) = audioEngine.setTrackVolume(soundId, volume)
    fun toggleTrackMute(soundId: String) = audioEngine.toggleTrackMute(soundId)
    fun removeTrack(soundId: String) = audioEngine.removeTrack(soundId)
    fun togglePlayPauseAudio() = audioEngine.togglePlayPause()
    fun stopAllAudio() = audioEngine.stopAll()
    fun startSleepTimer(minutes: Int) {
        audioEngine.startSleepTimer(minutes)
        emitMessage("تم ضبط مؤقت إيقاف الصوت: $minutes دقيقة", "Sleep timer set for $minutes min")
    }
    fun cancelSleepTimer() = audioEngine.cancelSleepTimer()

    fun saveCurrentMix(name: String) {
        val entries = audioState.value.activeEntries
        if (entries.isEmpty()) {
            emitMessage("أضف صوتًا واحدًا على الأقل لحفظ الخلطة", "Add at least one sound to save a mix")
            return
        }
        viewModelScope.launch {
            val id = repo.saveMix(
                SoundMixEntity(name = name.trim().ifBlank { "My Mix" }, entriesJson = json.encodeToString(entries))
            )
            repo.updateSettings { it.copy(lastActiveMixId = id.toString()) }
            emitMessage("تم حفظ الخلطة بنجاح", "Mix saved")
        }
    }

    fun applyMix(mix: SoundMixEntity) {
        val entries = runCatching { json.decodeFromString<List<SoundTrackMixEntry>>(mix.entriesJson) }
            .getOrDefault(emptyList())
        audioEngine.applyMix(entries)
        viewModelScope.launch {
            repo.updateSettings { it.copy(lastActiveMixId = mix.id.toString()) }
        }
    }

    fun renameMix(mix: SoundMixEntity, newName: String) {
        viewModelScope.launch { repo.updateMix(mix.copy(name = newName.trim().ifBlank { mix.name })) }
    }

    fun deleteMix(mix: SoundMixEntity) {
        viewModelScope.launch { repo.deleteMix(mix) }
    }

    fun importAudioFile(uri: Uri) {
        viewModelScope.launch {
            val result = fileImporter.importAudio(uri)
            result.onSuccess { imported ->
                val sound = SoundEntity(
                    id = "custom_snd_${UUID.randomUUID()}",
                    nameAr = imported.displayName,
                    nameEn = imported.displayName,
                    category = SoundCategory.IMPORTED.name,
                    isCustom = true,
                    localFilePath = imported.absolutePath
                )
                repo.saveSound(sound)
                emitMessage("تم استيراد الصوت وحفظه محليًا: ${imported.displayName}", "Imported locally: ${imported.displayName}")
            }.onFailure {
                emitMessage("تعذر استيراد ملف الصوت", "Could not import audio file")
            }
        }
    }

    fun updateSound(sound: SoundEntity) {
        viewModelScope.launch { repo.updateSound(sound) }
    }

    fun deleteCustomSound(sound: SoundEntity) {
        if (!sound.isCustom) return
        viewModelScope.launch {
            audioEngine.removeTrack(sound.id)
            sound.localFilePath?.let { fileImporter.deleteLocalFile(it) }
            repo.deleteSound(sound)
            emitMessage("تم حذف الصوت", "Audio removed")
        }
    }

    // Wallpapers
    fun importWallpaper(uri: Uri) {
        viewModelScope.launch {
            val result = fileImporter.importWallpaper(uri)
            result.onSuccess { imported ->
                val wp = WallpaperEntity(
                    id = "custom_wp_${UUID.randomUUID()}",
                    title = imported.displayName,
                    category = WallpaperCategory.IMPORTED.name,
                    localFilePath = imported.absolutePath
                )
                repo.saveCustomWallpaper(wp)
                repo.updateSettings { it.copy(activeWallpaperId = wp.id) }
                emitMessage("تمت إضافة الخلفية وحفظها محليًا", "Wallpaper saved locally")
            }.onFailure {
                emitMessage("تعذر استيراد الصورة", "Could not import image")
            }
        }
    }

    fun selectWallpaper(wallpaperId: String, suggestedEffect: LiveWallpaperEffect? = null) {
        viewModelScope.launch {
            repo.updateSettings {
                it.copy(
                    activeWallpaperId = wallpaperId,
                    liveEffect = suggestedEffect ?: it.liveEffect
                )
            }
        }
    }

    fun toggleWallpaperFavorite(wallpaperId: String) {
        viewModelScope.launch {
            val isFav = favoriteWallpaperIds.value.contains(wallpaperId)
            repo.toggleWallpaperFavorite(wallpaperId, isFav)
        }
    }

    fun deleteCustomWallpaper(wp: WallpaperEntity) {
        viewModelScope.launch {
            fileImporter.deleteLocalFile(wp.localFilePath)
            repo.deleteCustomWallpaper(wp)
            if (settings.value.activeWallpaperId == wp.id) {
                repo.updateSettings { it.copy(activeWallpaperId = "wp_forest_mist") }
            }
            emitMessage("تم حذف الخلفية", "Wallpaper deleted")
        }
    }

    // Tasks
    fun addTask(
        title: String,
        description: String,
        notes: String,
        dueDateEpochDay: Long,
        dueTimeMinutes: Int?,
        priority: TaskPriority,
        reminderEnabled: Boolean,
        categoryTag: String
    ) {
        if (title.isBlank()) return
        viewModelScope.launch {
            repo.saveTask(
                TaskEntity(
                    title = title.trim(),
                    description = description.trim(),
                    notes = notes.trim(),
                    dueDateEpochDay = dueDateEpochDay,
                    dueTimeMinutes = dueTimeMinutes,
                    priority = priority.name,
                    reminderEnabled = reminderEnabled,
                    categoryTag = categoryTag.trim().ifBlank { "General" }
                )
            )
            emitMessage("تمت إضافة المهمة", "Task added")
        }
    }

    fun updateTask(task: TaskEntity) {
        viewModelScope.launch { repo.updateTask(task) }
    }

    fun toggleTaskComplete(task: TaskEntity) {
        viewModelScope.launch { repo.updateTask(task.copy(isCompleted = !task.isCompleted)) }
    }

    fun deleteTask(task: TaskEntity) {
        viewModelScope.launch { repo.deleteTask(task) }
    }

    // Notes
    fun saveNote(existing: NoteEntity?, title: String, content: String, category: String, isPinned: Boolean) {
        if (title.isBlank() && content.isBlank()) return
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            if (existing == null) {
                repo.saveNote(
                    NoteEntity(
                        title = title.trim().ifBlank { if (isArabic()) "ملاحظة جديدة" else "Untitled Note" },
                        content = content,
                        category = category.ifBlank { "Personal" },
                        isPinned = isPinned,
                        createdAt = now,
                        updatedAt = now
                    )
                )
            } else {
                repo.updateNote(
                    existing.copy(
                        title = title.trim().ifBlank { existing.title },
                        content = content,
                        category = category.ifBlank { existing.category },
                        isPinned = isPinned,
                        updatedAt = now
                    )
                )
            }
        }
    }

    fun toggleNotePin(note: NoteEntity) {
        viewModelScope.launch { repo.updateNote(note.copy(isPinned = !note.isPinned, updatedAt = System.currentTimeMillis())) }
    }

    fun deleteNote(note: NoteEntity) {
        viewModelScope.launch { repo.deleteNote(note) }
    }

    // Focus Timer
    fun setFocusMode(mode: FocusMode) {
        timerJob?.cancel()
        val s = settings.value
        val target = when (mode) {
            FocusMode.POMODORO -> s.focusWorkMinutes * 60
            FocusMode.COUNTDOWN -> s.focusWorkMinutes * 60
            FocusMode.STOPWATCH -> 0
        }
        _focusState.value = FocusTimerUiState(
            mode = mode,
            isRunning = false,
            isBreakPhase = false,
            currentSessionIndex = 1,
            totalSessions = s.focusTotalSessions,
            targetSeconds = if (mode == FocusMode.STOPWATCH) 0 else target,
            remainingOrElapsedSeconds = target
        )
    }

    fun configurePomodoro(workMinutes: Int, breakMinutes: Int, sessions: Int) {
        updateSettings {
            it.copy(
                focusWorkMinutes = workMinutes.coerceIn(1, 180),
                focusBreakMinutes = breakMinutes.coerceIn(1, 60),
                focusTotalSessions = sessions.coerceIn(1, 12)
            )
        }
        if (!_focusState.value.isRunning) {
            val target = workMinutes.coerceIn(1, 180) * 60
            _focusState.value = _focusState.value.copy(
                targetSeconds = target,
                remainingOrElapsedSeconds = target,
                totalSessions = sessions.coerceIn(1, 12),
                isBreakPhase = false,
                currentSessionIndex = 1
            )
        }
    }

    fun startPauseFocusTimer() {
        val current = _focusState.value
        if (current.isRunning) {
            timerJob?.cancel()
            _focusState.value = current.copy(isRunning = false)
            return
        }

        if (settings.value.focusChimeEnabled) audioEngine.playCalmChime(isStartChime = true)
        _focusState.value = current.copy(isRunning = true)
        timerJob = viewModelScope.launch {
            while (_focusState.value.isRunning) {
                delay(1000L)
                val st = _focusState.value
                if (st.mode == FocusMode.STOPWATCH) {
                    _focusState.value = st.copy(remainingOrElapsedSeconds = st.remainingOrElapsedSeconds + 1)
                } else {
                    val next = st.remainingOrElapsedSeconds - 1
                    if (next <= 0) {
                        onCountdownFinished(st)
                    } else {
                        _focusState.value = st.copy(remainingOrElapsedSeconds = next)
                    }
                }
            }
        }
    }

    fun resetFocusTimer() {
        timerJob?.cancel()
        val st = _focusState.value
        if (st.mode == FocusMode.STOPWATCH && st.remainingOrElapsedSeconds >= 60) {
            viewModelScope.launch {
                repo.logFocusSession(
                    FocusSessionEntity(
                        mode = FocusMode.STOPWATCH.name,
                        durationSeconds = st.remainingOrElapsedSeconds,
                        label = st.label
                    )
                )
            }
            emitMessage("تم حفظ جلسة التركيز", "Focus session saved")
        }
        setFocusMode(st.mode)
    }

    private suspend fun onCountdownFinished(st: FocusTimerUiState) {
        if (settings.value.focusChimeEnabled) audioEngine.playCalmChime(isStartChime = false)
        if (!st.isBreakPhase) {
            repo.logFocusSession(
                FocusSessionEntity(
                    mode = st.mode.name,
                    durationSeconds = st.targetSeconds,
                    label = st.label
                )
            )
            emitMessage("اكتملت جلسة التركيز!", "Focus session complete!")
        }

        if (st.mode == FocusMode.POMODORO) {
            if (!st.isBreakPhase) {
                val breakSec = settings.value.focusBreakMinutes * 60
                _focusState.value = st.copy(
                    isRunning = false,
                    isBreakPhase = true,
                    targetSeconds = breakSec,
                    remainingOrElapsedSeconds = breakSec
                )
            } else {
                val nextIdx = (st.currentSessionIndex + 1).coerceAtMost(st.totalSessions)
                val workSec = settings.value.focusWorkMinutes * 60
                _focusState.value = st.copy(
                    isRunning = false,
                    isBreakPhase = false,
                    currentSessionIndex = nextIdx,
                    targetSeconds = workSec,
                    remainingOrElapsedSeconds = workSec
                )
            }
        } else {
            _focusState.value = st.copy(isRunning = false, remainingOrElapsedSeconds = st.targetSeconds)
        }
    }

    // Scenes
    fun applyScene(scene: SceneEntity) {
        val style = runCatching { ClockStyle.valueOf(scene.clockStyle) }.getOrDefault(ClockStyle.MODERN)
        val effect = runCatching { LiveWallpaperEffect.valueOf(scene.liveEffect) }.getOrDefault(LiveWallpaperEffect.NONE)
        val entries = runCatching { json.decodeFromString<List<SoundTrackMixEntry>>(scene.entriesJson) }.getOrDefault(emptyList())

        viewModelScope.launch {
            repo.updateSettings { s ->
                s.copy(
                    activeWallpaperId = scene.wallpaperId,
                    liveEffect = effect,
                    customAccentHex = scene.accentHex,
                    wallpaperDimAlpha = scene.dimAlpha,
                    showHomeTasks = scene.showTasks,
                    showHomeAudioControls = scene.showAudioControls,
                    clockConfig = s.clockConfig.copy(
                        style = style,
                        showDate = scene.showDate,
                        showSeconds = scene.showSeconds
                    )
                )
            }
            if (entries.isNotEmpty()) {
                audioEngine.applyMix(entries)
            }
            emitMessage("تم تطبيق المشهد: ${scene.name}", "Scene applied: ${scene.name}")
        }
    }

    fun saveCurrentAsScene(name: String) {
        val s = settings.value
        val entries = audioState.value.activeEntries
        viewModelScope.launch {
            repo.saveScene(
                SceneEntity(
                    name = name.trim().ifBlank { "My Scene" },
                    wallpaperId = s.activeWallpaperId,
                    liveEffect = s.liveEffect.name,
                    clockStyle = s.clockConfig.style.name,
                    accentHex = s.customAccentHex ?: s.accentPreset.hex,
                    entriesJson = json.encodeToString(entries),
                    showTasks = s.showHomeTasks,
                    showAudioControls = s.showHomeAudioControls,
                    showDate = s.clockConfig.showDate,
                    showSeconds = s.clockConfig.showSeconds,
                    dimAlpha = s.wallpaperDimAlpha,
                    isBuiltIn = false
                )
            )
            emitMessage("تم حفظ المشهد بنجاح", "Scene saved")
        }
    }

    fun deleteScene(scene: SceneEntity) {
        if (scene.isBuiltIn) return
        viewModelScope.launch { repo.deleteScene(scene) }
    }

    // Backup & Restore
    fun exportBackup(uri: Uri) {
        viewModelScope.launch {
            val payload = repo.buildBackupPayload()
            backupManager.writeBackupToUri(uri, payload)
                .onSuccess { emitMessage("تم تصدير النسخة الاحتياطية بنجاح", "Backup exported successfully") }
                .onFailure { emitMessage("فشل تصدير النسخة الاحتياطية", "Failed to export backup") }
        }
    }

    fun restoreBackup(uri: Uri) {
        viewModelScope.launch {
            backupManager.readBackupFromUri(uri)
                .onSuccess { payload ->
                    repo.restoreFromBackup(payload)
                    emitMessage("تمت استعادة البيانات بنجاح", "Backup restored successfully")
                }
                .onFailure { emitMessage("ملف النسخة الاحتياطية غير صالح", "Invalid backup file") }
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}

class MainViewModelFactory(private val container: AppContainer) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return MainViewModel(container) as T
    }
}
