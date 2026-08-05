package com.android.finance.vault.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.work.Constraints
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import com.android.finance.money.data.AppDatabase
import com.android.finance.vault.auth.GoogleDriveAuthManager
import com.android.finance.vault.drive.DriveServiceFactory
import com.android.finance.vault.drive.GoogleDriveVaultApi
import com.android.finance.vault.model.DocumentCategory
import com.android.finance.vault.model.VaultDocument
import com.android.finance.vault.model.VaultFileType
import com.android.finance.vault.sync.FirebaseToDriveMigrationWorker
import com.android.finance.vault.sync.VaultUploadWorker
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class VaultRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val authManager: GoogleDriveAuthManager,
    private val driveServiceFactory: DriveServiceFactory,
    private val driveApi: GoogleDriveVaultApi,
    private val firestore: FirestoreVaultDataSource,
) {
    private val dao = AppDatabase.getDatabase(context).vaultFileDao()
    private val workManager = WorkManager.getInstance(context)

    fun observeCachedFiles(): Flow<List<VaultDocument>> {
        return dao.observeAll().map { files -> files.map { it.toDomain() } }
    }

    fun observeUploadWork(): Flow<List<WorkInfo>> {
        return workManager.getWorkInfosByTagFlow(VaultUploadWorker.TAG)
    }

    suspend fun refreshFromFirestore() {
        val uid = authManager.currentFirebaseUid() ?: return
        val remote = firestore.list(uid)
        dao.upsertAll(remote.map { it.toEntity() })
    }

    suspend fun enqueueUpload(uri: Uri, category: DocumentCategory) {
        context.contentResolver.takePersistableUriPermissionSafely(uri)
        val data = Data.Builder()
            .putString(VaultUploadWorker.KEY_URI, uri.toString())
            .putString(VaultUploadWorker.KEY_CATEGORY, category.name)
            .build()
        val request = OneTimeWorkRequestBuilder<VaultUploadWorker>()
            .setInputData(data)
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
            .addTag(VaultUploadWorker.TAG)
            .build()
        workManager.enqueue(request)
    }

    suspend fun enqueueLegacyMigration() {
        val request = OneTimeWorkRequestBuilder<FirebaseToDriveMigrationWorker>()
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
            .addTag(FirebaseToDriveMigrationWorker.TAG)
            .build()
        workManager.enqueueUniqueWork(
            FirebaseToDriveMigrationWorker.UNIQUE_NAME,
            ExistingWorkPolicy.KEEP,
            request,
        )
    }

    suspend fun delete(document: VaultDocument) {
        val account = authManager.requireAccount()
        val uid = authManager.currentFirebaseUid() ?: throw IllegalStateException("Missing Firebase user.")
        val service = driveServiceFactory.create(account)
        if (document.driveFileId.isNotBlank()) {
            driveApi.trashFile(service, document.driveFileId)
        }
        firestore.delete(uid, document.id)
        dao.deleteById(document.id)
    }

    suspend fun cacheForPreview(document: VaultDocument): Uri = withContext(Dispatchers.IO) {
        val account = authManager.requireAccount()
        val service = driveServiceFactory.create(account)
        val extension = document.fileName.substringAfterLast(".", "")
        val file = File(context.cacheDir, "vault_previews/${UUID.randomUUID()}.$extension")
        file.parentFile?.mkdirs()
        file.outputStream().use { output -> driveApi.downloadTo(service, document.driveFileId, output) }
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }

    fun openDriveLink(document: VaultDocument): Intent {
        return Intent(Intent.ACTION_VIEW, Uri.parse(document.driveLink)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    fun hasSignedInDriveAccount(): Boolean = authManager.currentAccount() != null

    fun signInIntent(): Intent = authManager.signInIntent()

    suspend fun handleSignInResult(data: Intent?) {
        authManager.handleSignInResult(data)
        refreshFromFirestore()
    }

    suspend fun signOut() {
        authManager.signOut()
        dao.clear()
    }

    private fun android.content.ContentResolver.takePersistableUriPermissionSafely(uri: Uri) {
        runCatching {
            takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION,
            )
        }
    }
}

fun List<VaultDocument>.filterVault(
    search: String,
    type: VaultFileType,
    category: DocumentCategory?,
): List<VaultDocument> {
    val normalized = search.trim()
    return filter { document ->
        (normalized.isBlank() ||
            document.fileName.contains(normalized, ignoreCase = true) ||
            document.title.contains(normalized, ignoreCase = true)) &&
            (type == VaultFileType.ALL || document.fileType == type) &&
            (category == null || document.category == category)
    }
}
