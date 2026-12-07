package com.assistantclinique.mobile.data.repository

import com.assistantclinique.mobile.data.db.dao.PatientDao
import com.assistantclinique.mobile.data.db.entities.PatientEntity
import kotlinx.coroutines.flow.Flow

class PatientRepository(private val patientDao: PatientDao) {
    fun observeAllPatients(): Flow<List<PatientEntity>> = patientDao.observeAll()

    suspend fun savePatient(patient: PatientEntity) = patientDao.upsert(patient)

    suspend fun lockPatient(patientId: String, untilEpochMs: Long) {
        val patient = patientDao.getById(patientId) ?: return
        patientDao.upsert(patient.copy(lockedUntilEpochMs = untilEpochMs))
    }

    /** Purge les fiches dont le TTL est dépassé et qui ne sont pas verrouillées. */
    suspend fun purgeExpired(nowEpochMs: Long = System.currentTimeMillis()): Int =
        patientDao.purgeExpired(nowEpochMs)
}
