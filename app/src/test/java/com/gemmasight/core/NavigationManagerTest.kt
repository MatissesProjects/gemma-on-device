package com.gemmasight.core

import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class NavigationManagerTest {

    private lateinit var navigationManager: NavigationManager
    private lateinit var beaconManager: AcousticBeaconManager

    @Before
    fun setUp() {
        // Use null context for beacon manager in unit tests
        beaconManager = AcousticBeaconManager(null)
        navigationManager = NavigationManager(beaconManager)
    }

    @Test
    fun `test setTarget updates state`() {
        navigationManager.setTarget("door")
        assertEquals("door", navigationManager.targetObject.value)
        assertFalse(navigationManager.isTargetFound.value)
    }

    @Test
    fun `test processInferenceResult finds target`() {
        navigationManager.setTarget("door")
        val json = """
            {
                "objects": [
                    {"label": "chair", "azimuth": 10.0, "distance": 1.0},
                    {"label": "door", "azimuth": -45.0, "distance": 2.5}
                ]
            }
        """.trimIndent()
        
        navigationManager.processInferenceResult(json)
        assertTrue(navigationManager.isTargetFound.value)
    }

    @Test
    fun `test processInferenceResult handles missing target`() {
        navigationManager.setTarget("table")
        val json = """
            {
                "objects": [
                    {"label": "door", "azimuth": -45.0, "distance": 2.5}
                ]
            }
        """.trimIndent()
        
        navigationManager.processInferenceResult(json)
        assertFalse(navigationManager.isTargetFound.value)
    }
}
