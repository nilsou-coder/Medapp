package com.assistantclinique.mobile.util

import com.assistantclinique.mobile.util.PediatricDoseCalculator.DrugDoseReference
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PediatricDoseCalculatorTest {

    private val drugVerifie = DrugDoseReference(
        drugId = "TEST_A", displayName = "Médicament test", doseMgPerKg = 10.0,
        maxSingleDoseMg = 300.0, minAgeMonths = 6, concentrationMgPerMl = 10.0,
        sourceReference = "Source de test", isVerifiedByClinician = true,
    )

    @Test
    fun `calcul refuse si le medicament n'est pas verifie cliniquement`() {
        val nonVerifie = drugVerifie.copy(isVerifiedByClinician = false)
        val result = PediatricDoseCalculator.computeDose(nonVerifie, weightKg = 20.0, weightIsEstimated = false, ageMonths = 24)
        assertTrue(result.isFailure)
    }

    @Test
    fun `dose calculee correspond a doseMgPerKg fois le poids`() {
        val result = PediatricDoseCalculator.computeDose(drugVerifie, weightKg = 20.0, weightIsEstimated = false, ageMonths = 24)
        val dose = result.getOrThrow()
        assertEquals(200.0, dose.computedDoseMg, 0.0001)
        assertEquals(false, dose.wasCappedByMaxDose)
        assertEquals(20.0, dose.volumeMl!!, 0.0001) // 200mg / 10mg/mL
    }

    @Test
    fun `dose est plafonnee a la dose maximale documentee`() {
        val result = PediatricDoseCalculator.computeDose(drugVerifie, weightKg = 40.0, weightIsEstimated = false, ageMonths = 60)
        val dose = result.getOrThrow()
        // 40kg * 10mg/kg = 400mg, plafonné à 300mg
        assertEquals(300.0, dose.computedDoseMg, 0.0001)
        assertTrue(dose.wasCappedByMaxDose)
    }

    @Test
    fun `avertissement si poids estime`() {
        val result = PediatricDoseCalculator.computeDose(drugVerifie, weightKg = 20.0, weightIsEstimated = true, ageMonths = 24)
        val dose = result.getOrThrow()
        assertTrue(dose.warnings.any { it.contains("estimé") })
    }

    @Test
    fun `avertissement si age inferieur a l'age minimal documente`() {
        val result = PediatricDoseCalculator.computeDose(drugVerifie, weightKg = 10.0, weightIsEstimated = false, ageMonths = 2)
        val dose = result.getOrThrow()
        assertTrue(dose.warnings.any { it.contains("inférieur") })
    }

    @Test
    fun `aucun avertissement quand poids mesure et age suffisant`() {
        val result = PediatricDoseCalculator.computeDose(drugVerifie, weightKg = 20.0, weightIsEstimated = false, ageMonths = 24)
        assertTrue(result.getOrThrow().warnings.isEmpty())
    }

    @Test
    fun `debit de perfusion se deduit du volume et de la duree`() {
        val rate = PediatricDoseCalculator.infusionRateMlPerHour(volumeMl = 30.0, durationMinutes = 20.0)
        assertEquals(90.0, rate, 0.0001) // 30mL sur 20min = 90mL/h
    }

    @Test
    fun `exemple fictif livre par defaut reste non verifie`() {
        assertTrue(PediatricDoseCalculator.DrugReference.SAMPLE_DRUGS.all { !it.isVerifiedByClinician })
    }
}
