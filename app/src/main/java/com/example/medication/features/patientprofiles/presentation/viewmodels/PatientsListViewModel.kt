package com.example.medication.features.patientprofiles.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.medication.features.patientprofiles.domain.entities.Patient
import com.example.medication.features.patientprofiles.domain.usecases.GetPatientsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PatientsListUiState(
    val patients: List<Patient> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

@HiltViewModel
class PatientsListViewModel @Inject constructor(
    private val getPatients: GetPatientsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(PatientsListUiState())
    val uiState: StateFlow<PatientsListUiState> = _uiState.asStateFlow()

    /** Se llama cada vez que la pantalla aparece (p. ej. al volver de agregar un paciente). */
    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            getPatients()
                .onSuccess { list -> _uiState.update { it.copy(patients = list, isLoading = false) } }
                .onFailure { e -> _uiState.update { it.copy(isLoading = false, error = e.message) } }
        }
    }
}
