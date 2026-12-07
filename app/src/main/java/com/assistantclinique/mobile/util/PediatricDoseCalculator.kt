package com.assistantclinique.mobile.util

import kotlinx.serialization.Serializable
import kotlin.math.min

/**
 * ⚠️ IMPORTANT — LIRE AVANT TOUTE UTILISATION CLINIQUE ⚠️
 *
 * Ce fichier fournit uniquement le MOTEUR DE CALCUL (formules mg/kg → dose,
 * débit de perfusion, bornage à la dose adulte max). Il ne contient AUCUNE
 * donnée de posologie réelle : `DrugReference.SAMPLE_DRUGS` est un jeu
 * d'exemples fictifs à but de test d'intégration uniquement (valeurs
 * arbitraires, à ne jamais afficher à un soignant).
 *
 * Avant toute mise en service :
 *  - La table de médicaments doit être alimentée et vérifiée par un
 *    pharmacien/médecin à partir de sources officielles (RCP/Vidal,
 *    protocoles de la société savante concernée, recommandations du
 *    service de santé des armées pour un usage HIA).
 *  - Chaque entrée doit être revue et son origine/source tracée
 *    (champ `sourceReference`).
 *  - Aucune valeur générée par une IA ne doit entrer dans cette table sans
 *    validation humaine qualifiée.
 */
object PediatricDoseCalculator {

    @Serializable
    data class DrugDoseReference(
        val drugId: String,
        val displayName: String,
        val doseMgPerKg: Double,
        val maxSingleDoseMg: Double?,
        val minAgeMonths: Int?,
        val concentrationMgPerMl: Double?, // pour calcul de débit
        val sourceReference: String,       // obligatoire : traçabilité de la donnée
        val isVerifiedByClinician: Boolean,
    )

    data class DoseResult(
        val drugId: String,
        val computedDoseMg: Double,
        val wasCappedByMaxDose: Boolean,
        val volumeMl: Double?,
        val warnings: List<String>,
    )

    /**
     * Calcule la dose pour un patient donné. Refuse de calculer si le
     * médicament n'est pas marqué `isVerifiedByClinician = true`, pour éviter
     * qu'une donnée non vérifiée soit utilisée en situation réelle.
     */
    fun computeDose(
        drug: DrugDoseReference,
        weightKg: Double,
        weightIsEstimated: Boolean,
        ageMonths: Int?,
    ): Result<DoseResult> {
        if (!drug.isVerifiedByClinician) {
            return Result.failure(
                IllegalStateException("Médicament '${drug.displayName}' non vérifié cliniquement — calcul bloqué.")
            )
        }
        val warnings = mutableListOf<String>()
        if (weightIsEstimated) warnings += "Poids estimé (non mesuré) — vérifier dès que possible."
        drug.minAgeMonths?.let { minAge ->
            if (ageMonths != null && ageMonths < minAge) {
                warnings += "Âge inférieur à l'âge minimal documenté pour ce médicament (${minAge} mois)."
            }
        }

        val rawDose = drug.doseMgPerKg * weightKg
        val cappedDose = drug.maxSingleDoseMg?.let { min(rawDose, it) } ?: rawDose
        val wasCapped = drug.maxSingleDoseMg != null && rawDose > drug.maxSingleDoseMg

        val volumeMl = drug.concentrationMgPerMl?.let { cappedDose / it }

        return Result.success(
            DoseResult(
                drugId = drug.drugId,
                computedDoseMg = cappedDose,
                wasCappedByMaxDose = wasCapped,
                volumeMl = volumeMl,
                warnings = warnings,
            )
        )
    }

    /** Débit de perfusion en mL/h à partir d'un volume total et d'une durée. */
    fun infusionRateMlPerHour(volumeMl: Double, durationMinutes: Double): Double =
        volumeMl / (durationMinutes / 60.0)

    object DrugReference {
        /**
         * Exemples FICTIFS pour tests d'intégration uniquement.
         * `isVerifiedByClinician = false` : computeDose() les refusera donc
         * tant qu'un clinicien n'a pas remplacé ces valeurs et basculé le flag.
         */
        val SAMPLE_DRUGS = listOf(
            DrugDoseReference(
                drugId = "EXEMPLE_FICTIF_A",
                displayName = "[Exemple fictif — à remplacer]",
                doseMgPerKg = 0.0,
                maxSingleDoseMg = null,
                minAgeMonths = null,
                concentrationMgPerMl = null,
                sourceReference = "AUCUNE — placeholder de développement",
                isVerifiedByClinician = false,
            )
        )
    }
}
