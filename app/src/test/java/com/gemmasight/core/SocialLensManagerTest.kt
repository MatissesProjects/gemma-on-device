package com.gemmasight.core

import com.gemmasight.inference.GemmaInferenceManager
import com.gemmasight.memory.InMemoryVectorStore
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Test

class SocialLensManagerTest {

    private lateinit var socialLensManager: SocialLensManager
    private val vectorStore = InMemoryVectorStore()

    @Before
    fun setUp() {
        val gemmaManager = GemmaInferenceManager(null)
        socialLensManager = SocialLensManager(gemmaManager, vectorStore)
    }

    @Test
    fun `basic setup test`() {
        // Just verify it doesn't crash on init
    }
}
