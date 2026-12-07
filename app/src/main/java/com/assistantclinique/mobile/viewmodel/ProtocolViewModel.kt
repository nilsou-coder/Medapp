package com.assistantclinique.mobile.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.assistantclinique.mobile.data.db.entities.ProtocolEntity
import com.assistantclinique.mobile.data.protocol.ProtocolValidationError
import com.assistantclinique.mobile.data.repository.ProtocolRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProtocolViewModel(private val repository: ProtocolRepository) : ViewModel() {
    val protocols: StateFlow<List<ProtocolEntity>> =
        repository.observeAll().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun save(protocol: ProtocolEntity, onResult: (List<ProtocolValidationError>) -> Unit) {
        viewModelScope.launch { onResult(repository.save(protocol)) }
    }
}
