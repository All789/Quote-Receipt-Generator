package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CatalogProductDao {
    @Query("SELECT * FROM catalog_products ORDER BY categoryKey ASC, modelName COLLATE NOCASE ASC")
    fun observeAll(): Flow<List<CatalogProductEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: CatalogProductEntity)

    @Query("DELETE FROM catalog_products WHERE id = :id")
    suspend fun deleteById(id: String)
}
