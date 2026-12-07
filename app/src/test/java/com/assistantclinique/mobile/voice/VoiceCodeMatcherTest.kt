package com.assistantclinique.mobile.voice

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertNotNull
import org.junit.Test

class VoiceCodeMatcherTest {

    @Test
    fun `reconnait la frequence cardiaque avec une valeur numerique`() {
        val match = VoiceCodeMatcher.match("fréquence cardiaque à 120")
        assertNotNull(match)
        assertEquals("FC", match!!.code.code)
        assertEquals("120", match.extractedNumericValue)
    }

    @Test
    fun `reconnait un synonyme oral courant`() {
        val match = VoiceCodeMatcher.match("le pouls est à 88")
        assertNotNull(match)
        assertEquals("FC", match!!.code.code)
    }

    @Test
    fun `ignore les accents et la casse`() {
        val match = VoiceCodeMatcher.match("SATURATION a 94 pourcent")
        assertNotNull(match)
        assertEquals("SPO2", match!!.code.code)
    }

    @Test
    fun `texte sans correspondance retourne null`() {
        assertNull(VoiceCodeMatcher.match("le patient regarde par la fenêtre"))
    }

    @Test
    fun `code non numerique n'extrait pas de valeur`() {
        val match = VoiceCodeMatcher.match("pose d'un garrot au bras droit")
        assertNotNull(match)
        assertEquals("GARROT", match!!.code.code)
        assertNull(match.extractedNumericValue)
    }
}
