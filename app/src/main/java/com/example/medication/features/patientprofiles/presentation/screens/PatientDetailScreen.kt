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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.medication.core.theme.CardBorder
import com.example.medication.core.theme.InkDark
import com.example.medication.core.theme.InkMuted
import com.example.medication.core.theme.Navy
import com.example.medication.core.theme.SuccessBg
import com.example.medication.core.theme.SuccessText
import com.example.medication.core.ui.AppCard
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
    onTabSelected: (CaregiverTab) -> Unit,
    viewModel: PatientDetailViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val patient = state.patient

    // Se actualiza cada vez que la pantalla aparece
    LaunchedEffect(Unit) { viewModel.refresh() }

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
    }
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
