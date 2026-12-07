package com.assistantclinique.mobile.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.assistantclinique.mobile.data.db.entities.EventType
import com.assistantclinique.mobile.data.db.entities.TimelineEventEntity
import com.assistantclinique.mobile.data.db.dao.TimelineDao
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class TimelineViewModel(private val timelineDao: TimelineDao) : ViewModel() {

    private val _patientId = MutableStateFlow<String?>(null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val events: StateFlow<List<TimelineEventEntity>> = _patientId
        .flatMapLatest { id -> if (id == null) flowOf(emptyList()) else timelineDao.observeForPatient(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun bindPatient(patientId: String) {
        _patientId.value = patientId
    }

    fun addEvent(
        type: EventType,
        code: String,
        value: String?,
        unit: String?,
        enteredViaVoice: Boolean = false,
    ) {
        val patientId = _patientId.value ?: return
        viewModelScope.launch {
            timelineDao.insert(
                TimelineEventEntity(
                    patientId = patientId,
                    timestampEpochMs = System.currentTimeMillis(),
                    type = type,
                    code = code,
                    value = value,
                    unit = unit,
                    enteredViaVoice = enteredViaVoice,
                )
            )
        }
    }
}
