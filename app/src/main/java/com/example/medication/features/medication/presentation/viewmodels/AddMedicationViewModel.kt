package com.example.medication.features.medication.presentation.viewmodels

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.medication.core.hardware.domain.PhotoCapture
import com.example.medication.features.medication.domain.entities.NewMedication
import com.example.medication.features.medication.domain.entities.NewSchedule
import com.example.medication.features.medication.domain.usecases.CreateMedicationUseCase
import com.example.medication.features.patientprofiles.domain.entities.Patient
import com.example.medication.features.patientprofiles.domain.usecases.GetPatientsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale
import javax.inject.Inject

data class ScheduleForm(
    val time: String,        // "HH:mm"
    val days: Set<Int>       // 0 = domingo ... 6 = sábado
)

data class AddMedicationUiState(
    val patients: List<Patient> = emptyList(),
    val patientId: String? = null,
    val name: String = "",
    val dosage: String = "",
    val instructions: String = "",
    val startDate: String = "",
    val endDate: String = "",
    val schedules: List<ScheduleForm> = emptyList(),
    val photo: ByteArray? = null,
    val isLoadingPatients: Boolean = true,
    val isProcessingPhoto: Boolean = false,
    val isSaving: Boolean = false,
    val error: String? = null,
    val isSaved: Boolean = false
)

@HiltViewModel
class AddMedicationViewModel @Inject constructor(
    private val getPatients: GetPatientsUseCase,
    private val createMedication: CreateMedicationUseCase,
    private val photoCapture: PhotoCapture
) : ViewModel() {

    private var pendingPhotoUri: Uri? = null

    private val _uiState = MutableStateFlow(AddMedicationUiState(startDate = today()))
    val uiState: StateFlow<AddMedicationUiState> = _uiState.asStateFlow()

    init {
        loadPatients()
    }

    private fun loadPatients() {
        viewModelScope.launch {
            getPatients()
                .onSuccess { list ->
                    _uiState.update {
                        it.copy(patients = list, patientId = it.patientId ?: list.firstOrNull()?.id, isLoadingPatients = false)
                    }
                }
                .onFailure { e ->
                    _uiState.update { it.copy(isLoadingPatients = false, error = e.message) }
                }
        }
    }

    // ---------- campos ----------
    fun onPatientSelected(id: String) = _uiState.update { it.copy(patientId = id, error = null) }
    fun onNameChange(value: String) = _uiState.update { it.copy(name = value, error = null) }
    fun onDosageChange(value: String) = _uiState.update { it.copy(dosage = value, error = null) }
    fun onInstructionsChange(value: String) = _uiState.update { it.copy(instructions = value, error = null) }
    fun onStartDatePicked(value: String) = _uiState.update { it.copy(startDate = value, error = null) }
    fun onEndDatePicked(value: String) = _uiState.update { it.copy(endDate = value, error = null) }
    fun onClearEndDate() = _uiState.update { it.copy(endDate = "") }

    // ---------- horarios ----------
    fun onAddSchedule(time: String) = _uiState.update { state ->
        if (state.schedules.any { it.time == time }) {
            state.copy(error = "Ya agregaste un horario a las $time")
        } else {
            val all = (0..6).toSet() // por defecto, todos los días
            state.copy(schedules = (state.schedules + ScheduleForm(time, all)).sortedBy { it.time }, error = null)
        }
    }

    fun onRemoveSchedule(index: Int) = _uiState.update { state ->
        state.copy(schedules = state.schedules.filterIndexed { i, _ -> i != index })
    }

    fun onToggleDay(index: Int, day: Int) = _uiState.update { state ->
        state.copy(
            schedules = state.schedules.mapIndexed { i, schedule ->
                if (i != index) schedule
                else schedule.copy(days = if (day in schedule.days) schedule.days - day else schedule.days + day)
            },
            error = null
        )
    }

    // ---------- cámara ----------
    /** Crea el archivo temporal donde la cámara guarda la foto. */
    fun preparePhotoUri(): Uri = photoCapture.createPhotoUri().also { pendingPhotoUri = it }

    fun onPhotoResult(success: Boolean) {
        val uri = pendingPhotoUri ?: return
        pendingPhotoUri = null
        if (!success) return

        viewModelScope.launch {
            _uiState.update { it.copy(isProcessingPhoto = true, error = null) }
            val bytes = photoCapture.processPhoto(uri)
            _uiState.update {
                if (bytes != null) it.copy(photo = bytes, isProcessingPhoto = false)
                else it.copy(isProcessingPhoto = false, error = "No se pudo procesar la foto")
            }
        }
    }

    fun onRemovePhoto() = _uiState.update { it.copy(photo = null) }

    // ---------- guardar ----------
    fun onSaveClick() {
        val state = _uiState.value
        if (state.isSaving || state.isProcessingPhoto) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, error = null) }
            createMedication(
                NewMedication(
                    patientId = state.patientId.orEmpty(),
                    name = state.name,
                    description = null,
                    dosage = state.dosage,
                    instructions = state.instructions.trim().ifBlank { null },
                    photo = state.photo,
                    startDate = state.startDate,
                    endDate = state.endDate.ifBlank { null },
                    schedules = state.schedules.map { NewSchedule(it.time, it.days.sorted()) }
                )
            )
                .onSuccess { _uiState.update { it.copy(isSaving = false, isSaved = true) } }
                .onFailure { e ->
                    _uiState.update { it.copy(isSaving = false, error = e.message ?: "No se pudo guardar el medicamento") }
                }
        }
    }

    private fun today(): String {
        val c = Calendar.getInstance()
        return String.format(
            Locale.US, "%04d-%02d-%02d",
            c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH)
        )
    }
}
