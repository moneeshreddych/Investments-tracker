package com.android.finance.vault.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Landscape
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.ui.graphics.vector.ImageVector

const val SAFE_VAULT_FOLDER_NAME = "Safe Vault"

enum class DocumentCategory(val label: String) {
    LAND("Land"),
    MUTUAL_FUNDS("Mutual Funds"),
    ID_PROOFS("ID Proofs"),
    INSURANCE("Insurance"),
    OTHER("Other");

    fun getIcon(): ImageVector {
        return when (this) {
            LAND -> Icons.Rounded.Landscape
            MUTUAL_FUNDS -> Icons.Rounded.AccountBalance
            ID_PROOFS -> Icons.Rounded.Badge
            INSURANCE -> Icons.Rounded.Security
            OTHER -> Icons.Rounded.Description
        }
    }
}

enum class VaultFileType(val label: String) {
    ALL("All"),
    PDF("PDF"),
    IMAGE("Images"),
    DOCUMENT("Documents"),
    VIDEO("Videos"),
    OTHER("Other");
}

enum class VaultSortOption(val label: String) {
    NEWEST("Newest"),
    OLDEST("Oldest"),
    NAME("Name"),
    SIZE("Size");
}

data class VaultDocument(
    val id: String = "",
    val driveFileId: String = "",
    val title: String = "",
    val fileName: String = "",
    val mimeType: String = "application/octet-stream",
    val uploadedAt: Long = System.currentTimeMillis(),
    val driveLink: String = "",
    val fileSize: Long = 0,
    val folderName: String = SAFE_VAULT_FOLDER_NAME,
    val thumbnailUrl: String? = null,
    val starred: Boolean = false,
    val encrypted: Boolean = false,
    val category: DocumentCategory = DocumentCategory.OTHER,
    val legacyFirebasePath: String? = null,
) {
    val fileUrl: String
        get() = driveLink

    val uploadDate: Long
        get() = uploadedAt

    val fileType: VaultFileType
        get() = when {
            mimeType == "application/pdf" -> VaultFileType.PDF
            mimeType.startsWith("image/") -> VaultFileType.IMAGE
            mimeType.startsWith("video/") -> VaultFileType.VIDEO
            mimeType in documentMimeTypes || fileName.endsWith(".doc", true) ||
                fileName.endsWith(".docx", true) || fileName.endsWith(".xls", true) ||
                fileName.endsWith(".xlsx", true) || fileName.endsWith(".ppt", true) ||
                fileName.endsWith(".pptx", true) -> VaultFileType.DOCUMENT
            else -> VaultFileType.OTHER
        }

    fun icon(): ImageVector {
        return when (fileType) {
            VaultFileType.PDF -> Icons.Rounded.PictureAsPdf
            VaultFileType.IMAGE -> Icons.Rounded.Image
            VaultFileType.VIDEO -> Icons.Rounded.Videocam
            VaultFileType.DOCUMENT -> Icons.Rounded.Description
            VaultFileType.ALL, VaultFileType.OTHER -> category.getIcon()
        }
    }

    private companion object {
        val documentMimeTypes = setOf(
            "application/msword",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "application/vnd.ms-excel",
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
            "application/vnd.ms-powerpoint",
            "application/vnd.openxmlformats-officedocument.presentationml.presentation",
            "text/plain",
        )
    }
}
