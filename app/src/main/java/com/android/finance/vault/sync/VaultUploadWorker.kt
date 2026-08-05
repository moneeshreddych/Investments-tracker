package com.android.finance.vault.sync

import android.content.Context
import android.net.Uri
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.WorkerParameters
import com.android.finance.money.data.AppDatabase
import com.android.finance.vault.auth.GoogleDriveAuthManager
import com.android.finance.vault.data.FirestoreVaultDataSource
import com.android.finance.vault.data.toEntity
import com.android.finance.vault.drive.ContentUriFileSource
import com.android.finance.vault.drive.DriveServiceFactory
import com.android.finance.vault.drive.GoogleDriveVaultApi
import com.android.finance.vault.model.DocumentCategory
import com.android.finance.vault.model.SAFE_VAULT_FOLDER_NAME
import com.android.finance.vault.model.VaultDocument
import java.util.UUID

class VaultUploadWorker(
    appContext: Context,
    workerParams: WorkerParameters,
) : CoroutineWorker(appContext, workerParams) {
    override suspend fun doWork(): Result {
        return try {
            val uri = Uri.parse(inputData.getString(KEY_URI) ?: return Result.failure())
            val category = runCatching {
                DocumentCategory.valueOf(inputData.getString(KEY_CATEGORY) ?: DocumentCategory.OTHER.name)
            }.getOrDefault(DocumentCategory.OTHER)

            setProgress(progress(1))
            val authManager = GoogleDriveAuthManager(applicationContext)
            val account = authManager.requireAccount()
            val uid = authManager.currentFirebaseUid() ?: throw IllegalStateException("Missing signed-in Firebase user.")
            val service = DriveServiceFactory(applicationContext).create(account)
            val driveApi = GoogleDriveVaultApi()
            val folderId = driveApi.findOrCreateSafeVaultFolder(service)
            val source = ContentUriFileSource(applicationContext).copyToCache(uri)

            val uploaded = driveApi.uploadResumable(service, folderId, source) { percent ->
                runCatching { setProgressAsync(progress(percent)).get() }
            }
            val document = VaultDocument(
                id = UUID.randomUUID().toString(),
                driveFileId = uploaded.driveFileId,
                title = source.displayName,
                fileName = source.displayName,
                mimeType = source.mimeType,
                uploadedAt = System.currentTimeMillis(),
                driveLink = uploaded.driveLink,
                fileSize = uploaded.size,
                folderName = SAFE_VAULT_FOLDER_NAME,
                thumbnailUrl = uploaded.thumbnailUrl,
                starred = false,
                encrypted = false,
                category = category,
            )

            FirestoreVaultDataSource().upsert(uid, document)
            AppDatabase.getDatabase(applicationContext).vaultFileDao().upsert(document.toEntity())
            source.cacheFile.delete()
            setProgress(progress(100))
            Result.success()
        } catch (error: Exception) {
            if (runAttemptCount < 3) Result.retry() else Result.failure(
                Data.Builder().putString(KEY_ERROR, error.message).build(),
            )
        }
    }

    private fun progress(percent: Int): Data {
        return Data.Builder().putInt(KEY_PROGRESS, percent.coerceIn(0, 100)).build()
    }

    companion object {
        const val TAG = "safe_vault_upload"
        const val KEY_URI = "uri"
        const val KEY_CATEGORY = "category"
        const val KEY_PROGRESS = "progress"
        const val KEY_ERROR = "error"
    }
}
