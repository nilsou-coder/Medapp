package com.assistantclinique.mobile.data.repository

import com.assistantclinique.mobile.data.db.dao.ProtocolDao
import com.assistantclinique.mobile.data.db.entities.ProtocolEntity
import com.assistantclinique.mobile.data.protocol.ProtocolValidationError
import com.assistantclinique.mobile.data.protocol.ProtocolValidator
import kotlinx.coroutines.flow.Flow

class ProtocolRepository(private val dao: ProtocolDao) {
    fun observeAll(): Flow<List<ProtocolEntity>> = dao.observeAll()

    /** Valide le JSON avant d'enregistrer ; refuse si invalide. */
    suspend fun save(protocol: ProtocolEntity): List<ProtocolValidationError> {
        val errors = ProtocolValidator.validate(protocol.stepsJson)
        if (errors.isEmpty()) dao.upsert(protocol)
        return errors
    }
}
