package com.android.finance.calendar.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "ephemeris")
data class EphemerisEntity(
    @PrimaryKey val date: String, // YYYY-MM-DD
    val sunLon: Double,
    val moonLon: Double
)
