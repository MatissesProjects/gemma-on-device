package com.gemmasight.memory

import io.objectbox.annotation.Entity
import io.objectbox.annotation.HnswIndex
import io.objectbox.annotation.Id

/**
 * MemoryEntity represents a single "semantic snapshot" of the user's environment.
 * It is stored locally in the ObjectBox vector database.
 */
@Entity
data class MemoryEntity(
    @Id var id: Long = 0,
    var timestamp: Long = System.currentTimeMillis(),
    var caption: String? = null,
    var latitude: Double = 0.0,
    var longitude: Double = 0.0,
    
    // The HNSW index enables sub-millisecond similarity search. 
    // Defaulting to COSINE which is often the default or inferred.
    @HnswIndex(dimensions = 768)
    var embedding: FloatArray? = null
)

/**
 * Interface for semantic storage and retrieval, allowing for decoupled testing.
 */
interface IVectorStore {
    suspend fun store(entity: MemoryEntity)
    suspend fun search(queryEmbedding: FloatArray, limit: Int = 5): List<MemoryEntity>
    suspend fun clearAll()
}
