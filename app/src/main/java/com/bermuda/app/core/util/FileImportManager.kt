package com.bermuda.app.core.util

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import android.webkit.MimeTypeMap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

data class ImportedFileResult(
    val absolutePath: String,
    val displayName: String,
    val mimeType: String?,
    val sizeBytes: Long
)

/**
 * Copies user-selected images and audio files into BERMUDA's private internal storage
 * (`filesDir/wallpapers` and `filesDir/imported_audio`).
 *
 * This guarantees imported files remain accessible permanently after app restarts
 * and device reboots, without depending on temporary SAF URI grants.
 */
class FileImportManager(private val context: Context) {

    private val audioDir: File
        get() = File(context.filesDir, "imported_audio").apply { if (!exists()) mkdirs() }

    private val wallpaperDir: File
        get() = File(context.filesDir, "wallpapers").apply { if (!exists()) mkdirs() }

    suspend fun importAudio(uri: Uri): Result<ImportedFileResult> = withContext(Dispatchers.IO) {
        runCatching {
            val resolver = context.contentResolver
            val mimeType = resolver.getType(uri)
            val displayName = queryDisplayName(uri) ?: "Audio_${System.currentTimeMillis()}"
            val ext = MimeTypeMap.getSingleton().getExtensionFromMimeType(mimeType)
                ?: displayName.substringAfterLast('.', "mp3").takeIf { it.length in 2..5 }
                ?: "mp3"

            val destFile = File(audioDir, "aud_${UUID.randomUUID()}.$ext")
            resolver.openInputStream(uri)?.use { input ->
                FileOutputStream(destFile).use { output ->
                    input.copyTo(output, bufferSize = 16 * 1024)
                }
            } ?: error("Unable to open selected audio stream.")

            val cleanTitle = displayName.substringBeforeLast('.').ifBlank { displayName }
            ImportedFileResult(
                absolutePath = destFile.absolutePath,
                displayName = cleanTitle,
                mimeType = mimeType,
                sizeBytes = destFile.length()
            )
        }
    }

    suspend fun importWallpaper(uri: Uri): Result<ImportedFileResult> = withContext(Dispatchers.IO) {
        runCatching {
            val resolver = context.contentResolver
            val mimeType = resolver.getType(uri)
            val displayName = queryDisplayName(uri) ?: "Wallpaper_${System.currentTimeMillis()}"
            val ext = MimeTypeMap.getSingleton().getExtensionFromMimeType(mimeType)
                ?: displayName.substringAfterLast('.', "jpg").takeIf { it.length in 2..5 }
                ?: "jpg"

            val destFile = File(wallpaperDir, "wp_${UUID.randomUUID()}.$ext")
            resolver.openInputStream(uri)?.use { input ->
                FileOutputStream(destFile).use { output ->
                    input.copyTo(output, bufferSize = 16 * 1024)
                }
            } ?: error("Unable to open selected image stream.")

            val cleanTitle = displayName.substringBeforeLast('.').ifBlank { displayName }
            ImportedFileResult(
                absolutePath = destFile.absolutePath,
                displayName = cleanTitle,
                mimeType = mimeType,
                sizeBytes = destFile.length()
            )
        }
    }

    fun deleteLocalFile(path: String): Boolean {
        val file = File(path)
        return if (file.exists() && file.absolutePath.startsWith(context.filesDir.absolutePath)) {
            file.delete()
        } else {
            false
        }
    }

    private fun queryDisplayName(uri: Uri): String? {
        return runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) cursor.getString(idx) else null
                } else null
            }
        }.getOrNull()
    }
}
