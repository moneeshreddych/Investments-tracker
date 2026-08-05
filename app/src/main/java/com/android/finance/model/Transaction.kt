package com.android.finance.model

data class Transaction(
    val date: String,
    val description: String,
    val amount: Double,
    val type: String,
    val balance: Double
)