package com.bermuda.app.core.util

import android.content.Context
import android.net.Uri
import com.bermuda.app.core.model.BackupPayload
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class BackupManager(private val context: Context) {

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    suspend fun writeBackupToUri(uri: Uri, payload: BackupPayload): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val serialized = json.encodeToString(payload)
                context.contentResolver.openOutputStream(uri)?.use { stream ->
                    stream.write(serialized.toByteArray(Charsets.UTF_8))
                    stream.flush()
                } ?: error("Could not open destination file for backup.")
            }
        }

    suspend fun readBackupFromUri(uri: Uri): Result<BackupPayload> =
        withContext(Dispatchers.IO) {
            runCatching {
                val content = context.contentResolver.openInputStream(uri)?.use { stream ->
                    stream.bufferedReader(Charsets.UTF_8).readText()
                } ?: error("Could not read selected backup file.")
                json.decodeFromString<BackupPayload>(content)
            }
        }
}
