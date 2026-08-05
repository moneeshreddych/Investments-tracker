package com.android.finance.money.data

import androidx.room.ColumnInfo

data class TypeTotal(
    @ColumnInfo(name = "type") val type: MoneyTransactionType,
    @ColumnInfo(name = "total") val total: Double
)
