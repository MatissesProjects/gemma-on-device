package com.gemmasight.core

import android.graphics.Bitmap
import com.gemmasight.inference.GemmaInferenceManager
import com.gemmasight.memory.IVectorStore
import com.gemmasight.memory.MemoryEntity
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class SocialLensManagerTest {

    private lateinit var socialLensManager: SocialLensManager
    private val gemmaManager = mockk<GemmaInferenceManager>()
    private val vectorStore = mockk<IVectorStore>()
    private val bitmap = mockk<Bitmap>()

    @Before
    fun setUp() {
        socialLensManager = SocialLensManager(gemmaManager, vectorStore)
    }

    @Test
    fun `test recognizeAndRecall with existing memory`() = runBlocking {
        val embedding = floatArrayOf(0.1f, 0.2f)
        val memory = MemoryEntity(caption = "Person: Alice, likes coffee", embedding = embedding)
        
        coEvery { gemmaManager.generateEmbedding(image = any()) } returns embedding
        coEvery { vectorStore.search(embedding, 1) } returns listOf(memory)
        coEvery { gemmaManager.generateResponse(any(), any()) } returns "This is Alice, who likes coffee."
        
        socialLensManager.recognizeAndRecall(bitmap)
        
        val cue = socialLensManager.socialCues.first()
        assertTrue(cue.contains("Alice"))
        assertEquals("This is Alice, who likes coffee.", socialLensManager.activeSocialContext.value)
    }

    @Test
    fun `test recognizeAndRecall with new person`() = runBlocking {
        val embedding = floatArrayOf(0.3f, 0.4f)
        
        coEvery { gemmaManager.generateEmbedding(image = any()) } returns embedding
        coEvery { vectorStore.search(embedding, 1) } returns emptyList()
        
        socialLensManager.recognizeAndRecall(bitmap)
        
        val cue = socialLensManager.socialCues.first()
        assertTrue(cue.contains("New face detected"))
        assertNull(socialLensManager.activeSocialContext.value)
    }

    @Test
    fun `test logSocialInteraction stores memory`() = runBlocking {
        val embedding = floatArrayOf(0.5f, 0.6f)
        coEvery { gemmaManager.generateResponse(any(), any()) } returns "Met Bob at the cafe."
        coEvery { gemmaManager.generateEmbedding(image = any()) } returns embedding
        coEvery { vectorStore.store(any()) } returns Unit
        
        socialLensManager.logSocialInteraction("Had a great talk with Bob about Java.", bitmap)
        
        coVerify { vectorStore.store(match { it.caption?.contains("Bob") == true }) }
    }
}
