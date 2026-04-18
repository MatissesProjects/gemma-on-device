package com.gemmasight.memory

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class VectorStoreTest {

    private lateinit var vectorStore: IVectorStore

    @Before
    fun setUp() {
        // Using the "removed" / self-contained system for testing
        vectorStore = InMemoryVectorStore()
    }

    @Test
    fun `store and search basic test`() = runBlocking {
        val e1 = MemoryEntity(caption = "Keys on table", embedding = floatArrayOf(1.0f, 0.0f))
        val e2 = MemoryEntity(caption = "Dog in park", embedding = floatArrayOf(0.0f, 1.0f))
        
        vectorStore.store(e1)
        vectorStore.store(e2)

        // Query closer to e1
        val results = vectorStore.search(floatArrayOf(0.9f, 0.1f), limit = 1)
        
        assertEquals(1, results.size)
        assertEquals("Keys on table", results[0].caption)
    }

    @Test
    fun `clearAll empties the store`() = runBlocking {
        vectorStore.store(MemoryEntity(caption = "Something", embedding = floatArrayOf(1f)))
        vectorStore.clearAll()
        val results = vectorStore.search(floatArrayOf(1f))
        assertTrue(results.isEmpty())
    }
}
