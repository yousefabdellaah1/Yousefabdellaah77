package com.bermuda.app.data.repository

import com.bermuda.app.core.model.AppSettings
import com.bermuda.app.core.model.BackupPayload
import com.bermuda.app.core.model.FocusBackupItem
import com.bermuda.app.core.model.MixBackupItem
import com.bermuda.app.core.model.NoteBackupItem
import com.bermuda.app.core.model.SceneBackupItem
import com.bermuda.app.core.model.TaskBackupItem
import com.bermuda.app.data.local.BermudaDatabase
import com.bermuda.app.data.local.FavoriteWallpaperEntity
import com.bermuda.app.data.local.FocusSessionEntity
import com.bermuda.app.data.local.NoteEntity
import com.bermuda.app.data.local.PreferencesManager
import com.bermuda.app.data.local.SceneEntity
import com.bermuda.app.data.local.SoundEntity
import com.bermuda.app.data.local.SoundMixEntity
import com.bermuda.app.data.local.TaskEntity
import com.bermuda.app.data.local.WallpaperEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class BermudaRepository(
    private val db: BermudaDatabase,
    private val prefs: PreferencesManager
) {
    val settings: Flow<AppSettings> = prefs.settingsFlow
    val tasks: Flow<List<TaskEntity>> = db.taskDao().observeAll()
    val notes: Flow<List<NoteEntity>> = db.noteDao().observeAll()
    val sounds: Flow<List<SoundEntity>> = db.soundDao().observeAll()
    val mixes: Flow<List<SoundMixEntity>> = db.soundMixDao().observeAll()
    val customWallpapers: Flow<List<WallpaperEntity>> = db.wallpaperDao().observeCustomWallpapers()
    val favoriteWallpaperIds: Flow<List<String>> = db.wallpaperDao().observeFavoriteIds()
    val focusSessions: Flow<List<FocusSessionEntity>> = db.focusSessionDao().observeAll()
    val scenes: Flow<List<SceneEntity>> = db.sceneDao().observeAll()

    suspend fun ensureSeedData() {
        if (db.soundDao().builtInCount() == 0) {
            db.soundDao().insertAllIgnore(BuiltInContent.sounds)
        }
        if (db.sceneDao().builtInCount() == 0) {
            db.sceneDao().insertAllIgnore(BuiltInContent.scenes)
        }
    }

    suspend fun updateSettings(transform: (AppSettings) -> AppSettings) =
        prefs.updateSettings(transform)

    // Tasks
    suspend fun saveTask(task: TaskEntity) = db.taskDao().insert(task)
    suspend fun updateTask(task: TaskEntity) = db.taskDao().update(task)
    suspend fun deleteTask(task: TaskEntity) = db.taskDao().delete(task)

    // Notes
    suspend fun saveNote(note: NoteEntity): Long = db.noteDao().insert(note)
    suspend fun updateNote(note: NoteEntity) = db.noteDao().update(note)
    suspend fun deleteNote(note: NoteEntity) = db.noteDao().delete(note)

    // Sounds
    suspend fun saveSound(sound: SoundEntity) = db.soundDao().insert(sound)
    suspend fun updateSound(sound: SoundEntity) = db.soundDao().update(sound)
    suspend fun deleteSound(sound: SoundEntity) = db.soundDao().delete(sound)

    // Sound Mixes
    suspend fun saveMix(mix: SoundMixEntity) = db.soundMixDao().insert(mix)
    suspend fun updateMix(mix: SoundMixEntity) = db.soundMixDao().update(mix)
    suspend fun deleteMix(mix: SoundMixEntity) = db.soundMixDao().delete(mix)

    // Wallpapers
    suspend fun saveCustomWallpaper(wallpaper: WallpaperEntity) = db.wallpaperDao().insert(wallpaper)
    suspend fun updateCustomWallpaper(wallpaper: WallpaperEntity) = db.wallpaperDao().update(wallpaper)
    suspend fun deleteCustomWallpaper(wallpaper: WallpaperEntity) = db.wallpaperDao().delete(wallpaper)
    suspend fun toggleWallpaperFavorite(wallpaperId: String, currentlyFavorite: Boolean) {
        if (currentlyFavorite) db.wallpaperDao().removeFavorite(wallpaperId)
        else db.wallpaperDao().addFavorite(FavoriteWallpaperEntity(wallpaperId))
    }

    // Focus sessions
    suspend fun logFocusSession(session: FocusSessionEntity) = db.focusSessionDao().insert(session)

    // Scenes
    suspend fun saveScene(scene: SceneEntity) = db.sceneDao().insert(scene)
    suspend fun updateScene(scene: SceneEntity) = db.sceneDao().update(scene)
    suspend fun deleteScene(scene: SceneEntity) = db.sceneDao().delete(scene)

    // Backup & Restore
    suspend fun buildBackupPayload(): BackupPayload {
        val currentSettings = prefs.settingsFlow.first()
        return BackupPayload(
            exportedAtMillis = System.currentTimeMillis(),
            settings = currentSettings,
            tasks = db.taskDao().getAllOnce().map {
                TaskBackupItem(it.title, it.description, it.notes, it.dueDateEpochDay, it.dueTimeMinutes, it.priority, it.isCompleted, it.reminderEnabled, it.categoryTag, it.createdAt)
            },
            notes = db.noteDao().getAllOnce().map {
                NoteBackupItem(it.title, it.content, it.category, it.isPinned, it.createdAt, it.updatedAt)
            },
            mixes = db.soundMixDao().getAllOnce().map {
                MixBackupItem(it.name, it.entriesJson, it.createdAt)
            },
            scenes = db.sceneDao().getAllOnce().filter { !it.isBuiltIn }.map {
                SceneBackupItem(it.name, it.wallpaperId, it.liveEffect, it.clockStyle, it.accentHex, it.entriesJson, it.showTasks, it.showAudioControls, it.showDate, it.showSeconds, it.dimAlpha)
            },
            focusSessions = db.focusSessionDao().getAllOnce().map {
                FocusBackupItem(it.mode, it.durationSeconds, it.completedAt, it.label)
            }
        )
    }

    suspend fun restoreFromBackup(payload: BackupPayload) {
        prefs.replaceSettings(payload.settings)
        db.taskDao().insertAll(payload.tasks.map {
            TaskEntity(title = it.title, description = it.description, notes = it.notes, dueDateEpochDay = it.dueDateEpochDay, dueTimeMinutes = it.dueTimeMinutes, priority = it.priority, isCompleted = it.isCompleted, reminderEnabled = it.reminderEnabled, categoryTag = it.categoryTag, createdAt = it.createdAt)
        })
        db.noteDao().insertAll(payload.notes.map {
            NoteEntity(title = it.title, content = it.content, category = it.category, isPinned = it.isPinned, createdAt = it.createdAt, updatedAt = it.updatedAt)
        })
        db.soundMixDao().insertAll(payload.mixes.map {
            SoundMixEntity(name = it.name, entriesJson = it.entriesJson, createdAt = it.createdAt)
        })
        db.sceneDao().insertAllIgnore(payload.scenes.map {
            SceneEntity(name = it.name, wallpaperId = it.wallpaperId, liveEffect = it.liveEffect, clockStyle = it.clockStyle, accentHex = it.accentHex, entriesJson = it.entriesJson, showTasks = it.showTasks, showAudioControls = it.showAudioControls, showDate = it.showDate, showSeconds = it.showSeconds, dimAlpha = it.dimAlpha, isBuiltIn = false)
        })
        db.focusSessionDao().insertAll(payload.focusSessions.map {
            FocusSessionEntity(mode = it.mode, durationSeconds = it.durationSeconds, completedAt = it.completedAt, label = it.label)
        })
    }
}
