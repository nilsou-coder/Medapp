package com.assistantclinique.mobile.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.assistantclinique.mobile.data.repository.DrugImportError
import com.assistantclinique.mobile.data.repository.DrugRepository
import com.assistantclinique.mobile.util.PediatricDoseCalculator.DrugDoseReference
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DrugViewModel(private val repository: DrugRepository) : ViewModel() {
    val drugs: StateFlow<List<DrugDoseReference>> =
        repository.observeAll().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun importOne(json: String, onResult: (DrugImportError?) -> Unit) {
        viewModelScope.launch { onResult(repository.importOne(json)) }
    }

    fun importMany(jsonArray: String, onResult: (Map<Int, DrugImportError>) -> Unit) {
        viewModelScope.launch { onResult(repository.importMany(jsonArray)) }
    }
}
