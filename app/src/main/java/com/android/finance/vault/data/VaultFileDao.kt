package com.android.finance.vault.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface VaultFileDao {
    @Query("SELECT * FROM vault_files ORDER BY uploadedAt DESC")
    fun observeAll(): Flow<List<VaultFileEntity>>

    @Query("SELECT * FROM vault_files ORDER BY uploadedAt DESC LIMIT :limit OFFSET :offset")
    suspend fun page(limit: Int, offset: Int): List<VaultFileEntity>

    @Query("SELECT * FROM vault_files WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): VaultFileEntity?

    @Upsert
    suspend fun upsert(file: VaultFileEntity)

    @Upsert
    suspend fun upsertAll(files: List<VaultFileEntity>)

    @Delete
    suspend fun delete(file: VaultFileEntity)

    @Query("DELETE FROM vault_files WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM vault_files")
    suspend fun clear()
}
