package com.android.finance.vault.drive

import android.content.Context
import android.database.Cursor
import android.net.Uri
import android.provider.OpenableColumns
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

data class VaultUploadSource(
    val cacheFile: File,
    val displayName: String,
    val mimeType: String,
    val size: Long,
)

@Singleton
class ContentUriFileSource @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    fun copyToCache(uri: Uri): VaultUploadSource {
        val resolver = context.contentResolver
        val displayName = resolver.query(uri, null, null, null, null).use { cursor ->
            cursor?.readString(OpenableColumns.DISPLAY_NAME)
        } ?: uri.lastPathSegment?.substringAfterLast("/") ?: "vault_file_${System.currentTimeMillis()}"
        val mimeType = resolver.getType(uri) ?: inferMimeType(displayName)
        val cacheFile = File(context.cacheDir, "vault_uploads/${System.currentTimeMillis()}_$displayName")
        cacheFile.parentFile?.mkdirs()
        resolver.openInputStream(uri)?.use { input ->
            cacheFile.outputStream().use { output -> input.copyTo(output) }
        } ?: throw IllegalStateException("Cannot read selected file.")

        val size = resolver.query(uri, null, null, null, null).use { cursor ->
            cursor?.readLong(OpenableColumns.SIZE)
        } ?: cacheFile.length()
        return VaultUploadSource(cacheFile, displayName, mimeType, size)
    }

    private fun Cursor.readString(column: String): String? {
        return if (moveToFirst()) {
            val index = getColumnIndex(column)
            if (index >= 0 && !isNull(index)) getString(index) else null
        } else {
            null
        }
    }

    private fun Cursor.readLong(column: String): Long? {
        return if (moveToFirst()) {
            val index = getColumnIndex(column)
            if (index >= 0 && !isNull(index)) getLong(index) else null
        } else {
            null
        }
    }

    private fun inferMimeType(name: String): String {
        return when (name.substringAfterLast(".", "").lowercase()) {
            "pdf" -> "application/pdf"
            "jpg", "jpeg" -> "image/jpeg"
            "png" -> "image/png"
            "webp" -> "image/webp"
            "mp4" -> "video/mp4"
            "mov" -> "video/quicktime"
            "doc" -> "application/msword"
            "docx" -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
            "xls" -> "application/vnd.ms-excel"
            "xlsx" -> "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
            "ppt" -> "application/vnd.ms-powerpoint"
            "pptx" -> "application/vnd.openxmlformats-officedocument.presentationml.presentation"
            else -> "application/octet-stream"
        }
    }
}
