package com.gemmasight.inference

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test

class GemmaInferenceManagerTest {

    private lateinit var gemmaInferenceManager: GemmaInferenceManager

    @Before
    fun setUp() {
        gemmaInferenceManager = GemmaInferenceManager(null)
    }

    @Test
    fun `initialize throws exception if model file does not exist`() {
        val nonExistentPath = "/path/to/nothing.task"
        assertThrows(IllegalArgumentException::class.java) {
            runBlocking {
                gemmaInferenceManager.initialize(nonExistentPath)
            }
        }
    }
}
