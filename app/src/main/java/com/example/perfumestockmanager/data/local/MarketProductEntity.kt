package com.example.perfumestockmanager.data.local

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "market_products")
data class MarketProductEntity(
    @PrimaryKey
    val id: Int,
    val title: String,
    val description: String,
    val category: String,
    val price: Double,
    val rating: Double,
    val stock: Int,
    val brand: String?,
    val thumbnail: String,
    val lastUpdatedAt: Long
)
