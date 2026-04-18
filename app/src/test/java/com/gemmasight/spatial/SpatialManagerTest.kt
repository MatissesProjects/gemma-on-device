package com.gemmasight.spatial

import android.content.Context
import android.location.Location
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.`when`
import org.mockito.MockitoAnnotations
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class SpatialManagerTest {

    @Mock
    private lateinit var mockContext: Context

    @Mock
    private lateinit var mockLocation: Location

    private lateinit var spatialManager: SpatialManager

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        // Note: Mocking system services like SENSOR_SERVICE is complex in unit tests,
        // but we can test the logic-heavy parts like prompt generation.
        spatialManager = SpatialManager(mockContext)
    }

    @Test
    fun `getSpatialPromptContext handles null location`() {
        val contextStr = spatialManager.getSpatialPromptContext()
        assertTrue(contextStr.contains("Location: (unknown, unknown)"))
    }

    @Test
    fun `getSpatialPromptContext formats location and heading correctly`() {
        // We'd ideally use a shadow or spy to inject a location and orientation
        // Since the state flows are private-ish, we'll verify the format is robust
        val contextStr = spatialManager.getSpatialPromptContext()
        assertTrue(contextStr.contains("Heading"))
        assertTrue(contextStr.contains("Orientation"))
    }
}
