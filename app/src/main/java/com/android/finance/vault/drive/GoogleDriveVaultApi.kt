package com.android.finance.vault.drive

import com.android.finance.vault.model.SAFE_VAULT_FOLDER_NAME
import com.google.api.client.googleapis.media.MediaHttpUploader
import com.google.api.client.http.FileContent
import com.google.api.services.drive.Drive
import com.google.api.services.drive.model.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.OutputStream
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.min

data class DriveUploadResult(
    val driveFileId: String,
    val driveLink: String,
    val thumbnailUrl: String?,
    val size: Long,
)

@Singleton
class GoogleDriveVaultApi @Inject constructor() {
    suspend fun findOrCreateSafeVaultFolder(service: Drive): String = withContext(Dispatchers.IO) {
        val query = "mimeType = 'application/vnd.google-apps.folder' and " +
            "name = '${SAFE_VAULT_FOLDER_NAME.escapeDriveQuery()}' and trashed = false and 'root' in parents"
        val existing = service.files().list()
            .setQ(query)
            .setSpaces("drive")
            .setFields("files(id,name)")
            .setPageSize(1)
            .execute()
            .files
            .firstOrNull()

        existing?.id ?: service.files().create(
            File()
                .setName(SAFE_VAULT_FOLDER_NAME)
                .setMimeType("application/vnd.google-apps.folder")
                .setParents(listOf("root")),
        )
            .setFields("id")
            .execute()
            .id
    }

    suspend fun uploadResumable(
        service: Drive,
        folderId: String,
        source: VaultUploadSource,
        onProgress: (Int) -> Unit = {},
    ): DriveUploadResult = withContext(Dispatchers.IO) {
        retryDriveCall {
            val metadata = File()
                .setName(source.displayName)
                .setMimeType(source.mimeType)
                .setParents(listOf(folderId))
            val mediaContent = FileContent(source.mimeType, source.cacheFile)
            val request = service.files().create(metadata, mediaContent)
                .setFields("id,webViewLink,thumbnailLink,size")
            request.mediaHttpUploader.apply {
                isDirectUploadEnabled = false
                chunkSize = MediaHttpUploader.MINIMUM_CHUNK_SIZE * 4
                setProgressListener { uploader ->
                    val percent = when (uploader.uploadState) {
                        MediaHttpUploader.UploadState.MEDIA_IN_PROGRESS ->
                            (uploader.progress * 100).toInt().coerceIn(0, 99)
                        MediaHttpUploader.UploadState.MEDIA_COMPLETE -> 100
                        else -> 0
                    }
                    onProgress(percent)
                }
            }
            val uploaded = request.execute()
            DriveUploadResult(
                driveFileId = uploaded.id,
                driveLink = uploaded.webViewLink ?: "https://drive.google.com/file/d/${uploaded.id}/view",
                thumbnailUrl = uploaded.thumbnailLink,
                size = uploaded.size?.toLong() ?: source.size,
            )
        }
    }

    suspend fun downloadTo(service: Drive, driveFileId: String, outputStream: OutputStream) {
        withContext(Dispatchers.IO) {
            retryDriveCall {
                service.files().get(driveFileId).executeMediaAndDownloadTo(outputStream)
            }
        }
    }

    suspend fun trashFile(service: Drive, driveFileId: String) {
        withContext(Dispatchers.IO) {
            retryDriveCall {
                service.files().update(driveFileId, File().setTrashed(true))
                    .setFields("id,trashed")
                    .execute()
            }
        }
    }

    private suspend fun <T> retryDriveCall(block: suspend () -> T): T {
        var lastError: Throwable? = null
        repeat(4) { attempt ->
            try {
                return block()
            } catch (error: Throwable) {
                lastError = error
                delay(min(8_000L, 1_000L * (attempt + 1) * (attempt + 1)))
            }
        }
        throw lastError ?: IllegalStateException("Drive request failed.")
    }

    private fun String.escapeDriveQuery(): String = replace("\\", "\\\\").replace("'", "\\'")
}
