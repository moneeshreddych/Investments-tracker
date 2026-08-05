package com.android.finance.money.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "metal_prices")
data class MetalPrice(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val type: String, // "GOLD_22K", "GOLD_24K", "SILVER"
    val price: Double,
    val timestamp: Long = System.currentTimeMillis()
)
