package com.assistantclinique.mobile.data.repository

import com.assistantclinique.mobile.data.db.dao.DrugDao
import com.assistantclinique.mobile.data.db.entities.DrugEntity
import com.assistantclinique.mobile.util.PediatricDoseCalculator.DrugDoseReference
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json

sealed class DrugImportError(val message: String) {
    data class JsonMalformed(val details: String) : DrugImportError("JSON invalide : $details")
    object MissingSourceReference : DrugImportError(
        "Le champ sourceReference est obligatoire (traçabilité de la donnée)."
    )
}

/**
 * Stocke les médicaments importés et les expose déjà désérialisés. Ne lève
 * jamais `isVerifiedByClinician` elle-même : cette valeur vient uniquement
 * du JSON importé — voir PediatricDoseCalculator pour la raison.
 */
class DrugRepository(private val dao: DrugDao) {

    fun observeAll(): Flow<List<DrugDoseReference>> = dao.observeAll().map { entities ->
        entities.mapNotNull { entity ->
            runCatching { Json { ignoreUnknownKeys = true }.decodeFromString(DrugDoseReference.serializer(), entity.dataJson) }
                .getOrNull()
        }
    }

    /** Importe un unique médicament (un objet JSON DrugDoseReference). */
    suspend fun importOne(json: String): DrugImportError? {
        val drug = try {
            Json { ignoreUnknownKeys = true }.decodeFromString(DrugDoseReference.serializer(), json)
        } catch (e: Exception) {
            return DrugImportError.JsonMalformed(e.message ?: "erreur inconnue")
        }
        if (drug.sourceReference.isBlank()) return DrugImportError.MissingSourceReference

        dao.upsert(
            DrugEntity(
                drugId = drug.drugId,
                displayName = drug.displayName,
                dataJson = json,
                isVerifiedByClinician = drug.isVerifiedByClinician,
                importedAtEpochMs = System.currentTimeMillis(),
            )
        )
        return null
    }

    /** Importe une liste de médicaments (tableau JSON) ; retourne les erreurs par index. */
    suspend fun importMany(jsonArray: String): Map<Int, DrugImportError> {
        val drugs = try {
            Json { ignoreUnknownKeys = true }.decodeFromString(
                kotlinx.serialization.builtins.ListSerializer(DrugDoseReference.serializer()),
                jsonArray,
            )
        } catch (e: Exception) {
            return mapOf(0 to DrugImportError.JsonMalformed(e.message ?: "erreur inconnue"))
        }

        val errors = mutableMapOf<Int, DrugImportError>()
        drugs.forEachIndexed { index, drug ->
            if (drug.sourceReference.isBlank()) {
                errors[index] = DrugImportError.MissingSourceReference
            } else {
                dao.upsert(
                    DrugEntity(
                        drugId = drug.drugId,
                        displayName = drug.displayName,
                        dataJson = Json.encodeToString(DrugDoseReference.serializer(), drug),
                        isVerifiedByClinician = drug.isVerifiedByClinician,
                        importedAtEpochMs = System.currentTimeMillis(),
                    )
                )
            }
        }
        return errors
    }
}
