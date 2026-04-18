package com.gemmasight.memory

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.sqrt

/**
 * A self-contained, in-memory implementation of IVectorStore for unit testing.
 * Does not require ObjectBox or Android environment.
 */
class InMemoryVectorStore : IVectorStore {
    private val memory = mutableListOf<MemoryEntity>()

    override suspend fun store(entity: MemoryEntity) = withContext(Dispatchers.Default) {
        memory.add(entity.copy(id = (memory.size + 1).toLong()))
        Unit
    }

    override suspend fun search(queryEmbedding: FloatArray, limit: Int): List<MemoryEntity> = withContext(Dispatchers.Default) {
        // Simple Cosine Similarity search over in-memory list
        memory.sortedByDescending { cosineSimilarity(queryEmbedding, it.embedding ?: floatArrayOf()) }
            .take(limit)
    }

    override suspend fun clearAll() {
        memory.clear()
    }

    private fun cosineSimilarity(v1: FloatArray, v2: FloatArray): Float {
        if (v1.size != v2.size || v1.isEmpty()) return 0f
        var dotProduct = 0f
        var norm1 = 0f
        var norm2 = 0f
        for (i in v1.indices) {
            dotProduct += v1[i] * v2[i]
            norm1 += v1[i] * v1[i]
            norm2 += v2[i] * v2[i]
        }
        return dotProduct / (sqrt(norm1) * sqrt(norm2))
    }
}
