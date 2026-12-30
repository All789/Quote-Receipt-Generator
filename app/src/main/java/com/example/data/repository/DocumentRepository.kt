package com.example.data.repository

import com.example.data.local.DocumentDao
import com.example.data.local.DocumentMapper
import com.example.data.model.DocumentRecord
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class DocumentRepository(private val dao: DocumentDao) {

    val documents: Flow<List<DocumentRecord>> = dao.observeAll().map { entities ->
        entities.map(DocumentMapper::toRecord)
    }

    suspend fun save(document: DocumentRecord) {
        dao.upsert(DocumentMapper.toEntity(document))
    }

    suspend fun delete(id: String) {
        dao.deleteById(id)
    }

    suspend fun getById(id: String): DocumentRecord? {
        return dao.getById(id)?.let(DocumentMapper::toRecord)
    }
}
