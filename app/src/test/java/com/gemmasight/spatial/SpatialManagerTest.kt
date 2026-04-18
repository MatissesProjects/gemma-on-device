package com.gemmasight.spatial

import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class SpatialManagerTest {

    private lateinit var spatialManager: SpatialManager

    @Before
    fun setUp() {
        spatialManager = SpatialManager(null)
    }

    @Test
    fun `getSpatialPromptContext returns something`() {
        val contextStr = spatialManager.getSpatialPromptContext()
        assertTrue(contextStr.isNotEmpty())
    }
}
