package com.assistantclinique.mobile.data.db.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Protocole de société savante OU protocole local modifiable par l'utilisateur.
 * Le contenu structuré (étapes, seuils, doses) est stocké en JSON dans `stepsJson`
 * pour rester flexible sans migration de schéma à chaque nouveau protocole ;
 * un moteur de validation de schéma côté app en garantit la cohérence.
 */
@Entity(tableName = "protocols")
data class ProtocolEntity(
    @PrimaryKey val id: String,
    val name: String,
    val source: ProtocolSource,
    val version: String?,
    val stepsJson: String,       // étapes, scores, seuils d'alerte
    val isUserModified: Boolean = false,
    val baseProtocolId: String?, // si dérivé d'un protocole officiel modifié localement
    val updatedAtEpochMs: Long,
)

enum class ProtocolSource { SOCIETE_SAVANTE, LOCAL }
