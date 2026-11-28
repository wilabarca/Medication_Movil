package com.example.medication.features.patientprofiles.presentation.viewmodels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.medication.features.medication.domain.entities.Medication
import com.example.medication.features.medication.domain.usecases.GetPatientMedicationsUseCase
import com.example.medication.features.patientprofiles.domain.entities.Patient
import com.example.medication.features.patientprofiles.domain.usecases.GetPatientUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PatientDetailUiState(
    val patient: Patient? = null,
    val medications: List<Medication> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

@HiltViewModel
class PatientDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getPatient: GetPatientUseCase,
    private val getMedications: GetPatientMedicationsUseCase
) : ViewModel() {

    // Argumento de navegación: patient_detail/{patientId}
    val patientId: String = checkNotNull(savedStateHandle["patientId"])

    private val _uiState = MutableStateFlow(PatientDetailUiState())
    val uiState: StateFlow<PatientDetailUiState> = _uiState.asStateFlow()

    /** Se llama cada vez que la pantalla aparece (p. ej. al volver de agregar o editar un medicamento). */
    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            getPatient(patientId)
                .onSuccess { patient -> _uiState.update { it.copy(patient = patient) } }
                .onFailure { e -> _uiState.update { it.copy(error = e.message) } }

            getMedications(patientId)
                .onSuccess { list -> _uiState.update { it.copy(medications = list) } }
                .onFailure { e -> _uiState.update { it.copy(error = e.message) } }

            _uiState.update { it.copy(isLoading = false) }
        }
    }
}
