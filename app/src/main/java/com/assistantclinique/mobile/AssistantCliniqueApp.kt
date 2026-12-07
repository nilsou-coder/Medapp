package com.assistantclinique.mobile

import android.app.Application
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.assistantclinique.mobile.service.PurgeWorker
import java.util.concurrent.TimeUnit

class AssistantCliniqueApp : Application() {
    override fun onCreate() {
        super.onCreate()
        val purgeRequest = PeriodicWorkRequestBuilder<PurgeWorker>(30, TimeUnit.MINUTES).build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "patient_ttl_purge",
            androidx.work.ExistingPeriodicWorkPolicy.KEEP,
            purgeRequest,
        )
    }
}
