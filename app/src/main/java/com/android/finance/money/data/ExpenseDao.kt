package com.android.finance.money.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {
    @Insert
    suspend fun insert(expense: Expense)

    @androidx.room.Delete
    suspend fun delete(expense: Expense)

    @Query("SELECT * FROM expenses ORDER BY timestamp DESC")
    fun getAll(): Flow<List<Expense>>

    @Query("SELECT * FROM expenses WHERE timestamp BETWEEN :start AND :end AND type = :type ORDER BY timestamp DESC")
    fun getExpensesByTimeRange(start: Long, end: Long, type: MoneyTransactionType): Flow<List<Expense>>

    @Query("""
        SELECT category, SUM(amount) as total
        FROM expenses
        WHERE timestamp BETWEEN :start AND :end AND type = :type
        GROUP BY category
    """)
    fun getCategoryTotals(start: Long, end: Long, type: MoneyTransactionType): Flow<List<CategoryTotal>>

    @Query("SELECT * FROM expenses WHERE timestamp BETWEEN :start AND :end ORDER BY timestamp DESC")
    fun getAllExpensesByTimeRange(start: Long, end: Long): Flow<List<Expense>>

    @Query("SELECT type, SUM(amount) as total FROM expenses WHERE timestamp BETWEEN :start AND :end GROUP BY type")
    fun getTypeTotals(start: Long, end: Long): Flow<List<TypeTotal>>
}

