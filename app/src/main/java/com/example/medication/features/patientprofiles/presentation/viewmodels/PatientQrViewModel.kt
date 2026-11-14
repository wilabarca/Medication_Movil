package com.example.medication.features.patientprofiles.presentation.viewmodels

import android.graphics.Bitmap
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.medication.core.hardware.domain.LinkQrPayload
import com.example.medication.core.hardware.domain.QrCodeGenerator
import com.example.medication.features.patientprofiles.domain.entities.Patient
import com.example.medication.features.patientprofiles.domain.usecases.GenerateLinkCodeUseCase
import com.example.medication.features.patientprofiles.domain.usecases.GetPatientUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PatientQrUiState(
    val patient: Patient? = null,
    val code: String? = null,
    val qr: Bitmap? = null,
    val isLoading: Boolean = true,
    val error: String? = null,
    /** true cuando un teléfono acaba de escanear el QR de esta pantalla. */
    val isLinked: Boolean = false
)

@HiltViewModel
class PatientQrViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getPatient: GetPatientUseCase,
    private val generateLinkCode: GenerateLinkCodeUseCase,
    private val qrGenerator: QrCodeGenerator
) : ViewModel() {

    // Argumento de navegación: patient_qr/{patientId}
    private val patientId: String = checkNotNull(savedStateHandle["patientId"])

    private val _uiState = MutableStateFlow(PatientQrUiState())
    val uiState: StateFlow<PatientQrUiState> = _uiState.asStateFlow()

    init {
        generate()
        watchLinkStatus()
    }

    fun onRegenerate() = generate()

    // Pide el código al backend y dibuja el QR en el teléfono
    private fun generate() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            generateLinkCode(patientId)
                .onSuccess { code ->
                    val bitmap = qrGenerator.generate(LinkQrPayload.encode(code))
                    _uiState.update { it.copy(isLoading = false, code = code, qr = bitmap) }
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(isLoading = false, error = e.message ?: "No se pudo generar el código")
                    }
                }
        }
    }

    // Consulta al backend cada 3 s: si aumenta el número de teléfonos vinculados,
    // el paciente acaba de escanear el QR. Se detiene al cerrar la pantalla.
    private fun watchLinkStatus() {
        viewModelScope.launch {
            var baseline: Int? = null
            while (true) {
                getPatient(patientId).onSuccess { patient ->
                    _uiState.update { it.copy(patient = patient) }
                    val base = baseline
                    if (base == null) {
                        baseline = patient.linkedDevices
                    } else if (patient.linkedDevices > base) {
                        _uiState.update { it.copy(isLinked = true) }
                        return@launch
                    }
                }
                delay(POLL_INTERVAL_MS)
            }
        }
    }

    private companion object {
        const val POLL_INTERVAL_MS = 3_000L
    }
}
