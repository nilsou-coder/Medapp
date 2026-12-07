package com.assistantclinique.mobile.data.protocol

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ProtocolValidatorTest {

    private fun step(order: Int, isConditional: Boolean = false, conditionDescription: String? = null) =
        ProtocolStep(order = order, title = "Étape $order", instruction = "Faire X", isConditional = isConditional, conditionDescription = conditionDescription)

    @Test
    fun `protocole valide ne remonte aucune erreur`() {
        val protocol = ProtocolSteps(steps = listOf(step(1), step(2)))
        assertTrue(ProtocolValidator.validateParsed(protocol).isEmpty())
    }

    @Test
    fun `protocole sans etape est rejete`() {
        val protocol = ProtocolSteps(steps = emptyList())
        val errors = ProtocolValidator.validateParsed(protocol)
        assertTrue(errors.any { it is ProtocolValidationError.NoSteps })
    }

    @Test
    fun `ordres d'etape dupliques sont detectes`() {
        val protocol = ProtocolSteps(steps = listOf(step(1), step(1)))
        val errors = ProtocolValidator.validateParsed(protocol)
        assertTrue(errors.any { it is ProtocolValidationError.DuplicateOrder && it.order == 1 })
    }

    @Test
    fun `etape conditionnelle sans description est rejetee`() {
        val protocol = ProtocolSteps(steps = listOf(step(1, isConditional = true, conditionDescription = null)))
        val errors = ProtocolValidator.validateParsed(protocol)
        assertTrue(errors.any { it is ProtocolValidationError.ConditionalWithoutDescription })
    }

    @Test
    fun `etape conditionnelle avec description est acceptee`() {
        val protocol = ProtocolSteps(steps = listOf(step(1, isConditional = true, conditionDescription = "si SpO2 moins de 90%")))
        assertTrue(ProtocolValidator.validateParsed(protocol).isEmpty())
    }

    @Test
    fun `seuil d'alerte avec code parametre vide est rejete`() {
        val threshold = AlertThreshold(parameterCode = "", comparator = ThresholdComparator.LT, value = 90.0, severity = Severity.ALERTE, message = "msg")
        val protocol = ProtocolSteps(steps = listOf(step(1)), alertThresholds = listOf(threshold))
        val errors = ProtocolValidator.validateParsed(protocol)
        assertTrue(errors.any { it is ProtocolValidationError.InvalidThreshold })
    }

    @Test
    fun `json malforme retourne une erreur sans lever d'exception`() {
        val errors = ProtocolValidator.validate("{ceci n'est pas du json valide")
        assertEquals(1, errors.size)
        assertTrue(errors.first() is ProtocolValidationError.JsonMalformed)
    }

    @Test
    fun `json bien forme est accepte`() {
        val json = """
            {"steps":[{"order":1,"title":"Évaluer","instruction":"ABCDE"}]}
        """.trimIndent()
        assertTrue(ProtocolValidator.validate(json).isEmpty())
    }
}
