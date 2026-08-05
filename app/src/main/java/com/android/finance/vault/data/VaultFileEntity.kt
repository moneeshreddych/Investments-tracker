package com.android.finance.vault.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.android.finance.vault.model.DocumentCategory
import com.android.finance.vault.model.SAFE_VAULT_FOLDER_NAME
import com.android.finance.vault.model.VaultDocument

@Entity(tableName = "vault_files")
data class VaultFileEntity(
    @PrimaryKey val id: String,
    val driveFileId: String,
    val fileName: String,
    val title: String,
    val mimeType: String,
    val uploadedAt: Long,
    val driveLink: String,
    val fileSize: Long,
    val folderName: String,
    val thumbnailUrl: String?,
    val starred: Boolean,
    val encrypted: Boolean,
    val category: String,
    val legacyFirebasePath: String?,
)

fun VaultFileEntity.toDomain(): VaultDocument {
    return VaultDocument(
        id = id,
        driveFileId = driveFileId,
        title = title,
        fileName = fileName,
        mimeType = mimeType,
        uploadedAt = uploadedAt,
        driveLink = driveLink,
        fileSize = fileSize,
        folderName = folderName,
        thumbnailUrl = thumbnailUrl,
        starred = starred,
        encrypted = encrypted,
        category = runCatching { DocumentCategory.valueOf(category) }.getOrDefault(DocumentCategory.OTHER),
        legacyFirebasePath = legacyFirebasePath,
    )
}

fun VaultDocument.toEntity(): VaultFileEntity {
    return VaultFileEntity(
        id = id,
        driveFileId = driveFileId,
        title = title.ifBlank { fileName },
        fileName = fileName,
        mimeType = mimeType,
        uploadedAt = uploadedAt,
        driveLink = driveLink,
        fileSize = fileSize,
        folderName = folderName.ifBlank { SAFE_VAULT_FOLDER_NAME },
        thumbnailUrl = thumbnailUrl,
        starred = starred,
        encrypted = encrypted,
        category = category.name,
        legacyFirebasePath = legacyFirebasePath,
    )
}
