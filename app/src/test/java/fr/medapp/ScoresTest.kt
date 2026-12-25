package fr.medapp

import org.junit.Assert.assertEquals
import org.junit.Test

class ScoresTest {
    @Test fun scores() {
        assertEquals(29, mgap(15, 130, 25, false))
        assertEquals(3, mgap(3, 50, 70, true))
        assertEquals(null, mgap(15, 130, null, false))
        assertEquals(15, Mesure(0, y = 4, v = 5, m = 6).gcs)
        assertEquals(1.5, Mesure(0, fc = 120, pas = 80).indiceChoc!!, 0.001)
        assertEquals(100, scb(ZONES.keys))
    }
}
