package com.assistantclinique.mobile.data.protocol

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AlertEvaluatorTest {

    private val spo2Bas = AlertThreshold(
        parameterCode = "SPO2", comparator = ThresholdComparator.LT, value = 90.0,
        severity = Severity.CRITIQUE, message = "SpO2 critique",
    )
    private val fcHaute = AlertThreshold(
        parameterCode = "FC", comparator = ThresholdComparator.GTE, value = 140.0,
        severity = Severity.ALERTE, message = "Tachycardie",
    )

    @Test
    fun `seuil declenche quand la valeur observee le depasse`() {
        val alerts = AlertEvaluator.evaluate(listOf(spo2Bas), mapOf("SPO2" to 85.0))
        assertEquals(1, alerts.size)
        assertEquals(85.0, alerts.first().observedValue, 0.0)
    }

    @Test
    fun `seuil non declenche quand la valeur est dans la norme`() {
        val alerts = AlertEvaluator.evaluate(listOf(spo2Bas), mapOf("SPO2" to 98.0))
        assertTrue(alerts.isEmpty())
    }

    @Test
    fun `parametre absent des valeurs connues n'est jamais declenche`() {
        val alerts = AlertEvaluator.evaluate(listOf(spo2Bas), emptyMap())
        assertTrue(alerts.isEmpty())
    }

    @Test
    fun `comparateur GTE declenche a l'egalite`() {
        val alerts = AlertEvaluator.evaluate(listOf(fcHaute), mapOf("FC" to 140.0))
        assertEquals(1, alerts.size)
    }

    @Test
    fun `plusieurs seuils sont evalues independamment`() {
        val alerts = AlertEvaluator.evaluate(listOf(spo2Bas, fcHaute), mapOf("SPO2" to 99.0, "FC" to 150.0))
        assertEquals(1, alerts.size)
        assertEquals("FC", alerts.first().threshold.parameterCode)
    }
}
