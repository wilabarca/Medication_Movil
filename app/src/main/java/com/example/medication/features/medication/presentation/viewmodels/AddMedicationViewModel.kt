package com.example.medication.features.medication.presentation.viewmodels

import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.medication.core.hardware.domain.PhotoCapture
import com.example.medication.core.util.formatTime12h
import com.example.medication.features.medication.domain.entities.NewMedication
import com.example.medication.features.medication.domain.entities.NewSchedule
import com.example.medication.features.medication.domain.usecases.CreateMedicationUseCase
import com.example.medication.features.medication.domain.usecases.GetPatientMedicationsUseCase
import com.example.medication.features.medication.domain.usecases.UpdateMedicationUseCase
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

/** Con qué días se repite el recordatorio. */
enum class Frequency(val label: String, val days: Set<Int>?) {
    EVERY_DAY("Todos los días", (0..6).toSet()),
    WEEKDAYS("Lunes a viernes", (1..5).toSet()),
    WEEKENDS("Fines de semana", setOf(0, 6)),
    CUSTOM("Días específicos", null) // los elige el cuidador
}

/** Opciones de "Presentación" (se guarda junto a la dosis, p. ej. "500 mg · Tableta"). */
val PRESENTATION_OPTIONS = listOf("Tableta", "Cápsula", "Jarabe", "Gotas", "Inyección", "Inhalador", "Pomada", "Otro")

/** Opciones de "Avisar antes": minutos -> texto. */
val ALERT_OPTIONS = listOf(
    0 to "No avisar antes",
    5 to "5 minutos antes",
    10 to "10 minutos antes",
    15 to "15 minutos antes",
    30 to "30 minutos antes",
    60 to "1 hora antes"
)

data class AddMedicationUiState(
    val patients: List<Patient> = emptyList(),
    val patientId: String? = null,
    val name: String = "",
    val dosage: String = "",
    val presentation: String = "",
    val instructions: String = "",
    val notes: String = "",
    val startDate: String = "",
    val endDate: String = "",
    // Recordatorio
    val startTime: String = "",          // "HH:mm" de la primera toma
    val frequency: Frequency = Frequency.EVERY_DAY,
    val customDays: Set<Int> = (0..6).toSet(),
    val intervalHours: String = "",      // vacío = una sola toma al día
    val alertBeforeMinutes: Int = 0,
    val schedules: List<ScheduleForm> = emptyList(),
    val photo: ByteArray? = null,
    /** true cuando se edita un medicamento existente (en vez de crear uno nuevo). */
    val isEditing: Boolean = false,
    val isLoadingMedication: Boolean = false,
    val isLoadingPatients: Boolean = true,
    val isProcessingPhoto: Boolean = false,
    val isSaving: Boolean = false,
    val error: String? = null,
    val isSaved: Boolean = false
) {
    /** Días que se aplican a los horarios nuevos según la frecuencia elegida. */
    val activeDays: Set<Int> get() = frequency.days ?: customDays
}

@HiltViewModel
class AddMedicationViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getPatients: GetPatientsUseCase,
    private val getPatientMedications: GetPatientMedicationsUseCase,
    private val createMedication: CreateMedicationUseCase,
    private val updateMedication: UpdateMedicationUseCase,
    private val photoCapture: PhotoCapture
) : ViewModel() {

    // Argumentos de navegación opcionales: add_medication?patientId=..&medicationId=..
    private val argPatientId: String? = savedStateHandle.get<String>("patientId")?.takeIf { it.isNotBlank() }
    private val medicationId: String? = savedStateHandle.get<String>("medicationId")?.takeIf { it.isNotBlank() }

    private var pendingPhotoUri: Uri? = null

    private val _uiState = MutableStateFlow(
        AddMedicationUiState(
            startDate = today(),
            patientId = argPatientId,
            isEditing = medicationId != null,
            isLoadingMedication = medicationId != null && argPatientId != null
        )
    )
    val uiState: StateFlow<AddMedicationUiState> = _uiState.asStateFlow()

    init {
        loadPatients()
        loadMedicationForEdit()
    }

    private fun loadPatients() {
        viewModelScope.launch {
            getPatients()
                .onSuccess { list ->
                    _uiState.update {
                        // Con un solo paciente se elige solo; con varios, el cuidador abre la lista
                        val preselected = it.patientId ?: list.singleOrNull()?.id
                        it.copy(patients = list, patientId = preselected, isLoadingPatients = false)
                    }
                }
                .onFailure { e ->
                    _uiState.update { it.copy(isLoadingPatients = false, error = e.message) }
                }
        }
    }

    // Modo edición: carga el medicamento y rellena el formulario
    private fun loadMedicationForEdit() {
        val id = medicationId ?: return
        val patientId = argPatientId ?: return
        viewModelScope.launch {
            getPatientMedications(patientId)
                .onSuccess { list ->
                    val medication = list.firstOrNull { it.id == id }
                    if (medication == null) {
                        _uiState.update { it.copy(isLoadingMedication = false, error = "No se encontró el medicamento") }
                    } else {
                        val schedules = medication.schedules
                            .filter { s -> s.enabled }
                            .map { s -> ScheduleForm(s.time, s.daysOfWeek.toSet()) }
                            .sortedBy { s -> s.time }
                        val sharedDays = schedules.map { it.days }.distinct().singleOrNull()
                        val frequency = Frequency.entries.firstOrNull { it.days == sharedDays } ?: Frequency.CUSTOM
                        val interval = inferIntervalHours(schedules)

                        _uiState.update {
                            it.copy(
                                patientId = medication.patientId,
                                name = medication.name,
                                dosage = medication.dosage,
                                instructions = medication.instructions.orEmpty(),
                                notes = medication.description.orEmpty(),
                                startDate = medication.startDate,
                                endDate = medication.endDate.orEmpty(),
                                photo = medication.photo,
                                alertBeforeMinutes = medication.alertBeforeMinutes,
                                schedules = schedules,
                                frequency = if (sharedDays == null) Frequency.EVERY_DAY else frequency,
                                customDays = sharedDays ?: (0..6).toSet(),
                                // Si los horarios no siguen un patrón, "Hora inicial" queda vacía para no pisarlos
                                startTime = if (schedules.size <= 1 || interval != null) schedules.firstOrNull()?.time.orEmpty() else "",
                                intervalHours = interval?.toString().orEmpty(),
                                isLoadingMedication = false
                            )
                        }
                    }
                }
                .onFailure { e ->
                    _uiState.update { it.copy(isLoadingMedication = false, error = e.message) }
                }
        }
    }

    // ---------- campos ----------
    fun onPatientSelected(id: String) = _uiState.update { it.copy(patientId = id, error = null) }
    fun onNameChange(value: String) = _uiState.update { it.copy(name = value, error = null) }
    fun onDosageChange(value: String) = _uiState.update { it.copy(dosage = value, error = null) }
    fun onPresentationSelected(value: String) = _uiState.update { it.copy(presentation = value, error = null) }
    fun onInstructionsChange(value: String) = _uiState.update { it.copy(instructions = value, error = null) }
    fun onNotesChange(value: String) = _uiState.update { it.copy(notes = value, error = null) }
    fun onStartDatePicked(value: String) = _uiState.update { it.copy(startDate = value, error = null) }
    fun onEndDatePicked(value: String) = _uiState.update { it.copy(endDate = value, error = null) }
    fun onClearEndDate() = _uiState.update { it.copy(endDate = "") }
    fun onAlertSelected(minutes: Int) = _uiState.update { it.copy(alertBeforeMinutes = minutes) }

    // ---------- recordatorio ----------
    // Hora inicial + frecuencia + intervalo generan la lista de horarios automáticamente
    fun onStartTimePicked(time: String) = updateAndRegenerate { it.copy(startTime = time) }

    fun onFrequencySelected(frequency: Frequency) = updateAndRegenerate { it.copy(frequency = frequency) }

    fun onToggleCustomDay(day: Int) = updateAndRegenerate {
        val days = if (day in it.customDays) it.customDays - day else it.customDays + day
        it.copy(customDays = days)
    }

    fun onIntervalChange(value: String) = updateAndRegenerate {
        it.copy(intervalHours = value.filter { c -> c.isDigit() }.take(2))
    }

    private fun updateAndRegenerate(change: (AddMedicationUiState) -> AddMedicationUiState) {
        _uiState.update { current ->
            val changed = change(current).copy(error = null)
            if (changed.startTime.isBlank()) changed
            else changed.copy(schedules = buildSchedules(changed.startTime, changed.intervalHours, changed.activeDays))
        }
    }

    /** Horario extra a mano (además de los generados). */
    fun onAddSchedule(time: String) = _uiState.update { state ->
        if (state.schedules.any { it.time == time }) {
            state.copy(error = "Ya agregaste un horario a las ${formatTime12h(time)}")
        } else {
            state.copy(
                schedules = (state.schedules + ScheduleForm(time, state.activeDays)).sortedBy { it.time },
                error = null
            )
        }
    }

    fun onRemoveSchedule(index: Int) = _uiState.update { state ->
        state.copy(schedules = state.schedules.filterIndexed { i, _ -> i != index })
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
        if (state.isSaving || state.isProcessingPhoto || state.isLoadingMedication) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, error = null) }

            // La presentación va junto a la dosis: "500 mg · Tableta"
            val dosage = listOf(state.dosage.trim(), state.presentation)
                .filter { it.isNotBlank() }
                .joinToString(" · ")

            val data = NewMedication(
                patientId = state.patientId.orEmpty(),
                name = state.name,
                description = state.notes.trim().ifBlank { null },
                dosage = dosage,
                instructions = state.instructions.trim().ifBlank { null },
                photo = state.photo,
                startDate = state.startDate,
                endDate = state.endDate.ifBlank { null },
                schedules = state.schedules.map { NewSchedule(it.time, it.days.sorted()) },
                alertBeforeMinutes = state.alertBeforeMinutes
            )

            val id = medicationId
            val result: Result<Unit> =
                if (id != null) updateMedication(id, data)
                else createMedication(data).map { }

            result
                .onSuccess { _uiState.update { it.copy(isSaving = false, isSaved = true) } }
                .onFailure { e ->
                    _uiState.update { it.copy(isSaving = false, error = e.message ?: "No se pudo guardar el medicamento") }
                }
        }
    }

    /**
     * Genera los horarios del día: empieza en [start] y suma [intervalHours] horas hasta completar 24 h.
     * Sin intervalo (o inválido) es una sola toma al día. Ej.: 08:00 cada 8 h -> 00:00, 08:00, 16:00.
     */
    private fun buildSchedules(start: String, intervalHours: String, days: Set<Int>): List<ScheduleForm> {
        val parts = start.split(":")
        val hour = parts.getOrNull(0)?.toIntOrNull() ?: return emptyList()
        val minute = parts.getOrNull(1)?.toIntOrNull() ?: return emptyList()
        val first = hour * 60 + minute
        val interval = intervalHours.toIntOrNull()?.takeIf { it in 1..23 }

        val minutes = mutableSetOf(first)
        if (interval != null) {
            var elapsed = interval * 60
            while (elapsed < DAY_MINUTES) {
                minutes += (first + elapsed) % DAY_MINUTES
                elapsed += interval * 60
            }
        }
        return minutes.sorted().map { m ->
            ScheduleForm(String.format(Locale.US, "%02d:%02d", m / 60, m % 60), days)
        }
    }

    /** Si los horarios están igual de separados cubriendo las 24 h, devuelve ese intervalo en horas. */
    private fun inferIntervalHours(schedules: List<ScheduleForm>): Int? {
        if (schedules.size < 2) return null
        val minutes = schedules.map { s ->
            val p = s.time.split(":")
            (p.getOrNull(0)?.toIntOrNull() ?: return null) * 60 + (p.getOrNull(1)?.toIntOrNull() ?: return null)
        }.sorted()
        val step = DAY_MINUTES / minutes.size
        val even = DAY_MINUTES % minutes.size == 0 && step % 60 == 0 &&
                minutes.zipWithNext().all { (a, b) -> b - a == step }
        return if (even) step / 60 else null
    }

    private fun today(): String {
        val c = Calendar.getInstance()
        return String.format(
            Locale.US, "%04d-%02d-%02d",
            c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH)
        )
    }

    private companion object {
        const val DAY_MINUTES = 24 * 60
    }
}
