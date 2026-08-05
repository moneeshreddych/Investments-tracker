package com.android.finance.calendar.data.local

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.RoomDatabase

@Dao
interface PanchangamDao {
    @Query("SELECT * FROM ephemeris WHERE date = :date")
    suspend fun getEphemeris(date: String): EphemerisEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEphemeris(entity: EphemerisEntity)

    @Query("SELECT * FROM ephemeris WHERE date BETWEEN :startDate AND :endDate")
    suspend fun getEphemerisRange(startDate: String, endDate: String): List<EphemerisEntity>
}

@Database(entities = [EphemerisEntity::class], version = 1)
abstract class CalendarDatabase : RoomDatabase() {
    abstract fun panchangamDao(): PanchangamDao
}
