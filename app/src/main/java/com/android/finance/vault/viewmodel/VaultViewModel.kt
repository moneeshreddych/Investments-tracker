package com.android.finance.vault.viewmodel

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.WorkInfo
import com.android.finance.vault.data.VaultRepository
import com.android.finance.vault.data.filterVault
import com.android.finance.vault.model.DocumentCategory
import com.android.finance.vault.model.VaultDocument
import com.android.finance.vault.model.VaultFileType
import com.android.finance.vault.model.VaultSortOption
import com.android.finance.vault.sync.VaultUploadWorker
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class VaultUiState(
    val isSignedIn: Boolean = false,
    val isRefreshing: Boolean = false,
    val isGrid: Boolean = false,
    val searchQuery: String = "",
    val selectedType: VaultFileType = VaultFileType.ALL,
    val selectedCategory: DocumentCategory? = null,
    val sortOption: VaultSortOption = VaultSortOption.NEWEST,
    val files: List<VaultDocument> = emptyList(),
    val uploadProgress: Int? = null,
    val errorMessage: String? = null,
)

@HiltViewModel
class VaultViewModel @Inject constructor(
    application: Application,
    private val repository: VaultRepository,
) : AndroidViewModel(application) {
    private val filters = MutableStateFlow(VaultUiState(isSignedIn = repository.hasSignedInDriveAccount()))

    val uiState: StateFlow<VaultUiState> = combine(
        repository.observeCachedFiles(),
        repository.observeUploadWork(),
        filters,
    ) { documents, workInfos, state ->
        val progress = workInfos.uploadProgress()
        val filtered = documents
            .filterVault(state.searchQuery, state.selectedType, state.selectedCategory)
            .sortBy(state.sortOption)
        state.copy(files = filtered, uploadProgress = progress)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), filters.value)

    init {
        refresh()
    }

    fun signInIntent(): Intent = repository.signInIntent()

    fun onSignedIn(data: Intent?) {
        viewModelScope.launch {
            runCatching {
                repository.handleSignInResult(data)
                filters.update { it.copy(isSignedIn = true, errorMessage = null) }
            }.onFailure { error ->
                filters.update { it.copy(errorMessage = error.message ?: "Google Sign-In failed.") }
            }
        }
    }

    fun upload(uri: Uri, category: DocumentCategory) {
        viewModelScope.launch {
            runCatching { repository.enqueueUpload(uri, category) }
                .onFailure { error -> filters.update { it.copy(errorMessage = error.message) } }
        }
    }

    fun refresh() {
        viewModelScope.launch {
            filters.update { it.copy(isRefreshing = true) }
            runCatching { repository.refreshFromFirestore() }
                .onFailure { error -> filters.update { it.copy(errorMessage = error.message) } }
            filters.update { it.copy(isRefreshing = false, isSignedIn = repository.hasSignedInDriveAccount()) }
        }
    }

    fun migrateLegacyFirebaseStorage() {
        viewModelScope.launch {
            runCatching { repository.enqueueLegacyMigration() }
                .onFailure { error -> filters.update { it.copy(errorMessage = error.message) } }
        }
    }

    fun delete(document: VaultDocument) {
        viewModelScope.launch {
            runCatching { repository.delete(document) }
                .onFailure { error -> filters.update { it.copy(errorMessage = error.message) } }
        }
    }

    fun openDriveLink(document: VaultDocument): Intent = repository.openDriveLink(document)

    suspend fun cacheForPreview(document: VaultDocument): Uri = repository.cacheForPreview(document)

    fun setSearch(query: String) = filters.update { it.copy(searchQuery = query) }

    fun setType(type: VaultFileType) = filters.update { it.copy(selectedType = type) }

    fun setCategory(category: DocumentCategory?) = filters.update { it.copy(selectedCategory = category) }

    fun setSort(sort: VaultSortOption) = filters.update { it.copy(sortOption = sort) }

    fun toggleLayout() = filters.update { it.copy(isGrid = !it.isGrid) }

    fun clearError() = filters.update { it.copy(errorMessage = null) }

    private fun List<WorkInfo>.uploadProgress(): Int? {
        val active = firstOrNull { it.state == WorkInfo.State.RUNNING || it.state == WorkInfo.State.ENQUEUED }
        return active?.progress?.getInt(VaultUploadWorker.KEY_PROGRESS, 0)
    }

    private fun List<VaultDocument>.sortBy(sort: VaultSortOption): List<VaultDocument> {
        return when (sort) {
            VaultSortOption.NEWEST -> sortedByDescending { it.uploadedAt }
            VaultSortOption.OLDEST -> sortedBy { it.uploadedAt }
            VaultSortOption.NAME -> sortedBy { it.fileName.lowercase() }
            VaultSortOption.SIZE -> sortedByDescending { it.fileSize }
        }
    }
}
