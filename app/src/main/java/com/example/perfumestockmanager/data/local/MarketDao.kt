package com.example.perfumestockmanager.data.local

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MarketDao {

    @Query("SELECT * FROM market_products ORDER BY brand, title")
    fun observeMarketProducts(): Flow<List<MarketProductEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(products: List<MarketProductEntity>)

    @Query("DELETE FROM market_products")
    suspend fun clearAll()
}
