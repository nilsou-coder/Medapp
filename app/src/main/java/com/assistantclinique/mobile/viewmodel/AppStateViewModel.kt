package com.assistantclinique.mobile.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.assistantclinique.mobile.data.db.entities.PatientEntity
import com.assistantclinique.mobile.data.repository.PatientRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

const val MAX_PATIENTS = 50

/**
 * État global de l'app : équivalent du store Zustand demandé dans la synthèse.
 * Permet de basculer instantanément entre fiches (mode MASCAL) sans recharger
 * depuis la DB à chaque bascule : les fiches ouvertes restent en mémoire.
 */
class AppStateViewModel(private val repository: PatientRepository) : ViewModel() {

    private val _activePatientId = MutableStateFlow<String?>(null)
    val activePatientId: StateFlow<String?> = _activePatientId.asStateFlow()

    private val _openPatients = MutableStateFlow<List<PatientEntity>>(emptyList())
    val openPatients: StateFlow<List<PatientEntity>> = _openPatients.asStateFlow()

    init {
        viewModelScope.launch {
            repository.observeAllPatients().collect { patients ->
                _openPatients.value = patients
                if (_activePatientId.value == null && patients.isNotEmpty()) {
                    _activePatientId.value = patients.first().id
                }
            }
        }
    }

    fun switchTo(patientId: String) {
        _activePatientId.value = patientId
    }

    /**
     * Crée OU met à jour une fiche (upsert). La limite de MAX_PATIENTS ne
     * s'applique qu'à une vraie nouvelle fiche — sinon la modification d'une
     * fiche existante (ex: depuis PatientRecordScreen) serait bloquée à tort
     * une fois la limite atteinte.
     */
    fun upsertPatient(patient: PatientEntity): Result<Unit> {
        val isNewPatient = _openPatients.value.none { it.id == patient.id }
        if (isNewPatient && _openPatients.value.size >= MAX_PATIENTS) {
            return Result.failure(IllegalStateException("Limite de $MAX_PATIENTS fiches atteinte."))
        }
        viewModelScope.launch {
            repository.savePatient(patient)
            _activePatientId.value = patient.id
        }
        return Result.success(Unit)
    }

    fun lockPatient(patientId: String, untilEpochMs: Long) {
        viewModelScope.launch { repository.lockPatient(patientId, untilEpochMs) }
    }
}
