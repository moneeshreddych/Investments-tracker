package com.android.finance.vault.data

import com.android.finance.vault.model.DocumentCategory
import com.android.finance.vault.model.SAFE_VAULT_FOLDER_NAME
import com.android.finance.vault.model.VaultDocument
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirestoreVaultDataSource @Inject constructor() {
    private val firestore = FirebaseFirestore.getInstance()

    suspend fun upsert(uid: String, document: VaultDocument) {
        collection(uid).document(document.id).set(document.toFirestoreMap()).await()
    }

    suspend fun list(uid: String, limit: Long = 100, startAfterUploadedAt: Long? = null): List<VaultDocument> {
        var query = collection(uid)
            .orderBy("uploadedAt", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .limit(limit)
        if (startAfterUploadedAt != null) {
            query = query.startAfter(startAfterUploadedAt)
        }
        return query.get().await().documents.mapNotNull { snapshot ->
            snapshot.data?.toVaultDocument(snapshot.id)
        }
    }

    suspend fun delete(uid: String, fileId: String) {
        collection(uid).document(fileId).delete().await()
    }

    suspend fun legacyRootDocuments(): List<VaultDocument> {
        return firestore.collection("vault_documents")
            .get()
            .await()
            .documents
            .mapNotNull { snapshot -> snapshot.data?.legacyToVaultDocument(snapshot.id) }
    }

    suspend fun markLegacyMigrated(legacyId: String, migratedId: String) {
        firestore.collection("vault_documents").document(legacyId)
            .update(
                mapOf(
                    "migratedToDrive" to true,
                    "migratedVaultFileId" to migratedId,
                    "legacyFirebasePath" to null,
                )
            )
            .await()
    }

    private fun collection(uid: String) = firestore
        .collection("users")
        .document(uid)
        .collection("vault_files")

    private fun VaultDocument.toFirestoreMap(): Map<String, Any?> {
        return mapOf(
            "driveFileId" to driveFileId,
            "fileName" to fileName,
            "mimeType" to mimeType,
            "uploadedAt" to uploadedAt,
            "driveLink" to driveLink,
            "fileSize" to fileSize,
            "folderName" to folderName,
            "thumbnailUrl" to thumbnailUrl,
            "starred" to starred,
            "encrypted" to encrypted,
            "title" to title,
            "category" to category.name,
        )
    }

    private fun Map<String, Any?>.toVaultDocument(id: String): VaultDocument {
        return VaultDocument(
            id = id,
            driveFileId = this["driveFileId"] as? String ?: "",
            fileName = this["fileName"] as? String ?: "Untitled",
            title = this["title"] as? String ?: this["fileName"] as? String ?: "Untitled",
            mimeType = this["mimeType"] as? String ?: "application/octet-stream",
            uploadedAt = (this["uploadedAt"] as? Number)?.toLong() ?: System.currentTimeMillis(),
            driveLink = this["driveLink"] as? String ?: "",
            fileSize = (this["fileSize"] as? Number)?.toLong() ?: 0L,
            folderName = this["folderName"] as? String ?: SAFE_VAULT_FOLDER_NAME,
            thumbnailUrl = this["thumbnailUrl"] as? String,
            starred = this["starred"] as? Boolean ?: false,
            encrypted = this["encrypted"] as? Boolean ?: false,
            category = runCatching {
                DocumentCategory.valueOf(this["category"] as? String ?: DocumentCategory.OTHER.name)
            }.getOrDefault(DocumentCategory.OTHER),
        )
    }

    private fun Map<String, Any?>.legacyToVaultDocument(id: String): VaultDocument {
        val fileUrl = this["fileUrl"] as? String ?: ""
        return VaultDocument(
            id = id,
            driveFileId = "",
            fileName = this["fileName"] as? String ?: this["title"] as? String ?: "Legacy document",
            title = this["title"] as? String ?: this["fileName"] as? String ?: "Legacy document",
            mimeType = this["mimeType"] as? String ?: "application/octet-stream",
            uploadedAt = (this["uploadDate"] as? Number)?.toLong() ?: System.currentTimeMillis(),
            driveLink = fileUrl,
            fileSize = (this["fileSize"] as? Number)?.toLong() ?: 0L,
            folderName = SAFE_VAULT_FOLDER_NAME,
            category = runCatching {
                DocumentCategory.valueOf(this["category"] as? String ?: DocumentCategory.OTHER.name)
            }.getOrDefault(DocumentCategory.OTHER),
            legacyFirebasePath = fileUrl,
        )
    }
}
