package com.example.medication.features.home.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.medication.core.network.ApiException
import com.example.medication.features.auth.domain.usecases.GetCurrentCaregiverUseCase
import com.example.medication.features.auth.domain.usecases.LogoutUseCase
import com.example.medication.features.home.domain.entitie.CaregiverMenuItem
import com.example.medication.features.home.domain.usecases.GetCaregiverHomeOptionsUseCase
import com.example.medication.features.medication.domain.usecases.GetUpcomingDosesUseCase
import com.example.medication.features.medication.domain.usecases.UpcomingDose
import com.example.medication.features.patientprofiles.domain.entities.Patient
import com.example.medication.features.patientprofiles.domain.usecases.GetPatientsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CaregiverHomeUiState(
    val caregiverName: String = "",
    val menuItems: List<CaregiverMenuItem> = emptyList(),
    val patients: List<Patient> = emptyList(),
    val isLoadingPatients: Boolean = false,
    val patientsError: String? = null,
    val upcomingDoses: List<UpcomingDose> = emptyList(),
    val isLoadingUpcoming: Boolean = false,
    val sessionExpired: Boolean = false,
    val loggedOut: Boolean = false
) {
    val shouldLeave: Boolean get() = sessionExpired || loggedOut
}

@HiltViewModel
class CaregiverHomeViewModel @Inject constructor(
    private val getCurrentCaregiver: GetCurrentCaregiverUseCase,
    private val getHomeOptions: GetCaregiverHomeOptionsUseCase,
    private val getPatients: GetPatientsUseCase,
    private val getUpcomingDoses: GetUpcomingDosesUseCase,
    private val logoutUseCase: LogoutUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        CaregiverHomeUiState(
            caregiverName = getCurrentCaregiver.cachedName().orEmpty(),
            menuItems = getHomeOptions()
        )
    )
    val uiState: StateFlow<CaregiverHomeUiState> = _uiState.asStateFlow()

    init {
        validateSession()
    }

    // Confirma con el backend que el JWT sigue vigente.
    // Sin red se conserva la sesión y el nombre guardado.
    private fun validateSession() {
        viewModelScope.launch {
            getCurrentCaregiver()
                .onSuccess { caregiver ->
                    _uiState.update { it.copy(caregiverName = caregiver.name) }
                }
                .onFailure { error ->
                    if (error is ApiException && error.code == 401) {
                        _uiState.update { it.copy(sessionExpired = true) }
                    }
                }
        }
    }

    /** Se llama cada vez que el home entra en pantalla (p. ej. al volver de crear un paciente). */
    fun refreshPatients() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingPatients = true, patientsError = null) }
            getPatients()
                .onSuccess { list ->
                    _uiState.update { it.copy(patients = list, isLoadingPatients = false, isLoadingUpcoming = true) }
                    // Próximos medicamentos de todos los pacientes
                    val doses = getUpcomingDoses(list)
                    _uiState.update { it.copy(upcomingDoses = doses, isLoadingUpcoming = false) }
                }
                .onFailure { error ->
                    if (error is ApiException && error.code == 401) {
                        _uiState.update { it.copy(isLoadingPatients = false, sessionExpired = true) }
                    } else {
                        _uiState.update {
                            it.copy(isLoadingPatients = false, patientsError = error.message)
                        }
                    }
                }
        }
    }

    fun onLogout() {
        logoutUseCase()
        _uiState.update { it.copy(loggedOut = true) }
    }
}
