package com.example.medication.features.patients.presentation.viewmodels

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.medication.core.hardware.domain.QrCodeScanner
import com.example.medication.core.hardware.domain.QrScanResult
import com.example.medication.features.patients.domain.usecases.LinkDeviceUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PatientLinkUiState(
    val code: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val isLinked: Boolean = false
)

@HiltViewModel
class PatientLinkViewModel @Inject constructor(
    private val scanner: QrCodeScanner,
    private val linkDevice: LinkDeviceUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(PatientLinkUiState())
    val uiState: StateFlow<PatientLinkUiState> = _uiState.asStateFlow()

    fun onCodeChange(value: String) =
        _uiState.update {
            it.copy(code = value.uppercase().filter(Char::isLetterOrDigit).take(6), error = null)
        }

    /** [context] es el de la pantalla; solo se usa para abrir el escáner. */
    fun onScanClick(context: Context) {
        if (_uiState.value.isLoading) return

        viewModelScope.launch {
            when (val result = scanner.scan(context)) {
                is QrScanResult.Success -> link(result.value)
                QrScanResult.Cancelled -> Unit
                is QrScanResult.Failure -> _uiState.update { it.copy(error = result.message) }
            }
        }
    }

    fun onLinkClick() {
        if (_uiState.value.isLoading) return
        viewModelScope.launch { link(_uiState.value.code) }
    }

    private suspend fun link(rawInput: String) {
        _uiState.update { it.copy(isLoading = true, error = null) }
        linkDevice(rawInput)
            .onSuccess { _uiState.update { it.copy(isLoading = false, isLinked = true) } }
            .onFailure { e ->
                _uiState.update {
                    it.copy(isLoading = false, error = e.message ?: "No se pudo vincular el teléfono")
                }
            }
    }
}
