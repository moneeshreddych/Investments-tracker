package com.android.finance.money.data

import kotlinx.coroutines.flow.Flow
import java.util.Calendar

class ExpenseRepository(private val expenseDao: ExpenseDao) {

    val allExpenses: Flow<List<Expense>> = expenseDao.getAll()

    private fun getMonthRange(year: Int, month: Int): Pair<Long, Long> {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.YEAR, year)
        calendar.set(Calendar.MONTH, month)
        calendar.set(Calendar.DAY_OF_MONTH, 1)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val startOfMonth = calendar.timeInMillis
        
        calendar.add(Calendar.MONTH, 1)
        val endOfMonth = calendar.timeInMillis - 1
        return Pair(startOfMonth, endOfMonth)
    }

    fun getCategoryTotals(year: Int, month: Int, type: MoneyTransactionType): Flow<List<CategoryTotal>> {
        val (start, end) = getMonthRange(year, month)
        return expenseDao.getCategoryTotals(start, end, type)
    }

    fun getExpensesForMonth(year: Int, month: Int, type: MoneyTransactionType): Flow<List<Expense>> {
        val (start, end) = getMonthRange(year, month)
        return expenseDao.getExpensesByTimeRange(start, end, type)
    }

    fun getAllExpensesForMonth(year: Int, month: Int): Flow<List<Expense>> {
        val (start, end) = getMonthRange(year, month)
        return expenseDao.getAllExpensesByTimeRange(start, end)
    }

    fun getTypeTotals(year: Int, month: Int): Flow<List<TypeTotal>> {
        val (start, end) = getMonthRange(year, month)
        return expenseDao.getTypeTotals(start, end)
    }

    suspend fun insertExpense(expense: Expense) {
        expenseDao.insert(expense)
    }

    suspend fun deleteExpense(expense: Expense) {
        expenseDao.delete(expense)
    }
}

