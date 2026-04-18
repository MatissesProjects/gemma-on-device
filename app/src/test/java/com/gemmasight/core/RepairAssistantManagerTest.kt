package com.gemmasight.core

import com.gemmasight.inference.GemmaInferenceManager
import com.gemmasight.spatial.ArOverlayManager
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class RepairAssistantManagerTest {

    private lateinit var repairAssistantManager: RepairAssistantManager

    @Before
    fun setUp() {
        val gemmaManager = GemmaInferenceManager(null)
        val arOverlayManager = ArOverlayManager(null)
        repairAssistantManager = RepairAssistantManager(gemmaManager, arOverlayManager)
    }

    @Test
    fun `setTask updates currentTask`() {
        repairAssistantManager.setTask("Fix faucet")
        assertEquals("Fix faucet", repairAssistantManager.currentTask.value)
    }
}
