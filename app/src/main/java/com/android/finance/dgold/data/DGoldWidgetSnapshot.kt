package com.android.finance.dgold.data

data class DGoldWidgetSnapshot(
    val totalGoldGrams: Double,
    val currentValue: Double,
    val profit: Double,
    val profitPercent: Double,
    val sellPrice24k: Double,
    val hasHoldings: Boolean,
    val updatedAt: String
)
