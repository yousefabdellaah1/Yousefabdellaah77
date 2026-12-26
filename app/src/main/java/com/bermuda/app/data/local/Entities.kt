package com.bermuda.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String = "",
    val notes: String = "",
    val dueDateEpochDay: Long,
    val dueTimeMinutes: Int? = null,
    val priority: String = "MEDIUM",
    val isCompleted: Boolean = false,
    val reminderEnabled: Boolean = false,
    val categoryTag: String = "General",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val content: String,
    val category: String = "Personal",
    val isPinned: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "sounds")
data class SoundEntity(
    @PrimaryKey val id: String,
    val nameAr: String,
    val nameEn: String,
    val category: String,
    val isCustom: Boolean = false,
    val localFilePath: String? = null,
    val synthProfile: String? = null,
    val isFavorite: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "sound_mixes")
data class SoundMixEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val entriesJson: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "custom_wallpapers")
data class WallpaperEntity(
    @PrimaryKey val id: String,
    val title: String,
    val category: String,
    val localFilePath: String,
    val isFavorite: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "favorite_wallpapers")
data class FavoriteWallpaperEntity(
    @PrimaryKey val wallpaperId: String
)

@Entity(tableName = "focus_sessions")
data class FocusSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val mode: String,
    val durationSeconds: Int,
    val completedAt: Long = System.currentTimeMillis(),
    val label: String = "Focus"
)

@Entity(tableName = "scenes")
data class SceneEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val wallpaperId: String,
    val liveEffect: String,
    val clockStyle: String,
    val accentHex: Long,
    val entriesJson: String,
    val showTasks: Boolean = true,
    val showAudioControls: Boolean = true,
    val showDate: Boolean = true,
    val showSeconds: Boolean = true,
    val dimAlpha: Float = 0.35f,
    val isBuiltIn: Boolean = false
)
