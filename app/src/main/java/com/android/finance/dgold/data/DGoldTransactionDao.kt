package com.android.finance.dgold.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface DGoldTransactionDao {
    @Query("SELECT * FROM dgold_transactions ORDER BY date DESC")
    fun getAllTransactions(): Flow<List<DGoldTransaction>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: DGoldTransaction)

    @Update
    suspend fun updateTransaction(transaction: DGoldTransaction)

    @Delete
    suspend fun deleteTransaction(transaction: DGoldTransaction)

    @Query("DELETE FROM dgold_transactions")
    suspend fun deleteAll()
}
