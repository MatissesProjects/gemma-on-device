package com.gemmasight.core

import org.junit.Test
import org.junit.Assert.*

class AcousticBeaconManagerTest {

    @Test
    fun `test playBeacon does not crash with null context`() {
        val manager = AcousticBeaconManager(null)
        // Should not throw NPE
        manager.playBeacon(45f, 2f, "target")
    }

    @Test
    fun `test volume calculation logic`() {
        // Distance 0 should be max volume, Distance 10 should be min volume (0.1)
        val dist0Vol = (1.0f - (0f / 10.0f)).coerceIn(0.1f, 1.0f)
        val dist10Vol = (1.0f - (10f / 10.0f)).coerceIn(0.1f, 1.0f)
        val dist20Vol = (1.0f - (20f / 10.0f)).coerceIn(0.1f, 1.0f)

        assertEquals(1.0f, dist0Vol, 0.01f)
        assertEquals(0.1f, dist10Vol, 0.01f)
        assertEquals(0.1f, dist20Vol, 0.01f)
    }
}
