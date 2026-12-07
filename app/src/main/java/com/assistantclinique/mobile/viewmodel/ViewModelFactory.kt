package com.assistantclinique.mobile.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.assistantclinique.mobile.data.db.AppDatabase
import com.assistantclinique.mobile.data.repository.DrugRepository
import com.assistantclinique.mobile.data.repository.PatientRepository
import com.assistantclinique.mobile.data.repository.ProtocolRepository

class AppViewModelFactory(private val db: AppDatabase) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when (modelClass) {
        AppStateViewModel::class.java -> AppStateViewModel(PatientRepository(db.patientDao())) as T
        TimelineViewModel::class.java -> TimelineViewModel(db.timelineDao()) as T
        ProtocolViewModel::class.java -> ProtocolViewModel(ProtocolRepository(db.protocolDao())) as T
        DrugViewModel::class.java -> DrugViewModel(DrugRepository(db.drugDao())) as T
        else -> throw IllegalArgumentException("ViewModel inconnu : $modelClass")
    }
}
