package com.example.medication.features.patientprofiles.presentation.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.ui.window.Dialog
import androidx.compose.material3.ButtonDefaults
import com.example.medication.core.theme.AvatarBg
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
import com.example.medication.core.ui.AppAlerts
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
            AppAlerts.success(it)
            viewModel.onMessageShown()
        }
    }
    // Los errores también salen como aviso breve (además del banner rojo)
    LaunchedEffect(state.error) {
        state.error?.let { AppAlerts.error(it) }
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

        Spacer(Modifier.height(8.dp))

        if (patient != null) {
            // ---------- Resumen del paciente: avatar, datos y estado ----------
            PatientSummaryCard(
                name = patient.name,
                detail = listOfNotNull(
                    patient.age?.let { "$it años" },
                    patient.gender?.takeIf { it.isNotBlank() }
                ).joinToString(" · "),
                isLinked = patient.isLinked,
                firstName = firstName,
                onViewQr = { onViewQr(viewModel.patientId) }
            )
        } else {
            ScreenTitle(title = "Paciente", subtitle = "Gestiona su tratamiento y su dispositivo.")
        }

        // ---------- Alertas según el estado ----------
        if (patient != null && !patient.isLinked) {
            Spacer(Modifier.height(12.dp))
            AlertBanner(
                "Aún no vinculado",
                "Genera el QR y escanéalo en el teléfono de $firstName para que reciba sus alarmas."
            )
        }
        if (patient != null && state.medications.isEmpty() && !state.isLoading) {
            Spacer(Modifier.height(12.dp))
            AlertBanner(
                "Sin medicamentos",
                "Agrega al menos un medicamento para que se programen las alarmas."
            )
        }

        // ---------- Medicamentos ----------
        Spacer(Modifier.height(24.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SectionHeader("Medicamentos", modifier = Modifier.weight(1f))
            if (state.medications.isNotEmpty()) {
                Text(
                    "${state.medications.size} en total",
                    color = Navy,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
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
        if (state.error != null) {
            TextButton(onClick = viewModel::refresh) {
                Text("Reintentar", color = Navy, fontWeight = FontWeight.SemiBold)
            }
        }
        Spacer(Modifier.height(8.dp))
        PrimaryButton(
            text = "+  Agregar medicamento",
            onClick = { onAddMedication(viewModel.patientId) }
        )

        // ---------- Acciones del paciente: editar y eliminar lado a lado ----------
        if (patient != null) {
            Spacer(Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        viewModel.onEditDialogOpened()
                        showEdit = true
                    },
                    enabled = !state.isWorking,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Icon(Icons.Outlined.Edit, null, tint = Navy, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Editar", color = Navy, fontWeight = FontWeight.SemiBold)
                }
                OutlinedButton(
                    onClick = { showDelete = true },
                    enabled = !state.isWorking,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, ErrorRed.copy(alpha = 0.4f))
                ) {
                    Icon(Icons.Outlined.Delete, null, tint = ErrorRed, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Eliminar", color = ErrorRed, fontWeight = FontWeight.SemiBold)
                }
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

/** Diálogo para editar nombre, edad y sexo: tarjeta blanca, selector de sexo y botones claros. */
@OptIn(ExperimentalLayoutApi::class)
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
    val ageValue = age.toIntOrNull()
    val ageInvalid = age.isNotEmpty() && (ageValue == null || ageValue !in 0..120)
    val nameInvalid = name.isBlank()
    val canSave = !isSaving && !nameInvalid && !ageInvalid

    Dialog(onDismissRequest = { if (!isSaving) onDismiss() }) {
        Surface(shape = RoundedCornerShape(28.dp), color = Color.White, shadowElevation = 8.dp) {
            Column(modifier = Modifier.padding(24.dp)) {
                // Encabezado con icono
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(44.dp).clip(CircleShape).background(AvatarBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Outlined.Edit, null, tint = Navy, modifier = Modifier.size(22.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("Editar paciente", color = InkDark, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text("Actualiza sus datos", color = InkMuted, fontSize = 13.sp)
                    }
                }

                Spacer(Modifier.height(20.dp))
                AppTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = "Nombre del paciente",
                    enabled = !isSaving
                )
                if (nameInvalid) {
                    Text("El nombre es obligatorio", color = ErrorRed, fontSize = 12.sp, modifier = Modifier.padding(start = 4.dp, top = 4.dp))
                }

                Spacer(Modifier.height(14.dp))
                AppTextField(
                    value = age,
                    onValueChange = { age = it.filter(Char::isDigit).take(3) },
                    label = "Edad (opcional)",
                    keyboardType = KeyboardType.Number,
                    enabled = !isSaving
                )
                if (ageInvalid) {
                    Text("Escribe una edad entre 0 y 120", color = ErrorRed, fontSize = 12.sp, modifier = Modifier.padding(start = 4.dp, top = 4.dp))
                }

                // Sexo: opciones tocables (tocar la elegida otra vez la quita)
                Spacer(Modifier.height(16.dp))
                Text("Sexo (opcional)", color = InkMuted, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Femenino", "Masculino", "Otro").forEach { option ->
                        val selected = gender.equals(option, ignoreCase = true)
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { if (!isSaving) gender = if (selected) "" else option },
                            shape = RoundedCornerShape(50),
                            color = if (selected) Navy else Color.White,
                            border = BorderStroke(1.dp, if (selected) Navy else CardBorder)
                        ) {
                            Text(
                                option,
                                color = if (selected) Color.White else Navy,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                ErrorMessage(error)

                Spacer(Modifier.height(24.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(
                        onClick = onDismiss,
                        enabled = !isSaving,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, CardBorder)
                    ) { Text("Cancelar", color = Navy, fontWeight = FontWeight.SemiBold) }
                    Button(
                        onClick = { onSave(name, age, gender) },
                        enabled = canSave,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Navy)
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                        } else {
                            Text("Guardar", color = Color.White, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

/** Tarjeta principal: avatar con inicial, nombre, edad/sexo, estado del dispositivo y botón de QR. */
@Composable
private fun PatientSummaryCard(
    name: String,
    detail: String,
    isLinked: Boolean,
    firstName: String,
    onViewQr: () -> Unit
) {
    AppCard {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(52.dp).clip(CircleShape).background(AvatarBg),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        name.trim().firstOrNull()?.uppercase() ?: "?",
                        color = Navy,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(name, color = InkDark, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    if (detail.isNotEmpty()) Text(detail, color = InkMuted, fontSize = 14.sp)
                }
            }

            Spacer(Modifier.height(14.dp))
            // Chip de estado (verde si ya está vinculado)
            Surface(
                shape = RoundedCornerShape(50),
                color = if (isLinked) SuccessBg else ErrorRed.copy(alpha = 0.08f)
            ) {
                Text(
                    text = if (isLinked) "●  Dispositivo vinculado" else "●  Sin vincular",
                    color = if (isLinked) SuccessText else ErrorRed,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = if (isLinked) {
                    if (firstName.isNotEmpty()) "$firstName puede consultar sus medicamentos." else "Puede consultar sus medicamentos."
                } else "Genera el QR para vincular su teléfono.",
                color = InkMuted,
                fontSize = 13.sp
            )

            Spacer(Modifier.height(14.dp))
            if (isLinked) {
                OutlinedButton(
                    onClick = onViewQr,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Icon(Icons.Outlined.QrCode2, null, tint = Navy, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Ver QR y código", color = Navy, fontWeight = FontWeight.SemiBold)
                }
            } else {
                PrimaryButton(text = "Generar QR y código", onClick = onViewQr)
            }
        }
    }
}

/** Aviso ámbar/rojo informativo dentro de la pantalla. */
@Composable
private fun AlertBanner(title: String, text: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = ErrorRed.copy(alpha = 0.07f),
        border = BorderStroke(1.dp, ErrorRed.copy(alpha = 0.3f))
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
            Icon(Icons.Outlined.Warning, null, tint = ErrorRed, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
            Column {
                Text(title, color = ErrorRed, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text(text, color = InkDark, fontSize = 13.sp)
            }
        }
    }
}

/** Tarjeta de medicamento: nombre, dosis y horarios como chips (uno por hora) agrupados por días. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PatientMedicationItem(medication: Medication, onClick: () -> Unit) {
    AppCard(onClick = onClick) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(medication.name, color = InkDark, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    Text(medication.dosage, color = InkMuted, fontSize = 14.sp)
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Editar ${medication.name}",
                    tint = Navy,
                    modifier = Modifier.size(24.dp)
                )
            }

            val groups = medication.schedules
                .filter { it.enabled }
                .sortedBy { it.time }
                .groupBy { it.daysOfWeek.sorted() }
            if (groups.isEmpty()) {
                Spacer(Modifier.height(8.dp))
                Text("Sin horarios activos", color = ErrorRed, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            }
            groups.forEach { (days, schedules) ->
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.AccessTime, null, tint = InkMuted, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(formatDays(days), color = InkMuted, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }
                Spacer(Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    schedules.forEach { schedule ->
                        Surface(shape = RoundedCornerShape(50), color = AvatarBg) {
                            Text(
                                formatTime12h(schedule.time),
                                color = Navy,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
