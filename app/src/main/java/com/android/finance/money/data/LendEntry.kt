package com.android.finance.money.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "lend_entries")
data class LendEntry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val friendName: String,
    val amount: Double,
    val note: String?,
    val timestamp: Long,
    val isSettled: Boolean = false
)
