package com.assistantclinique.mobile.data.db.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Un médicament importé (JSON sérialisé de PediatricDoseCalculator.DrugDoseReference).
 * Le JSON est stocké tel quel plutôt que décomposé en colonnes : la source
 * de vérité reste le document importé, re-vérifiable et ré-exportable.
 */
@Entity(tableName = "drugs")
data class DrugEntity(
    @PrimaryKey val drugId: String,
    val displayName: String,
    val dataJson: String,
    val isVerifiedByClinician: Boolean, // dupliqué depuis le JSON pour filtrer/trier sans parser
    val importedAtEpochMs: Long,
)
