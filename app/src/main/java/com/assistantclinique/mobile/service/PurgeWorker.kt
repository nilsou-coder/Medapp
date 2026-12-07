package com.assistantclinique.mobile.service

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.assistantclinique.mobile.data.db.AppDatabase
import com.assistantclinique.mobile.data.repository.PatientRepository

/**
 * Tâche périodique (WorkManager) : purge les fiches patients dont le TTL est
 * dépassé et qui ne sont pas verrouillées. À planifier toutes les 15-30 min
 * depuis AssistantCliniqueApp via WorkManager.enqueueUniquePeriodicWork.
 */
class PurgeWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val dao = AppDatabase.get(applicationContext).patientDao()
        val repository = PatientRepository(dao)
        val purgedCount = repository.purgeExpired()
        return Result.success()
    }
}
