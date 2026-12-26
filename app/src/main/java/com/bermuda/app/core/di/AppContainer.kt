package com.bermuda.app.core.di

import android.content.Context
import com.bermuda.app.audio.AmbientAudioEngine
import com.bermuda.app.core.util.BackupManager
import com.bermuda.app.core.util.FileImportManager
import com.bermuda.app.data.local.BermudaDatabase
import com.bermuda.app.data.local.PreferencesManager
import com.bermuda.app.data.repository.BermudaRepository

class AppContainer(context: Context) {
    val database: BermudaDatabase = BermudaDatabase.getInstance(context)
    val preferencesManager: PreferencesManager = PreferencesManager(context)
    val repository: BermudaRepository = BermudaRepository(database, preferencesManager)
    val audioEngine: AmbientAudioEngine = AmbientAudioEngine(context.applicationContext)
    val fileImportManager: FileImportManager = FileImportManager(context.applicationContext)
    val backupManager: BackupManager = BackupManager(context.applicationContext)
}
