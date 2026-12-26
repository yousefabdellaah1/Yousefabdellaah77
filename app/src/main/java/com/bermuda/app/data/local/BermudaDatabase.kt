package com.bermuda.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        TaskEntity::class,
        NoteEntity::class,
        SoundEntity::class,
        SoundMixEntity::class,
        WallpaperEntity::class,
        FavoriteWallpaperEntity::class,
        FocusSessionEntity::class,
        SceneEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class BermudaDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
    abstract fun noteDao(): NoteDao
    abstract fun soundDao(): SoundDao
    abstract fun soundMixDao(): SoundMixDao
    abstract fun wallpaperDao(): WallpaperDao
    abstract fun focusSessionDao(): FocusSessionDao
    abstract fun sceneDao(): SceneDao

    companion object {
        @Volatile
        private var INSTANCE: BermudaDatabase? = null

        fun getInstance(context: Context): BermudaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    BermudaDatabase::class.java,
                    "bermuda_database.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
