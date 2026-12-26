package com.bermuda.app.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks ORDER BY isCompleted ASC, dueDateEpochDay ASC, createdAt DESC")
    fun observeAll(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks")
    suspend fun getAllOnce(): List<TaskEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(task: TaskEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(tasks: List<TaskEntity>)

    @Update
    suspend fun update(task: TaskEntity)

    @Delete
    suspend fun delete(task: TaskEntity)
}

@Dao
interface NoteDao {
    @Query("SELECT * FROM notes ORDER BY isPinned DESC, updatedAt DESC")
    fun observeAll(): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes")
    suspend fun getAllOnce(): List<NoteEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(note: NoteEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(notes: List<NoteEntity>)

    @Update
    suspend fun update(note: NoteEntity)

    @Delete
    suspend fun delete(note: NoteEntity)
}

@Dao
interface SoundDao {
    @Query("SELECT * FROM sounds ORDER BY isFavorite DESC, isCustom DESC, nameAr ASC")
    fun observeAll(): Flow<List<SoundEntity>>

    @Query("SELECT COUNT(*) FROM sounds WHERE isCustom = 0")
    suspend fun builtInCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(sound: SoundEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(sounds: List<SoundEntity>)

    @Update
    suspend fun update(sound: SoundEntity)

    @Delete
    suspend fun delete(sound: SoundEntity)
}

@Dao
interface SoundMixDao {
    @Query("SELECT * FROM sound_mixes ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<SoundMixEntity>>

    @Query("SELECT * FROM sound_mixes")
    suspend fun getAllOnce(): List<SoundMixEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(mix: SoundMixEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(mixes: List<SoundMixEntity>)

    @Update
    suspend fun update(mix: SoundMixEntity)

    @Delete
    suspend fun delete(mix: SoundMixEntity)
}

@Dao
interface WallpaperDao {
    @Query("SELECT * FROM custom_wallpapers ORDER BY isFavorite DESC, createdAt DESC")
    fun observeCustomWallpapers(): Flow<List<WallpaperEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(wallpaper: WallpaperEntity)

    @Update
    suspend fun update(wallpaper: WallpaperEntity)

    @Delete
    suspend fun delete(wallpaper: WallpaperEntity)

    @Query("SELECT wallpaperId FROM favorite_wallpapers")
    fun observeFavoriteIds(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addFavorite(fav: FavoriteWallpaperEntity)

    @Query("DELETE FROM favorite_wallpapers WHERE wallpaperId = :id")
    suspend fun removeFavorite(id: String)
}

@Dao
interface FocusSessionDao {
    @Query("SELECT * FROM focus_sessions ORDER BY completedAt DESC")
    fun observeAll(): Flow<List<FocusSessionEntity>>

    @Query("SELECT * FROM focus_sessions")
    suspend fun getAllOnce(): List<FocusSessionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(session: FocusSessionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(sessions: List<FocusSessionEntity>)

    @Delete
    suspend fun delete(session: FocusSessionEntity)
}

@Dao
interface SceneDao {
    @Query("SELECT * FROM scenes ORDER BY isBuiltIn DESC, id ASC")
    fun observeAll(): Flow<List<SceneEntity>>

    @Query("SELECT * FROM scenes")
    suspend fun getAllOnce(): List<SceneEntity>

    @Query("SELECT COUNT(*) FROM scenes WHERE isBuiltIn = 1")
    suspend fun builtInCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(scene: SceneEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(scenes: List<SceneEntity>)

    @Update
    suspend fun update(scene: SceneEntity)

    @Delete
    suspend fun delete(scene: SceneEntity)
}
