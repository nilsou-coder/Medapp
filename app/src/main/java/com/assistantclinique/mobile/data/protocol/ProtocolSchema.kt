package com.assistantclinique.mobile.data.protocol

import kotlinx.serialization.Serializable

/**
 * Schéma structuré du contenu JSON stocké dans ProtocolEntity.stepsJson.
 * Permet de modéliser aussi bien un protocole de société savante qu'un
 * protocole local modifié par l'utilisateur, avec une structure commune.
 */
@Serializable
data class ProtocolSteps(
    val steps: List<ProtocolStep>,
    val alertThresholds: List<AlertThreshold> = emptyList(),
    val scoreRefs: List<String> = emptyList(), // ids de scores cliniques associés (ex: "glasgow")
)

@Serializable
data class ProtocolStep(
    val order: Int,
    val title: String,
    val instruction: String,
    val isConditional: Boolean = false,
    val conditionDescription: String? = null, // texte libre v1 (ex: "si SpO2 < 90%")
)

@Serializable
data class AlertThreshold(
    val parameterCode: String, // ex: code de constante (doit correspondre à TimelineEventEntity.code)
    val comparator: ThresholdComparator,
    val value: Double,
    val severity: Severity,
    val message: String,
)

@Serializable
enum class ThresholdComparator { LT, LTE, GT, GTE, EQ }

@Serializable
enum class Severity { INFO, ALERTE, CRITIQUE }

sealed class ProtocolValidationError(val message: String) {
    data class JsonMalformed(val details: String) : ProtocolValidationError("JSON invalide : $details")
    object NoSteps : ProtocolValidationError("Le protocole ne contient aucune étape.")
    data class DuplicateOrder(val order: Int) : ProtocolValidationError("Ordre d'étape dupliqué : $order")
    data class ConditionalWithoutDescription(val stepTitle: String) :
        ProtocolValidationError("Étape conditionnelle sans description de condition : $stepTitle")
    data class InvalidThreshold(val parameterCode: String) :
        ProtocolValidationError("Seuil d'alerte invalide pour le paramètre : $parameterCode")
}

data class TriggeredAlert(val threshold: AlertThreshold, val observedValue: Double)

/**
 * Évalue les seuils d'un protocole contre les dernières valeurs connues
 * (une valeur par code de paramètre — la plus récente). Ne fait aucune
 * hypothèse clinique au-delà de la comparaison numérique définie.
 */
object AlertEvaluator {
    fun evaluate(thresholds: List<AlertThreshold>, latestValuesByCode: Map<String, Double>): List<TriggeredAlert> =
        thresholds.mapNotNull { threshold ->
            val observed = latestValuesByCode[threshold.parameterCode] ?: return@mapNotNull null
            val triggered = when (threshold.comparator) {
                ThresholdComparator.LT -> observed < threshold.value
                ThresholdComparator.LTE -> observed <= threshold.value
                ThresholdComparator.GT -> observed > threshold.value
                ThresholdComparator.GTE -> observed >= threshold.value
                ThresholdComparator.EQ -> observed == threshold.value
            }
            if (triggered) TriggeredAlert(threshold, observed) else null
        }
}

object ProtocolValidator {
    /**
     * Valide un protocole brut (JSON) avant enregistrement.
     * Ne lève jamais d'exception : retourne la liste des erreurs (vide = valide).
     */
    fun validate(json: String): List<ProtocolValidationError> {
        val parsed = try {
            kotlinx.serialization.json.Json { ignoreUnknownKeys = true }
                .decodeFromString(ProtocolSteps.serializer(), json)
        } catch (e: Exception) {
            return listOf(ProtocolValidationError.JsonMalformed(e.message ?: "erreur inconnue"))
        }
        return validateParsed(parsed)
    }

    fun validateParsed(protocol: ProtocolSteps): List<ProtocolValidationError> {
        val errors = mutableListOf<ProtocolValidationError>()

        if (protocol.steps.isEmpty()) errors += ProtocolValidationError.NoSteps

        protocol.steps.groupBy { it.order }
            .filter { it.value.size > 1 }
            .keys
            .forEach { errors += ProtocolValidationError.DuplicateOrder(it) }

        protocol.steps.filter { it.isConditional && it.conditionDescription.isNullOrBlank() }
            .forEach { errors += ProtocolValidationError.ConditionalWithoutDescription(it.title) }

        protocol.alertThresholds.filter { it.parameterCode.isBlank() }
            .forEach { errors += ProtocolValidationError.InvalidThreshold(it.parameterCode) }

        return errors
    }
}
