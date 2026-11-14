package com.example.medication.features.medication.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.medication.features.medication.domain.entities.Medication
import com.example.medication.features.medication.domain.usecases.DeleteMedicationUseCase
import com.example.medication.features.medication.domain.usecases.GetPatientMedicationsUseCase
import com.example.medication.features.patientprofiles.domain.entities.Patient
import com.example.medication.features.patientprofiles.domain.usecases.GetPatientsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MedicationListUiState(
    val patients: List<Patient> = emptyList(),
    val selectedPatientId: String? = null,
    val medications: List<Medication> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val pendingDelete: Medication? = null
)

@HiltViewModel
class MedicationListViewModel @Inject constructor(
    private val getPatients: GetPatientsUseCase,
    private val getMedications: GetPatientMedicationsUseCase,
    private val deleteMedication: DeleteMedicationUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(MedicationListUiState())
    val uiState: StateFlow<MedicationListUiState> = _uiState.asStateFlow()

    /** Se llama cada vez que la pantalla aparece (p. ej. al volver de agregar un medicamento). */
    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            getPatients()
                .onSuccess { patients ->
                    val selected = _uiState.value.selectedPatientId
                        ?.takeIf { id -> patients.any { it.id == id } }
                        ?: patients.firstOrNull()?.id
                    _uiState.update { it.copy(patients = patients, selectedPatientId = selected) }
                    if (selected != null) {
                        loadMedications(selected)
                    } else {
                        _uiState.update { it.copy(medications = emptyList(), isLoading = false) }
                    }
                }
                .onFailure { e -> _uiState.update { it.copy(isLoading = false, error = e.message) } }
        }
    }

    fun onPatientSelected(id: String) {
        _uiState.update { it.copy(selectedPatientId = id, isLoading = true, error = null) }
        viewModelScope.launch { loadMedications(id) }
    }

    fun onDeleteRequest(medication: Medication) = _uiState.update { it.copy(pendingDelete = medication) }

    fun onDismissDelete() = _uiState.update { it.copy(pendingDelete = null) }

    fun onConfirmDelete() {
        val medication = _uiState.value.pendingDelete ?: return
        _uiState.update { it.copy(pendingDelete = null, isLoading = true) }
        viewModelScope.launch {
            deleteMedication(medication.id)
                .onSuccess { loadMedications(medication.patientId) }
                .onFailure { e -> _uiState.update { it.copy(isLoading = false, error = e.message) } }
        }
    }

    private suspend fun loadMedications(patientId: String) {
        getMedications(patientId)
            .onSuccess { list -> _uiState.update { it.copy(medications = list, isLoading = false) } }
            .onFailure { e -> _uiState.update { it.copy(isLoading = false, error = e.message) } }
    }
}
