package com.gemmasight.core

import android.graphics.Bitmap
import com.gemmasight.inference.GemmaInferenceManager
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class ContextualSentinelManagerTest {

    private lateinit var sentinelManager: ContextualSentinelManager
    private val gemmaManager = mockk<GemmaInferenceManager>()
    private val bitmap = mockk<Bitmap>()

    @Before
    fun setUp() {
        sentinelManager = ContextualSentinelManager(mockk(relaxed = true), gemmaManager)
    }

    @Test
    fun `test verifyWithVision emits safety alert`() = runBlocking {
        coEvery { gemmaManager.generateResponse(any(), any()) } returns "Safety hazard: Broken glass detected."
        
        sentinelManager.verifyWithVision(bitmap, "Shatter sound")
        
        val alert = sentinelManager.safetyAlerts.first()
        assertTrue(alert.contains("Broken glass"))
        assertFalse(sentinelManager.isSafetyVerificationActive.value)
    }

    @Test
    fun `test verifyWithVision prevents concurrent verification`() = runBlocking {
        coEvery { gemmaManager.generateResponse(any(), any()) } coAnswers {
            delay(100)
            "Slow response"
        }
        
        val job = launch {
            sentinelManager.verifyWithVision(bitmap)
        }
        
        delay(50)
        assertTrue(sentinelManager.isSafetyVerificationActive.value)
        
        // This second call should return immediately due to active verification
        sentinelManager.verifyWithVision(bitmap)
        
        job.join()
        assertFalse(sentinelManager.isSafetyVerificationActive.value)
    }
}
