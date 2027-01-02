package com.example.data.repository

import com.example.data.local.CatalogProductDao
import com.example.data.local.CatalogProductEntity
import com.example.data.model.CatalogProduct
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class CatalogRepository(private val dao: CatalogProductDao) {
    val products: Flow<List<CatalogProduct>> = dao.observeAll().map { entities ->
        entities.map { entity ->
            CatalogProduct(
                id = entity.id,
                categoryKey = entity.categoryKey,
                modelName = entity.modelName,
                serialNumber = entity.serialNumber,
                unit = entity.unit,
                defaultPriceText = entity.defaultPriceText,
                updatedAtMillis = entity.updatedAtMillis
            )
        }
    }

    suspend fun save(product: CatalogProduct) {
        dao.upsert(
            CatalogProductEntity(
                id = product.id,
                categoryKey = product.normalizedKey(),
                modelName = product.modelName.trim(),
                serialNumber = product.serialNumber.trim(),
                unit = product.unit.trim().ifBlank { "Pcs" },
                defaultPriceText = product.defaultPriceText.trim(),
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun delete(id: String) {
        dao.deleteById(id)
    }
}
