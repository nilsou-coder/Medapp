package fr.medapp

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Test

class ArchiveTest {
    @Test fun allerRetour() {
        val t = "{\"L\":[{\"nom\":\"Été €\"}]}"
        val x = Archive.chiffrer(t, "motdepasse")
        assertFalse(x.contains("nom"))
        assertEquals(t, Archive.dechiffrer(x, "motdepasse"))
        assertThrows(Exception::class.java) { Archive.dechiffrer(x, "motdepassf") }
        assertThrows(Exception::class.java) { Archive.dechiffrer("autre chose", "motdepasse") }
    }
}
