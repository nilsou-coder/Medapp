package com.assistantclinique.mobile.util

import com.assistantclinique.mobile.data.db.entities.EventType
import com.assistantclinique.mobile.data.db.entities.TimelineEventEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ClinicalScoreEngineTest {

    private fun constante(code: String, value: String, timestamp: Long) = TimelineEventEntity(
        patientId = "p1", timestampEpochMs = timestamp, type = EventType.CONSTANTE,
        code = code, value = value, unit = null,
    )

    @Test
    fun `glasgow nul si une sous-composante manque`() {
        val events = listOf(constante("GCS_OCULAIRE", "4", 1L), constante("GCS_VERBAL", "5", 2L))
        assertNull(ClinicalScoreEngine.computeGlasgow(events))
    }

    @Test
    fun `glasgow calcule la somme des trois sous-scores`() {
        val events = listOf(
            constante("GCS_OCULAIRE", "4", 1L),
            constante("GCS_VERBAL", "5", 1L),
            constante("GCS_MOTEUR", "6", 1L),
        )
        val result = ClinicalScoreEngine.computeGlasgow(events)!!
        assertEquals(15, result.total)
        assertEquals("Léger", result.severity)
    }

    @Test
    fun `glasgow ne retient que la valeur la plus recente par sous-score`() {
        val events = listOf(
            constante("GCS_OCULAIRE", "1", 1L),
            constante("GCS_OCULAIRE", "3", 5L), // plus récente -> doit primer
            constante("GCS_VERBAL", "1", 1L),
            constante("GCS_MOTEUR", "1", 1L),
        )
        val result = ClinicalScoreEngine.computeGlasgow(events)!!
        assertEquals(3, result.ocular)
        assertEquals(5, result.total)
    }

    @Test
    fun `glasgow bas est classe grave`() {
        val events = listOf(
            constante("GCS_OCULAIRE", "1", 1L),
            constante("GCS_VERBAL", "1", 1L),
            constante("GCS_MOTEUR", "4", 1L),
        )
        val result = ClinicalScoreEngine.computeGlasgow(events)!!
        assertEquals(6, result.total)
        assertEquals("Grave (coma)", result.severity)
    }

    @Test
    fun `sample completion rate calcule la proportion de champs complets`() {
        val statuses = SampleCompletenessChecker.check(
            hasSymptomEvent = true,
            allergiesRaw = "Pénicilline",
            allergiesVerified = true,
            usualTreatmentsRaw = null,
            medicalHistoryRaw = null,
            hasLastMealEvent = false,
            hasAnyEvent = true,
        )
        // 3 champs complets sur 6 : signes, allergies, events
        assertEquals(3f / 6f, SampleCompletenessChecker.completionRate(statuses), 0.001f)
    }

    @Test
    fun `allergies renseignees mais non verifiees ne comptent pas comme completes`() {
        val statuses = SampleCompletenessChecker.check(
            hasSymptomEvent = false,
            allergiesRaw = "Pénicilline",
            allergiesVerified = false,
            usualTreatmentsRaw = null,
            medicalHistoryRaw = null,
            hasLastMealEvent = false,
            hasAnyEvent = false,
        )
        val allergies = statuses.first { it.field == SampleCompletenessChecker.SampleField.ALLERGIES }
        assertEquals(false, allergies.isComplete)
    }
}
