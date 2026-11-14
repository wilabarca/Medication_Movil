package com.example.medication.features.patientprofiles.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.medication.features.patientprofiles.domain.usecases.CreatePatientUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AddPatientUiState(
    val name: String = "",
    val age: String = "",
    val gender: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val createdPatientId: String? = null
)

@HiltViewModel
class AddPatientViewModel @Inject constructor(
    private val createPatient: CreatePatientUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddPatientUiState())
    val uiState: StateFlow<AddPatientUiState> = _uiState.asStateFlow()

    fun onNameChange(value: String) = _uiState.update { it.copy(name = value, error = null) }

    fun onAgeChange(value: String) =
        _uiState.update { it.copy(age = value.filter(Char::isDigit).take(3), error = null) }

    fun onGenderChange(value: String) = _uiState.update { it.copy(gender = value, error = null) }

    fun onSaveClick() {
        val state = _uiState.value
        if (state.isLoading) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            createPatient(state.name, state.age, state.gender)
                .onSuccess { patient ->
                    _uiState.update { it.copy(isLoading = false, createdPatientId = patient.id) }
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(isLoading = false, error = e.message ?: "No se pudo guardar el paciente")
                    }
                }
        }
    }
}
