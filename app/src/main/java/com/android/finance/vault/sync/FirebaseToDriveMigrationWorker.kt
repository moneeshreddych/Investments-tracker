package com.android.finance.vault.sync

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.android.finance.money.data.AppDatabase
import com.android.finance.vault.auth.GoogleDriveAuthManager
import com.android.finance.vault.data.FirestoreVaultDataSource
import com.android.finance.vault.data.toEntity
import com.android.finance.vault.drive.DriveServiceFactory
import com.android.finance.vault.drive.GoogleDriveVaultApi
import com.android.finance.vault.drive.VaultUploadSource
import com.android.finance.vault.model.SAFE_VAULT_FOLDER_NAME
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.tasks.await
import java.io.File
import java.util.UUID

class FirebaseToDriveMigrationWorker(
    appContext: Context,
    workerParams: WorkerParameters,
) : CoroutineWorker(appContext, workerParams) {
    override suspend fun doWork(): Result {
        return try {
            val authManager = GoogleDriveAuthManager(applicationContext)
            val account = authManager.requireAccount()
            val uid = authManager.currentFirebaseUid() ?: throw IllegalStateException("Missing signed-in Firebase user.")
            val service = DriveServiceFactory(applicationContext).create(account)
            val driveApi = GoogleDriveVaultApi()
            val firestore = FirestoreVaultDataSource()
            val folderId = driveApi.findOrCreateSafeVaultFolder(service)
            val legacyDocuments = firestore.legacyRootDocuments()
            val dao = AppDatabase.getDatabase(applicationContext).vaultFileDao()

            legacyDocuments.forEachIndexed { index, legacy ->
                setProgressAsync(androidx.work.Data.Builder().putInt(KEY_PROGRESS, index).build())
                if (legacy.legacyFirebasePath.isNullOrBlank()) return@forEachIndexed
                val tempFile = File(applicationContext.cacheDir, "vault_migration/${UUID.randomUUID()}_${legacy.fileName}")
                tempFile.parentFile?.mkdirs()
                val storageRef = FirebaseStorage.getInstance().getReferenceFromUrl(legacy.legacyFirebasePath)
                storageRef.getFile(tempFile).await()

                val source = VaultUploadSource(
                    cacheFile = tempFile,
                    displayName = legacy.fileName,
                    mimeType = legacy.mimeType,
                    size = if (legacy.fileSize > 0) legacy.fileSize else tempFile.length(),
                )
                val uploaded = driveApi.uploadResumable(service, folderId, source)
                val migrated = legacy.copy(
                    id = UUID.randomUUID().toString(),
                    driveFileId = uploaded.driveFileId,
                    driveLink = uploaded.driveLink,
                    thumbnailUrl = uploaded.thumbnailUrl,
                    fileSize = uploaded.size,
                    folderName = SAFE_VAULT_FOLDER_NAME,
                    legacyFirebasePath = null,
                )
                firestore.upsert(uid, migrated)
                dao.upsert(migrated.toEntity())
                firestore.markLegacyMigrated(legacy.id, migrated.id)
                runCatching { storageRef.delete().await() }
                tempFile.delete()
            }
            Result.success()
        } catch (error: Exception) {
            if (runAttemptCount < 3) Result.retry() else Result.failure()
        }
    }

    companion object {
        const val TAG = "safe_vault_firebase_to_drive_migration"
        const val UNIQUE_NAME = "safe_vault_firebase_to_drive_migration"
        const val KEY_PROGRESS = "migration_progress"
    }
}
