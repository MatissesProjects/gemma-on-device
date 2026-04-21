package com.gemmasight.memory

import android.content.Context
import android.util.Log
import io.objectbox.BoxStore
import io.objectbox.android.AndroidObjectBrowser
import com.gemmasight.BuildConfig
import com.gemmasight.inference.GemmaInferenceManager
import com.gemmasight.memory.MyObjectBox

/**
 * MemoryManager handles the initialization of the ObjectBox database.
 * Uses a companion object for Singleton pattern to prevent "BoxStore still open" crashes.
 */
class MemoryManager(private val context: Context) {

    var vectorStore: IVectorStore? = null
        private set

    /**
     * Initializes the ObjectBox database and the vector store.
     */
    fun initialize() {
        synchronized(this) {
            if (boxStore == null) {
                try {
                    boxStore = MyObjectBox.builder()
                        .androidContext(context.applicationContext)
                        .build()
                    
                    /* 
                     * Disabling AndroidObjectBrowser for SDK 37 stability.
                     * ObjectBox 5.4.1 AdminKeepAliveService lacks the required 
                     * ForegroundServiceType for Android 14+.
                    if (BuildConfig.DEBUG && boxStore != null) {
                        AndroidObjectBrowser(boxStore).start(context.applicationContext)
                    }
                    */
                } catch (e: Exception) {
                    Log.e("MemoryManager", "Failed to init BoxStore", e)
                }
            }

            vectorStore = boxStore?.let { ObjectBoxVectorStore(it.boxFor(MemoryEntity::class.java)) }
        }
    }

    /**
     * Closes the database.
     */
    fun close() {
        // In a singleton pattern, we typically don't close until app exit,
        // but for this prototype, we'll just clear the reference.
        vectorStore = null
    }

    companion object {
        private var boxStore: BoxStore? = null
    }
}

/**
 * MemoryRepository coordinates between the Vision Engine and the Vector Store
 * for recording and searching memories.
 */
class MemoryRepository(
    private val gemmaManager: GemmaInferenceManager,
    private val vectorStore: IVectorStore
) {

    /**
     * Records a "Semantic Snapshot" of the current view.
     */
    suspend fun recordMemory(caption: String, image: android.graphics.Bitmap, lat: Double = 0.0, long: Double = 0.0) {
        val embedding = gemmaManager.generateEmbedding(image = image)
        
        val entity = MemoryEntity(
            caption = caption,
            embedding = embedding,
            latitude = lat,
            longitude = long,
            timestamp = System.currentTimeMillis()
        )
        
        vectorStore.store(entity)
    }

    /**
     * Searches for a memory based on a natural language query (e.g., "Where are my keys?").
     */
    suspend fun findMemory(queryText: String): List<MemoryEntity> {
        val queryEmbedding = gemmaManager.generateEmbedding(text = queryText)
        return vectorStore.search(queryEmbedding)
    }

    /**
     * Searches for a memory directly by embedding.
     */
    suspend fun searchMemories(embedding: FloatArray, limit: Int = 5): List<MemoryEntity> {
        return vectorStore.search(embedding, limit)
    }
}
