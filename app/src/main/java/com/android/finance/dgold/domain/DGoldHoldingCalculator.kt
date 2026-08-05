package com.android.finance.dgold.domain

import com.android.finance.dgold.model.Transaction
import com.android.finance.dgold.model.TransactionType

object DGoldHoldingCalculator {

    fun calculate(
        transactions: List<Transaction>,
        currentGoldPrice24kSell: Double,
        currentGoldPrice24kBuy: Double = 0.0
    ): DGoldHoldingSnapshot {
        var totalGold = 0.0
        var totalInvested = 0.0

        transactions.sortedBy { it.date }.forEach { transaction ->
            when (transaction.type) {
                TransactionType.BUY -> {
                    totalGold += transaction.qty
                    totalInvested += transaction.amount
                }
                TransactionType.SELL -> {
                    val sellQty = transaction.qty.coerceAtMost(totalGold)
                    val averageCost = if (totalGold > 0.0) totalInvested / totalGold else 0.0
                    totalGold -= sellQty
                    totalInvested -= averageCost * sellQty
                    totalInvested = totalInvested.coerceAtLeast(0.0)
                }
                TransactionType.REWARD -> totalGold += transaction.qty
            }
        }

        val buyPrice = currentGoldPrice24kBuy.coerceAtLeast(0.0)
        val sellPrice = currentGoldPrice24kSell.coerceAtLeast(0.0)
        val hasHoldings = totalGold > 0.0
        val currentValue = if (hasHoldings) totalGold * sellPrice else 0.0
        val profit = currentValue - totalInvested
        val profitPercent = if (totalInvested > 0.0) (profit / totalInvested) * 100 else 0.0

        return DGoldHoldingSnapshot(
            totalGoldGrams = totalGold,
            totalInvestedAmount = totalInvested,
            currentGoldPrice24kBuy = buyPrice,
            sellPrice24k = sellPrice,
            currentValue = currentValue,
            profit = profit,
            profitPercent = profitPercent,
            hasHoldings = hasHoldings
        )
    }
}
