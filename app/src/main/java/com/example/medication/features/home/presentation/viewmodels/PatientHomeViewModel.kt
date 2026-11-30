package com.example.medication.features.home.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.medication.core.network.ApiException
import com.example.medication.features.medication.domain.entities.Medication
import com.example.medication.features.medication.domain.usecases.ClearLocalMedicationsUseCase
import com.example.medication.features.medication.domain.usecases.ObserveMyMedicationsUseCase
import com.example.medication.features.medication.domain.usecases.SyncMyMedicationsUseCase
import com.example.medication.features.patients.domain.usecases.GetLinkedPatientNameUseCase
import com.example.medication.features.patients.domain.usecases.RegisterPushTokenUseCase
import com.example.medication.features.patients.domain.usecases.UnlinkDeviceUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PatientHomeUiState(
    /** false = el teléfono aún no se vincula: se muestra el botón de vinculación. */
    val isLinked: Boolean = false,
    val patientName: String = "",
    /** Siempre sale de la base de datos local: se ve aunque no haya internet. */
    val medications: List<Medication> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    /** Mensaje de éxito de una sola vez (la pantalla lo muestra como Toast y lo consume). */
    val message: String? = null
) {
    val alarmCount: Int get() = medications.sumOf { med -> med.schedules.count { it.enabled } }
}

@HiltViewModel
class PatientHomeViewModel @Inject constructor(
    private val getLinkedPatientName: GetLinkedPatientNameUseCase,
    observeMyMedications: ObserveMyMedicationsUseCase,
    private val syncMyMedications: SyncMyMedicationsUseCase,
    private val clearLocalMedications: ClearLocalMedicationsUseCase,
    private val unlinkDevice: UnlinkDeviceUseCase,
    private val registerPushToken: RegisterPushTokenUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(initialState())
    val uiState: StateFlow<PatientHomeUiState> = _uiState.asStateFlow()

    private fun initialState(): PatientHomeUiState {
        val name = getLinkedPatientName()
        return PatientHomeUiState(isLinked = name != null, patientName = name.orEmpty())
    }

    init {
        // La lista que se ve en pantalla es la copia guardada en el teléfono
        viewModelScope.launch {
            observeMyMedications().collect { list ->
                _uiState.update { it.copy(medications = list) }
            }
        }
    }

    /** Descarga lo último del cuidador, lo guarda en el teléfono y reprograma las alarmas. */
    fun refresh(manual: Boolean = false) {
        val name = getLinkedPatientName()
        if (name == null) {
            _uiState.update { it.copy(isLinked = false, isLoading = false) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLinked = true, patientName = name, isLoading = true, error = null) }
            syncMyMedications()
                .onSuccess {
                    _uiState.update {
                        it.copy(isLoading = false, message = if (manual) "Medicamentos actualizados" else null)
                    }
                    // Teléfonos vinculados antes de Firebase: les registra su token (sin avisar si falla)
                    registerPushToken()
                }
                .onFailure { error ->
                    if (error is ApiException && error.code == 401) {
                        // El cuidador eliminó al paciente: se borra todo y se apagan las alarmas
                        unlinkAndClear("Tu cuidador desvinculó este teléfono.")
                    } else {
                        // Sin internet se siguen viendo (y sonando) los medicamentos ya guardados
                        _uiState.update { it.copy(isLoading = false, error = error.message) }
                    }
                }
        }
    }

    fun onUnlink() {
        viewModelScope.launch { unlinkAndClear(null) }
    }

    private suspend fun unlinkAndClear(message: String?) {
        unlinkDevice()
        clearLocalMedications()
        _uiState.update {
            PatientHomeUiState(
                isLinked = false,
                error = message,
                message = if (message == null) "Teléfono desvinculado correctamente" else null
            )
        }
    }

    fun onMessageShown() = _uiState.update { it.copy(message = null) }
}
