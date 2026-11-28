package com.example.medication.features.medication.presentation.screens

import android.graphics.BitmapFactory
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Medication
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.medication.core.theme.AvatarBg
import com.example.medication.core.theme.ErrorRed
import com.example.medication.core.theme.InkDark
import com.example.medication.core.theme.InkMuted
import com.example.medication.core.theme.Navy
import com.example.medication.core.ui.AppCard
import com.example.medication.core.ui.DropdownField
import com.example.medication.core.ui.EmptyStateCard
import com.example.medication.core.ui.ErrorMessage
import com.example.medication.core.ui.FormHint
import com.example.medication.core.ui.FormLabel
import com.example.medication.core.ui.FormSectionTitle
import com.example.medication.core.ui.FormTextField
import com.example.medication.core.ui.MedicationLogoBadge
import com.example.medication.core.ui.PickerField
import com.example.medication.core.ui.PrimaryButton
import com.example.medication.core.ui.ScreenContainer
import com.example.medication.core.ui.ScreenTitle
import com.example.medication.core.ui.SecondaryButton
import com.example.medication.core.ui.TextDropdownField
import com.example.medication.core.util.formatTime12h
import com.example.medication.features.medication.presentation.components.DayToggleRow
import com.example.medication.features.medication.presentation.components.formatDays
import com.example.medication.features.medication.presentation.components.showDatePicker
import com.example.medication.features.medication.presentation.components.showTimePicker
import com.example.medication.features.medication.presentation.viewmodels.ALERT_OPTIONS
import com.example.medication.features.medication.presentation.viewmodels.AddMedicationViewModel
import com.example.medication.features.medication.presentation.viewmodels.Frequency
import com.example.medication.features.medication.presentation.viewmodels.PRESENTATION_OPTIONS
import com.example.medication.features.patientprofiles.domain.entities.Patient

@Composable
fun AddMedicationScreen(
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: AddMedicationViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    // Al guardar: aviso de confirmación y regreso a la pantalla anterior
    LaunchedEffect(state.isSaved) {
        if (state.isSaved) {
            val message = if (state.isEditing) "Medicamento actualizado correctamente"
            else "Medicamento agregado correctamente"
            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
            onSaved()
        }
    }

    // Cámara del sistema: la foto queda en el archivo temporal que prepara el ViewModel
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        viewModel.onPhotoResult(success)
    }

    val photoBitmap = remember(state.photo) {
        state.photo?.let { BitmapFactory.decodeByteArray(it, 0, it.size)?.asImageBitmap() }
    }
    val selectedPatient = state.patients.firstOrNull { it.id == state.patientId }
    val enabled = !state.isSaving

    ScreenContainer {
        // Encabezado: logo + "Inicio"
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            MedicationLogoBadge(height = 52.dp)
            TextButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = Navy, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Inicio", color = Navy, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            }
        }

        Spacer(Modifier.height(16.dp))
        ScreenTitle(
            title = if (state.isEditing) "Editar medicamento" else "Agregar medicamento",
            subtitle = if (state.isEditing) "Los cambios llegarán al teléfono de tu paciente."
            else "Selecciona un paciente y registra su tratamiento y recordatorios."
        )
        if (state.isLoadingMedication) {
            Spacer(Modifier.height(16.dp))
            CircularProgressIndicator(color = Navy)
        }

        // ---------- Paciente ----------
        Spacer(Modifier.height(20.dp))
        FormLabel("Paciente")
        when {
            state.isLoadingPatients -> CircularProgressIndicator(color = Navy)
            state.patients.isEmpty() -> EmptyStateCard("Primero agrega un paciente desde el Inicio.")
            state.isEditing -> {
                // Al editar, el paciente no se puede cambiar
                selectedPatient?.let { PatientSummary(it) }
            }
            else -> {
                // Campo que al tocarlo muestra todos los pacientes del cuidador
                DropdownField(
                    selectedText = selectedPatient?.name.orEmpty(),
                    placeholder = "Seleccionar paciente",
                    options = state.patients,
                    onSelected = { viewModel.onPatientSelected(it.id) },
                    leadingIcon = Icons.Outlined.Person,
                    enabled = enabled
                ) { patient ->
                    PatientRow(patient)
                }
                if (selectedPatient != null) {
                    Spacer(Modifier.height(10.dp))
                    PatientSummary(selectedPatient)
                }
            }
        }

        // ---------- Información del medicamento ----------
        Spacer(Modifier.height(24.dp))
        FormSectionTitle("Información del medicamento", Icons.Outlined.Medication)
        Spacer(Modifier.height(12.dp))
        AppCard {
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                FormLabel("Nombre del medicamento")
                FormTextField(state.name, viewModel::onNameChange, "Ej. Metformina", enabled = enabled)

                Spacer(Modifier.height(16.dp))
                FormLabel("Dosis")
                FormTextField(state.dosage, viewModel::onDosageChange, "Ej. 500 mg", enabled = enabled)

                // Al editar, la presentación ya viene dentro de la dosis
                if (!state.isEditing) {
                    Spacer(Modifier.height(16.dp))
                    FormLabel("Presentación")
                    TextDropdownField(
                        selectedText = state.presentation,
                        placeholder = "Seleccionar presentación",
                        options = PRESENTATION_OPTIONS,
                        onSelected = viewModel::onPresentationSelected
                    )
                }

                Spacer(Modifier.height(16.dp))
                FormLabel("Instrucciones")
                FormTextField(
                    state.instructions, viewModel::onInstructionsChange,
                    "Cómo debe tomar el medicamento", minLines = 3, enabled = enabled
                )

                Spacer(Modifier.height(16.dp))
                FormLabel("Notas")
                FormTextField(
                    state.notes, viewModel::onNotesChange,
                    "Información adicional", minLines = 3, enabled = enabled
                )
                FormHint("Opcional")

                // Foto
                Spacer(Modifier.height(16.dp))
                FormLabel("Foto del medicamento")
                if (photoBitmap != null) {
                    Image(
                        bitmap = photoBitmap,
                        contentDescription = "Foto del medicamento",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth().height(180.dp).clip(RoundedCornerShape(12.dp))
                    )
                    Spacer(Modifier.height(12.dp))
                } else {
                    Text(
                        "Ayuda a tu paciente a reconocer la caja o las pastillas.",
                        color = InkMuted,
                        fontSize = 13.sp
                    )
                    Spacer(Modifier.height(12.dp))
                }
                SecondaryButton(
                    text = if (state.photo == null) "Tomar foto" else "Volver a tomar",
                    onClick = { cameraLauncher.launch(viewModel.preparePhotoUri()) },
                    enabled = !state.isProcessingPhoto && enabled
                )
                if (state.isProcessingPhoto) {
                    Spacer(Modifier.height(8.dp))
                    Text("Procesando foto…", color = InkMuted, fontSize = 13.sp)
                }
                if (state.photo != null) {
                    TextButton(onClick = viewModel::onRemovePhoto) {
                        Text("Quitar foto", color = ErrorRed, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        // ---------- Duración del tratamiento ----------
        Spacer(Modifier.height(24.dp))
        FormSectionTitle("Duración del tratamiento", Icons.Outlined.CalendarMonth)
        Spacer(Modifier.height(12.dp))
        AppCard {
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                FormLabel("Fecha de inicio")
                PickerField(
                    text = displayDate(state.startDate),
                    placeholder = "dd / mm / aaaa",
                    trailingIcon = Icons.Outlined.CalendarMonth,
                    onClick = { showDatePicker(context, state.startDate, viewModel::onStartDatePicked) }
                )

                Spacer(Modifier.height(16.dp))
                FormLabel("Fecha de finalización")
                PickerField(
                    text = displayDate(state.endDate),
                    placeholder = "dd / mm / aaaa",
                    trailingIcon = Icons.Outlined.CalendarMonth,
                    onClick = {
                        showDatePicker(
                            context,
                            state.endDate.ifBlank { state.startDate },
                            viewModel::onEndDatePicked
                        )
                    }
                )
                if (state.endDate.isNotBlank()) {
                    TextButton(onClick = viewModel::onClearEndDate) {
                        Text("Quitar fecha final", color = InkMuted, fontSize = 13.sp)
                    }
                } else {
                    FormHint("Opcional")
                }
            }
        }

        // ---------- Recordatorio ----------
        Spacer(Modifier.height(24.dp))
        FormSectionTitle("Recordatorio", Icons.Outlined.Notifications)
        Spacer(Modifier.height(12.dp))
        AppCard {
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                FormLabel("Hora inicial")
                PickerField(
                    text = if (state.startTime.isBlank()) "" else formatTime12h(state.startTime),
                    placeholder = "hh : mm",
                    trailingIcon = Icons.Outlined.Schedule,
                    onClick = { showTimePicker(context, viewModel::onStartTimePicked) }
                )

                Spacer(Modifier.height(16.dp))
                FormLabel("Frecuencia")
                DropdownField(
                    selectedText = state.frequency.label,
                    placeholder = "Seleccionar frecuencia",
                    options = Frequency.entries.toList(),
                    onSelected = viewModel::onFrequencySelected
                ) { option ->
                    Text(option.label, color = InkDark, fontSize = 15.sp)
                }
                if (state.frequency == Frequency.CUSTOM) {
                    Spacer(Modifier.height(10.dp))
                    DayToggleRow(selected = state.customDays, onToggle = viewModel::onToggleCustomDay)
                }

                Spacer(Modifier.height(16.dp))
                FormLabel("Intervalo de horas")
                FormTextField(
                    value = state.intervalHours,
                    onValueChange = viewModel::onIntervalChange,
                    placeholder = "Ej. 8 horas",
                    keyboardType = KeyboardType.Number,
                    enabled = enabled
                )
                FormHint("Tiempo entre cada toma. Déjalo vacío para una sola toma al día.")

                Spacer(Modifier.height(16.dp))
                FormLabel("Avisar antes")
                DropdownField(
                    selectedText = ALERT_OPTIONS.firstOrNull { it.first == state.alertBeforeMinutes }?.second.orEmpty(),
                    placeholder = "Seleccionar anticipación",
                    options = ALERT_OPTIONS,
                    onSelected = { viewModel.onAlertSelected(it.first) }
                ) { option ->
                    Text(option.second, color = InkDark, fontSize = 15.sp)
                }

                // Horarios que se programarán
                Spacer(Modifier.height(20.dp))
                FormLabel("Horarios programados")
                if (state.schedules.isEmpty()) {
                    Text(
                        "Elige la hora inicial y aquí verás a qué horas sonará la alarma.",
                        color = InkMuted,
                        fontSize = 13.sp
                    )
                } else {
                    state.schedules.forEachIndexed { index, schedule ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(formatTime12h(schedule.time), color = Navy, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                Text(formatDays(schedule.days.sorted()), color = InkMuted, fontSize = 13.sp)
                            }
                            TextButton(onClick = { viewModel.onRemoveSchedule(index) }) {
                                Text("Quitar", color = ErrorRed, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                SecondaryButton(
                    text = "+ Agregar otro horario",
                    onClick = { showTimePicker(context, viewModel::onAddSchedule) }
                )
            }
        }

        // ---------- Guardar ----------
        Spacer(Modifier.height(16.dp))
        ErrorMessage(state.error)
        Spacer(Modifier.height(16.dp))
        PrimaryButton(
            text = if (state.isEditing) "Guardar cambios" else "Guardar medicamento",
            onClick = viewModel::onSaveClick,
            isLoading = state.isSaving,
            enabled = !state.isProcessingPhoto && !state.isLoadingMedication,
            icon = Icons.Default.Check
        )
        TextButton(
            onClick = onBack,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text("Cancelar y volver al Inicio", color = Navy, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
        }
        Spacer(Modifier.height(8.dp))
    }
}

/** Fila de paciente para la lista desplegable: iniciales, nombre y datos. */
@Composable
private fun PatientRow(patient: Patient) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Initials(patient.name)
        Spacer(Modifier.width(12.dp))
        Column {
            Text(patient.name, color = InkDark, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            val details = patientDetails(patient)
            if (details.isNotEmpty()) Text(details, color = InkMuted, fontSize = 12.sp)
        }
    }
}

/** Tarjeta con el paciente elegido (debajo del campo). */
@Composable
private fun PatientSummary(patient: Patient) {
    AppCard {
        Box(modifier = Modifier.fillMaxWidth().padding(10.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(AvatarBg)
                    .padding(10.dp)
            ) {
                PatientRow(patient)
            }
        }
    }
}

@Composable
private fun Initials(name: String) {
    val initials = name.trim().split(" ").filter { it.isNotBlank() }.take(2)
        .joinToString("") { it.first().uppercase() }
    Box(
        modifier = Modifier.size(40.dp).clip(CircleShape).background(AvatarBg),
        contentAlignment = Alignment.Center
    ) {
        Text(initials, color = Navy, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}

private fun patientDetails(patient: Patient): String =
    listOfNotNull(patient.age?.let { "$it años" }, patient.gender?.takeIf { it.isNotBlank() })
        .joinToString(" · ")

/** "2026-11-16" -> "16 / 11 / 2026" (vacío si no hay fecha). */
private fun displayDate(date: String): String {
    val parts = date.split("-")
    return if (parts.size == 3) "${parts[2]} / ${parts[1]} / ${parts[0]}" else ""
}
