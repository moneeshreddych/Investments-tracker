package com.android.finance.dgold.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.android.finance.dgold.model.TransactionType

@Entity(tableName = "dgold_transactions")
data class DGoldTransaction(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: String,
    val day: Int? = null,
    val month: Int? = null,
    val year: Int? = null,
    val type: TransactionType,
    val qty: Double,
    val amount: Double,
    val price: Double
)
