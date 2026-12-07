package com.assistantclinique.mobile.util

import com.assistantclinique.mobile.data.db.entities.EventType
import com.assistantclinique.mobile.data.db.entities.TimelineEventEntity

/**
 * Calcule des scores cliniques standards à partir des événements de la timeline.
 * Les codes de constantes (ex: "GCS_OCULAIRE") sont ceux utilisés dans
 * TimelineEventEntity.code — à faire correspondre avec le référentiel de
 * codes de l'app (non encore défini en v1, cf. README).
 *
 * Glasgow Coma Scale : échelle clinique standard, publique, sans ambiguïté
 * de calcul (somme de 3 sous-scores 1-4 / 1-5 / 1-6).
 */
object ClinicalScoreEngine {

    data class GlasgowResult(val ocular: Int, val verbal: Int, val motor: Int) {
        val total: Int get() = ocular + verbal + motor
        val severity: String get() = when {
            total <= 8 -> "Grave (coma)"
            total <= 12 -> "Modéré"
            else -> "Léger"
        }
    }

    fun computeGlasgow(events: List<TimelineEventEntity>): GlasgowResult? {
        fun latestValue(code: String): Int? = events
            .filter { it.type == EventType.CONSTANTE && it.code == code }
            .maxByOrNull { it.timestampEpochMs }
            ?.value?.toIntOrNull()

        val ocular = latestValue("GCS_OCULAIRE") ?: return null
        val verbal = latestValue("GCS_VERBAL") ?: return null
        val motor = latestValue("GCS_MOTEUR") ?: return null
        return GlasgowResult(ocular, verbal, motor)
    }
}

/**
 * Vérification dynamique de la complétude du dossier selon le modèle SAMPLE
 * (Signes/Symptômes, Allergies, Médicaments, Passé médical, Last meal,
 * Événements précédant). Ne juge pas la pertinence clinique, seulement la
 * présence des champs — l'évaluation clinique reste humaine.
 */
object SampleCompletenessChecker {

    enum class SampleField { SIGNS_SYMPTOMS, ALLERGIES, MEDICATIONS, PAST_HISTORY, LAST_MEAL, EVENTS }

    data class SampleStatus(val field: SampleField, val isComplete: Boolean, val note: String)

    fun check(
        hasSymptomEvent: Boolean,
        allergiesRaw: String?,
        allergiesVerified: Boolean,
        usualTreatmentsRaw: String?,
        medicalHistoryRaw: String?,
        hasLastMealEvent: Boolean,
        hasAnyEvent: Boolean,
    ): List<SampleStatus> = listOf(
        SampleStatus(
            SampleField.SIGNS_SYMPTOMS,
            hasSymptomEvent,
            if (hasSymptomEvent) "Renseigné" else "Aucun symptôme consigné",
        ),
        SampleStatus(
            SampleField.ALLERGIES,
            !allergiesRaw.isNullOrBlank() && allergiesVerified,
            when {
                allergiesRaw.isNullOrBlank() -> "Non renseigné"
                !allergiesVerified -> "Renseigné mais non vérifié"
                else -> "Vérifié"
            },
        ),
        SampleStatus(
            SampleField.MEDICATIONS,
            !usualTreatmentsRaw.isNullOrBlank(),
            if (usualTreatmentsRaw.isNullOrBlank()) "Non renseigné" else "Renseigné",
        ),
        SampleStatus(
            SampleField.PAST_HISTORY,
            !medicalHistoryRaw.isNullOrBlank(),
            if (medicalHistoryRaw.isNullOrBlank()) "Non renseigné" else "Renseigné",
        ),
        SampleStatus(
            SampleField.LAST_MEAL,
            hasLastMealEvent,
            if (hasLastMealEvent) "Renseigné" else "Non renseigné",
        ),
        SampleStatus(
            SampleField.EVENTS,
            hasAnyEvent,
            if (hasAnyEvent) "Renseigné" else "Aucun événement consigné",
        ),
    )

    fun completionRate(statuses: List<SampleStatus>): Float =
        statuses.count { it.isComplete }.toFloat() / statuses.size
}
