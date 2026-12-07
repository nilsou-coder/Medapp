package com.assistantclinique.mobile.data.db.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Fiche patient. Un identifiant léger (pas d'état civil complet) convient au
 * contexte MASCAL : on doit pouvoir créer une fiche en quelques secondes.
 */
@Entity(tableName = "patients")
data class PatientEntity(
    @PrimaryKey val id: String, // ex: "P-07" ou code de triage, généré localement
    val label: String,          // identifiant affiché (nom, matricule, ou "Inconnu 3")
    val ageYears: Int?,
    val weightKg: Double?,
    val weightIsEstimated: Boolean = false,
    val sex: Sex,
    val allergiesRaw: String?,       // texte libre, séparé par ; (v1 simple)
    val allergiesVerified: Boolean,  // booléen de vérification demandé dans la synthèse
    val medicalHistoryRaw: String?,
    val usualTreatmentsRaw: String?,
    val activeProtocolIds: String?,  // CSV d'ids de ProtocolEntity, v1 ; normaliser en table de jointure en v2
    val createdAtEpochMs: Long,
    val lockedUntilEpochMs: Long?,   // fiche "verrouillée" = exclue de la purge auto (TTL)
    val ttlEpochMs: Long,            // horodatage de purge automatique prévue
)

enum class Sex { HOMME, FEMME, INDETERMINE }
