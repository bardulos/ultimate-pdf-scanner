package de.ultimatepdfscanner.core

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SharpGateTest {
    @Test fun waitsForSharpFrameButNotForEver() {
        val g = SharpGate()
        g.add(100.0, 0.0, 0)
        g.add(50.0, 0.0, 100)
        assertFalse(g.allow(100))
        assertTrue(g.allow(2100))
        g.release()
        g.add(95.0, 0.0, 2200)
        assertTrue(g.allow(2200))
    }

    @Test fun pageTurnForgetsTheOldPage() {
        val g = SharpGate()
        g.add(100.0, 0.0, 0)
        g.add(20.0, 20.0, 100)
        assertTrue(g.isSharp())
    }
}
