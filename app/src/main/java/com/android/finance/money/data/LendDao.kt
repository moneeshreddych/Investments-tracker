package com.android.finance.money.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface LendDao {
    @Insert
    suspend fun insert(entry: LendEntry)

    @Update
    suspend fun update(entry: LendEntry)

    @Query("SELECT * FROM lend_entries ORDER BY timestamp DESC")
    fun getAll(): Flow<List<LendEntry>>
}
