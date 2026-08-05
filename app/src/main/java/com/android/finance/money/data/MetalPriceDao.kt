package com.android.finance.money.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MetalPriceDao {
    @Insert
    suspend fun insert(price: MetalPrice)

    @Query("SELECT * FROM metal_prices WHERE type = :type ORDER BY timestamp DESC LIMIT 1")
    fun getLatestPrice(type: String): Flow<MetalPrice?>

    @Query("SELECT * FROM metal_prices WHERE type = :type ORDER BY timestamp DESC")
    fun getAllPrices(type: String): Flow<List<MetalPrice>>

    @Query("SELECT * FROM metal_prices WHERE type = :type AND timestamp >= :fromTime AND timestamp <= :toTime ORDER BY timestamp DESC")
    fun getPricesInRange(type: String, fromTime: Long, toTime: Long): Flow<List<MetalPrice>>
}
