package com.gemmasight.memory

import io.objectbox.Box
import io.objectbox.query.OrderFlags
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Production implementation of IVectorStore using the ObjectBox vector database.
 * Optimized for high-performance HNSW search on the Tensor G4.
 */
class ObjectBoxVectorStore(private val box: Box<MemoryEntity>) : IVectorStore {

    override suspend fun store(entity: MemoryEntity) = withContext(Dispatchers.IO) {
        box.put(entity)
        Unit
    }

    override suspend fun search(queryEmbedding: FloatArray, limit: Int): List<MemoryEntity> = withContext(Dispatchers.IO) {
        // Perform an HNSW vector search to find the nearest neighbors
        return@withContext box.query()
            .nearestNeighbors(MemoryEntity_.embedding, queryEmbedding, limit)
            .build()
            .find()
    }

    override suspend fun clearAll() = withContext(Dispatchers.IO) {
        box.removeAll()
    }

    /**
     * Retrieves the most recent memories regardless of semantic similarity.
     */
    suspend fun getRecentMemories(limit: Int): List<MemoryEntity> = withContext(Dispatchers.IO) {
        return@withContext box.query()
            .order(MemoryEntity_.timestamp, OrderFlags.DESCENDING)
            .build()
            .find(0, limit.toLong())
    }
}
