package com.android.finance.money.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.android.finance.money.data.AppDatabase
import com.android.finance.money.data.CategoryTotal
import com.android.finance.money.data.Expense
import com.android.finance.money.data.ExpenseRepository
import com.android.finance.money.data.LendDao
import com.android.finance.money.data.LendEntry
import com.android.finance.money.data.MoneyTransactionType
import com.android.finance.money.data.TypeTotal
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

@OptIn(ExperimentalCoroutinesApi::class)
class MoneyViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ExpenseRepository
    private val lendDao: LendDao

    private val currentCalendar = Calendar.getInstance()

    val selectedYear = MutableStateFlow(currentCalendar.get(Calendar.YEAR))
    val selectedMonth = MutableStateFlow(currentCalendar.get(Calendar.MONTH))
    // kept for AddExpenseSheet compatibility
    val selectedType = MutableStateFlow(MoneyTransactionType.SPEND)

    val expenses: StateFlow<List<Expense>>
    val categoryTotals: StateFlow<List<CategoryTotal>>

    /** All transactions for the selected month across ALL types */
    val allExpensesForMonth: StateFlow<List<Expense>>

    /** Totals per type (Earn / Spend / Save / Invest) for the selected month */
    val typeTotals: StateFlow<List<TypeTotal>>

    /** All lend entries (settled + unsettled) */
    val lendEntries: StateFlow<List<LendEntry>>

    init {
        val database = AppDatabase.getDatabase(application)
        repository = ExpenseRepository(database.expenseDao())
        lendDao = database.lendDao()

        val filterFlow = combine(selectedYear, selectedMonth, selectedType) { year, month, type ->
            Triple(year, month, type)
        }

        val monthFlow = combine(selectedYear, selectedMonth) { year, month -> Pair(year, month) }

        expenses = filterFlow.flatMapLatest { (year, month, type) ->
            repository.getExpensesForMonth(year, month, type)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        categoryTotals = filterFlow.flatMapLatest { (year, month, type) ->
            repository.getCategoryTotals(year, month, type)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        allExpensesForMonth = monthFlow.flatMapLatest { (year, month) ->
            repository.getAllExpensesForMonth(year, month)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        typeTotals = monthFlow.flatMapLatest { (year, month) ->
            repository.getTypeTotals(year, month)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        lendEntries = lendDao.getAll().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }

    fun setYear(year: Int) { selectedYear.value = year }
    fun setMonth(month: Int) { selectedMonth.value = month }
    fun setType(type: MoneyTransactionType) { selectedType.value = type }

    fun addExpense(amount: Double, category: String, note: String?, type: MoneyTransactionType) {
        viewModelScope.launch {
            repository.insertExpense(
                Expense(
                    amount = amount,
                    category = category,
                    note = note,
                    timestamp = System.currentTimeMillis(),
                    type = type
                )
            )
        }
    }

    fun deleteExpense(expense: Expense) {
        viewModelScope.launch { repository.deleteExpense(expense) }
    }

    fun addLend(friendName: String, amount: Double, note: String?) {
        viewModelScope.launch {
            lendDao.insert(
                LendEntry(
                    friendName = friendName,
                    amount = amount,
                    note = note,
                    timestamp = System.currentTimeMillis()
                )
            )
        }
    }

    fun settleLend(entry: LendEntry) {
        viewModelScope.launch {
            lendDao.update(entry.copy(isSettled = true))
        }
    }
}
