package com.example.medication.features.patientprofiles.presentation.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.widget.Toast
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.medication.core.theme.CardBorder
import com.example.medication.core.theme.ErrorRed
import com.example.medication.core.theme.InkDark
import com.example.medication.core.theme.InkMuted
import com.example.medication.core.theme.Navy
import com.example.medication.core.theme.SuccessBg
import com.example.medication.core.theme.SuccessText
import com.example.medication.core.ui.AppCard
import com.example.medication.core.ui.AppTextField
import com.example.medication.core.ui.CaregiverScaffold
import com.example.medication.core.ui.CaregiverTab
import com.example.medication.core.ui.EmptyStateCard
import com.example.medication.core.ui.ErrorMessage
import com.example.medication.core.ui.PrimaryButton
import com.example.medication.core.ui.ScreenTitle
import com.example.medication.core.ui.SecondaryButton
import com.example.medication.core.ui.SectionHeader
import com.example.medication.core.util.formatTime12h
import com.example.medication.features.medication.domain.entities.Medication
import com.example.medication.features.medication.presentation.components.formatDays
import com.example.medication.features.patientprofiles.presentation.viewmodels.PatientDetailViewModel

/** Detalle del paciente: estado del dispositivo y sus medicamentos (tocar uno para editarlo). */
@Composable
fun PatientDetailScreen(
    onBack: () -> Unit,
    onViewQr: (patientId: String) -> Unit,
    onAddMedication: (patientId: String) -> Unit,
    onEditMedication: (patientId: String, medicationId: String) -> Unit,
    onPatientDeleted: () -> Unit,
    onTabSelected: (CaregiverTab) -> Unit,
    viewModel: PatientDetailViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val patient = state.patient
    val context = LocalContext.current
    var showEdit by remember { mutableStateOf(false) }
    var showDelete by remember { mutableStateOf(false) }

    // Se actualiza cada vez que la pantalla aparece
    LaunchedEffect(Unit) { viewModel.refresh() }

    // Mensajes de éxito (editado / eliminado)
    LaunchedEffect(state.message) {
        state.message?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.onMessageShown()
        }
    }
    // Al eliminar se regresa a la lista (que se actualiza sola)
    LaunchedEffect(state.deleted) { if (state.deleted) onPatientDeleted() }

    val firstName = patient?.name?.trim()?.substringBefore(" ").orEmpty()

    CaregiverScaffold(selected = CaregiverTab.PATIENTS, onTabSelected = onTabSelected) {
        // Encabezado: Volver + etiqueta de rol
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onBack) {
                Text("‹  Volver", color = Navy, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            }
            Text("Cuidador", color = SuccessText, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }

        Spacer(Modifier.height(12.dp))
        ScreenTitle(
            title = patient?.name ?: "Paciente",
            subtitle = "Gestiona su tratamiento y su dispositivo."
        )

        // ---------- Dispositivo ----------
        Spacer(Modifier.height(20.dp))
        if (patient != null) {
            DeviceCard(
                isLinked = patient.isLinked,
                firstName = firstName,
                onViewQr = { onViewQr(viewModel.patientId) }
            )
        }

        // ---------- Medicamentos ----------
        Spacer(Modifier.height(24.dp))
        SectionHeader("Medicamentos")
        Spacer(Modifier.height(12.dp))

        when {
            state.medications.isNotEmpty() -> {
                state.medications.forEach { medication ->
                    PatientMedicationItem(
                        medication = medication,
                        onClick = { onEditMedication(viewModel.patientId, medication.id) }
                    )
                    Spacer(Modifier.height(12.dp))
                }
            }
            state.isLoading -> {
                Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Navy)
                }
            }
            else -> EmptyStateCard("Este paciente aún no tiene medicamentos.")
        }

        ErrorMessage(state.error)
        Spacer(Modifier.height(8.dp))
        PrimaryButton(
            text = "+  Agregar medicamento",
            onClick = { onAddMedication(viewModel.patientId) }
        )
        Spacer(Modifier.height(8.dp))

        // ---------- Datos del paciente ----------
        if (patient != null) {
            Spacer(Modifier.height(16.dp))
            SecondaryButton(
                text = "Editar paciente",
                onClick = {
                    viewModel.onEditDialogOpened()
                    showEdit = true
                },
                enabled = !state.isWorking
            )
            Spacer(Modifier.height(4.dp))
            TextButton(
                onClick = { showDelete = true },
                enabled = !state.isWorking,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Eliminar paciente", color = ErrorRed, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }

    if (showEdit && patient != null) {
        EditPatientDialog(
            initialName = patient.name,
            initialAge = patient.age?.toString().orEmpty(),
            initialGender = patient.gender.orEmpty(),
            isSaving = state.isWorking,
            error = state.editError,
            onDismiss = { showEdit = false },
            onSave = { name, age, gender ->
                viewModel.onSavePatient(name, age, gender) { showEdit = false }
            }
        )
    }

    if (showDelete && patient != null) {
        AlertDialog(
            onDismissRequest = { showDelete = false },
            title = { Text("¿Eliminar paciente?") },
            text = {
                Text(
                    "Se eliminará a ${patient.name} con todos sus medicamentos." +
                        if (patient.isLinked) " Su teléfono vinculado dejará de recibir alarmas." else ""
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showDelete = false
                    viewModel.onDeletePatient()
                }) {
                    Text("Sí, eliminar", color = ErrorRed, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDelete = false }) { Text("Cancelar", color = Navy) }
            }
        )
    }
}

/** Diálogo para editar nombre, edad y sexo (mismas reglas que al registrar). */
@Composable
private fun EditPatientDialog(
    initialName: String,
    initialAge: String,
    initialGender: String,
    isSaving: Boolean,
    error: String?,
    onDismiss: () -> Unit,
    onSave: (name: String, age: String, gender: String) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var age by remember { mutableStateOf(initialAge) }
    var gender by remember { mutableStateOf(initialGender) }

    AlertDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        title = { Text("Editar paciente") },
        text = {
            Column {
                AppTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = "Nombre del paciente",
                    enabled = !isSaving
                )
                Spacer(Modifier.height(12.dp))
                AppTextField(
                    value = age,
                    onValueChange = { age = it.filter(Char::isDigit).take(3) },
                    label = "Edad (opcional)",
                    keyboardType = KeyboardType.Number,
                    enabled = !isSaving
                )
                Spacer(Modifier.height(12.dp))
                AppTextField(
                    value = gender,
                    onValueChange = { gender = it },
                    label = "Sexo (opcional)",
                    enabled = !isSaving
                )
                if (error != null) {
                    Spacer(Modifier.height(8.dp))
                    ErrorMessage(error)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(name, age, gender) }, enabled = !isSaving) {
                Text(if (isSaving) "Guardando…" else "Guardar", color = Navy, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSaving) { Text("Cancelar", color = Navy) }
        }
    )
}

/** Tarjeta verde "Dispositivo vinculado" (o neutra si aún no escanea el QR). */
@Composable
private fun DeviceCard(isLinked: Boolean, firstName: String, onViewQr: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = if (isLinked) SuccessBg else Color.White,
        border = BorderStroke(1.dp, if (isLinked) SuccessText.copy(alpha = 0.25f) else CardBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = if (isLinked) "Dispositivo vinculado" else "Dispositivo sin vincular",
                color = if (isLinked) SuccessText else InkDark,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = if (isLinked) {
                    if (firstName.isNotEmpty()) "$firstName puede consultar sus medicamentos."
                    else "Puede consultar sus medicamentos."
                } else {
                    "Genera el QR para vincular su teléfono."
                },
                color = InkMuted,
                fontSize = 14.sp
            )
            Spacer(Modifier.height(12.dp))
            SecondaryButton(
                text = if (isLinked) "Ver QR y código" else "Generar QR y código",
                onClick = onViewQr
            )
        }
    }
}

/** Tarjeta compacta del diseño: nombre con flecha, dosis y horarios en 12 h. */
@Composable
private fun PatientMedicationItem(medication: Medication, onClick: () -> Unit) {
    AppCard(onClick = onClick) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = medication.name,
                    color = InkDark,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Editar ${medication.name}",
                    tint = Navy,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(Modifier.height(2.dp))
            Text(medication.dosage, color = InkMuted, fontSize = 14.sp)

            val summary = scheduleSummary(medication)
            if (summary.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Text(summary, color = Navy, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

/** "10:00 a. m. y 10:00 p. m. · Todos los días" (un renglón por cada grupo de días distinto). */
private fun scheduleSummary(medication: Medication): String =
    medication.schedules
        .filter { it.enabled }
        .sortedBy { it.time }
        .groupBy { it.daysOfWeek.sorted() }
        .entries
        .joinToString("\n") { (days, schedules) ->
            "${joinTimes(schedules.map { formatTime12h(it.time) })} · ${formatDays(days)}"
        }

private fun joinTimes(times: List<String>): String =
    if (times.size <= 1) times.firstOrNull().orEmpty()
    else times.dropLast(1).joinToString(", ") + " y " + times.last()
