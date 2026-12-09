package com.example.perfumestockmanager.data

import com.example.perfumestockmanager.data.local.MarketProductEntity
import com.example.perfumestockmanager.data.remote.MarketProductDto
import com.example.perfumestockmanager.domain.MarketProduct

fun MarketProductDto.toEntity(updatedAt: Long): MarketProductEntity =
    MarketProductEntity(
        id = id,
        title = title,
        description = description,
        category = category,
        price = price,
        rating = rating,
        stock = stock,
        brand = brand,
        thumbnail = thumbnail,
        lastUpdatedAt = updatedAt
    )

fun MarketProductEntity.toDomain(): MarketProduct =
    MarketProduct(
        id = id,
        title = title,
        description = description,
        category = category,
        price = price,
        rating = rating,
        stock = stock,
        brand = brand,
        thumbnail = thumbnail,
        lastUpdatedAt = lastUpdatedAt
    )
