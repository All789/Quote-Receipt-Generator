package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "catalog_products")
data class CatalogProductEntity(
    @PrimaryKey val id: String,
    val categoryKey: String,
    val modelName: String,
    val serialNumber: String,
    val unit: String,
    val defaultPriceText: String,
    val updatedAtMillis: Long
)
