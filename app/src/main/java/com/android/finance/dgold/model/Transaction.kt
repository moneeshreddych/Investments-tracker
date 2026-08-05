package com.android.finance.dgold.model

data class Transaction(
    val id: Int? = null,
    val date: String,
    val day: Int? = null,
    val month: Int? = null,
    val year: Int? = null,
    val type: TransactionType,
    val qty: Double,
    val amount: Double,
    val price: Double
)
