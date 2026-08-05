package com.android.finance.dgold.data

import android.content.Context
import com.android.finance.dgold.model.Transaction
import com.android.finance.dgold.model.TransactionType
import com.android.finance.money.data.AppDatabase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class DGoldRepository(context: Context) {

    private val dao = AppDatabase.getDatabase(context).dGoldTransactionDao()

    fun getTransactions(): Flow<List<Transaction>> {
        return dao.getAllTransactions().map { list ->
            list.map { it.toModel() }
        }
    }

    suspend fun addTransaction(transaction: Transaction) {
        dao.insertTransaction(transaction.toEntity())
    }

    suspend fun updateTransaction(transaction: Transaction) {
        dao.updateTransaction(transaction.toEntity())
    }

    suspend fun deleteTransaction(transaction: Transaction) {
        dao.deleteTransaction(transaction.toEntity())
    }

    private fun DGoldTransaction.toModel() = Transaction(
        id = id,
        date = date,
        day = day,
        month = month,
        year = year,
        type = type,
        qty = qty,
        amount = amount,
        price = price
    )

    private fun Transaction.toEntity() = DGoldTransaction(
        id = id ?: 0,
        date = date,
        day = day,
        month = month,
        year = year,
        type = type,
        qty = qty,
        amount = amount,
        price = price
    )

    suspend fun seedIfEmpty() {
        val current = dao.getAllTransactions().first()
        if (current.isEmpty()) {
            val initial = listOf(
                Transaction(date = "2025-04-25T12:09", type = TransactionType.BUY, qty = 0.0196, amount = 200.00, price = 9859.95),
                Transaction(date = "2025-04-25T21:56", type = TransactionType.BUY, qty = 0.6939, amount = 7000.00, price = 9793.64),
                Transaction(date = "2025-05-06T22:04", type = TransactionType.SELL, qty = 0.7110, amount = 6950.00, price = 9774.14),
                Transaction(date = "2025-07-04T01:09", type = TransactionType.SELL, qty = 0.0025, amount = 24.27, price = 9705.26),
                Transaction(date = "2025-07-10T21:57", type = TransactionType.BUY, qty = 0.0842, amount = 865.00, price = 9972.14),
                Transaction(date = "2025-07-25T11:16", type = TransactionType.BUY, qty = 0.0476, amount = 500.00, price = 10177.43),
                Transaction(date = "2025-08-03T16:56", type = TransactionType.BUY, qty = 0.0835, amount = 885.48, price = 10295.63),
                Transaction(date = "2025-09-03T22:33", type = TransactionType.BUY, qty = 0.0527, amount = 600.00, price = 11045.46),
                Transaction(date = "2025-09-05T12:59", type = TransactionType.BUY, qty = 0.0176, amount = 200.00, price = 10976.53),
                Transaction(date = "2025-09-27T22:14", type = TransactionType.BUY, qty = 0.0495, amount = 600.00, price = 11758.85),
                Transaction(date = "2025-10-07T23:00", type = TransactionType.BUY, qty = 0.0234, amount = 300.00, price = 12415.79),
                Transaction(date = "2025-10-24T09:17", type = TransactionType.BUY, qty = 0.0381, amount = 500.00, price = 12734.74),
                Transaction(date = "2025-10-24T09:20", type = TransactionType.BUY, qty = 0.0034, amount = 44.61, price = 12735.87),
                Transaction(date = "2025-11-16T18:10", type = TransactionType.BUY, qty = 0.0382, amount = 500.00, price = 12675.79),
                Transaction(date = "2025-11-16T18:11", type = TransactionType.REWARD, qty = 0.0003, amount = 0.0, price = 0.0),
                Transaction(date = "2026-01-03T22:54", type = TransactionType.BUY, qty = 0.0615, amount = 873.26, price = 13785.64),
                Transaction(date = "2026-01-24T20:58", type = TransactionType.BUY, qty = 0.0500, amount = 837.00, price = 16241.67),
                Transaction(date = "2026-01-31T11:15", type = TransactionType.BUY, qty = 0.0500, amount = 849.95, price = 16503.69),
                Transaction(date = "2026-02-04T02:34", type = TransactionType.BUY, qty = 0.0500, amount = 819.66, price = 15915.63),
                Transaction(date = "2026-02-04T03:58", type = TransactionType.BUY, qty = 0.1500, amount = 2459.00, price = 15915.63),
                Transaction(date = "2026-02-04T03:59", type = TransactionType.REWARD, qty = 0.0015, amount = 0.0, price = 0.0),
                Transaction(date = "2026-02-15T13:46", type = TransactionType.BUY, qty = 0.1985, amount = 3280.73, price = 16046.18),
                Transaction(date = "2026-04-03T02:54", type = TransactionType.BUY, qty = 0.0508, amount = 800.00, price = 15268.77)
            )
            initial.forEach { addTransaction(it) }
        }
    }
}
