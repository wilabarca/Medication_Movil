package com.example.medication.features.patientprofiles.presentation.viewmodels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.medication.features.medication.domain.entities.Medication
import com.example.medication.features.medication.domain.usecases.GetPatientMedicationsUseCase
import com.example.medication.features.patientprofiles.domain.entities.Patient
import com.example.medication.features.patientprofiles.domain.usecases.DeletePatientUseCase
import com.example.medication.features.patientprofiles.domain.usecases.GetPatientUseCase
import com.example.medication.features.patientprofiles.domain.usecases.UpdatePatientUseCase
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
    val error: String? = null,
    /** true mientras se guarda la edición o se elimina al paciente. */
    val isWorking: Boolean = false,
    /** Error del diálogo de edición (se muestra dentro del diálogo). */
    val editError: String? = null,
    /** Mensaje de éxito de una sola vez (la pantalla lo muestra como Toast y lo consume). */
    val message: String? = null,
    val deleted: Boolean = false
)

@HiltViewModel
class PatientDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getPatient: GetPatientUseCase,
    private val getMedications: GetPatientMedicationsUseCase,
    private val updatePatient: UpdatePatientUseCase,
    private val deletePatient: DeletePatientUseCase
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

    /** Guarda los datos editados. [onDone] se llama solo si salió bien (para cerrar el diálogo). */
    fun onSavePatient(name: String, age: String, gender: String, onDone: () -> Unit) {
        if (_uiState.value.isWorking) return
        viewModelScope.launch {
            _uiState.update { it.copy(isWorking = true, editError = null) }
            updatePatient(patientId, name, age, gender)
                .onSuccess {
                    _uiState.update { it.copy(isWorking = false, message = "Paciente actualizado correctamente") }
                    onDone()
                    refresh()
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(isWorking = false, editError = e.message ?: "No se pudo actualizar el paciente")
                    }
                }
        }
    }

    fun onDeletePatient() {
        if (_uiState.value.isWorking) return
        viewModelScope.launch {
            _uiState.update { it.copy(isWorking = true, error = null) }
            deletePatient(patientId)
                .onSuccess {
                    _uiState.update {
                        it.copy(isWorking = false, deleted = true, message = "Paciente eliminado correctamente")
                    }
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(isWorking = false, error = e.message ?: "No se pudo eliminar el paciente")
                    }
                }
        }
    }

    fun onEditDialogOpened() = _uiState.update { it.copy(editError = null) }

    fun onMessageShown() = _uiState.update { it.copy(message = null) }
}
