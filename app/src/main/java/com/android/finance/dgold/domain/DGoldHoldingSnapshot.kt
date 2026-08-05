package com.android.finance.dgold.domain

data class DGoldHoldingSnapshot(
    val totalGoldGrams: Double,
    val totalInvestedAmount: Double,
    val currentGoldPrice24kBuy: Double,
    val sellPrice24k: Double,
    val currentValue: Double,
    val profit: Double,
    val profitPercent: Double,
    val hasHoldings: Boolean
)
