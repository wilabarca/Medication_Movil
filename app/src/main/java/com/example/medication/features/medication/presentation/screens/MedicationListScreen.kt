package com.example.medication.features.medication.presentation.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.medication.core.theme.ErrorRed
import com.example.medication.core.theme.InkMuted
import com.example.medication.core.theme.Navy
import com.example.medication.core.ui.BackButton
import com.example.medication.core.ui.CaregiverScaffold
import com.example.medication.core.ui.CaregiverTab
import com.example.medication.core.ui.EmptyStateCard
import com.example.medication.core.ui.ErrorMessage
import com.example.medication.core.ui.PrimaryButton
import com.example.medication.core.ui.ScreenTitle
import com.example.medication.features.medication.domain.entities.Medication
import com.example.medication.features.medication.presentation.components.ChoiceChip
import com.example.medication.features.medication.presentation.components.MedicationCard
import com.example.medication.features.medication.presentation.viewmodels.MedicationListViewModel

@Composable
fun MedicationListScreen(
    onBack: () -> Unit,
    onAddMedication: () -> Unit,
    onEditMedication: (Medication) -> Unit,
    onTabSelected: (CaregiverTab) -> Unit,
    viewModel: MedicationListViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    // Se actualiza cada vez que la pantalla aparece (p. ej. al volver del formulario)
    LaunchedEffect(Unit) { viewModel.refresh() }

    state.pendingDelete?.let { medication ->
        AlertDialog(
            onDismissRequest = viewModel::onDismissDelete,
            title = { Text("Eliminar medicamento") },
            text = { Text("Se eliminará ${medication.name} y sus alarmas del teléfono del paciente.") },
            confirmButton = {
                TextButton(onClick = viewModel::onConfirmDelete) {
                    Text("Eliminar", color = ErrorRed, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::onDismissDelete) { Text("Cancelar", color = InkMuted) }
            }
        )
    }

    CaregiverScaffold(selected = CaregiverTab.MEDICATIONS, onTabSelected = onTabSelected) {
        BackButton(onBack)
        Spacer(Modifier.height(16.dp))
        ScreenTitle(title = "Medicamentos", subtitle = "Lo que tomará cada paciente.")
        Spacer(Modifier.height(20.dp))

        if (state.patients.isNotEmpty()) {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                state.patients.forEach { patient ->
                    ChoiceChip(
                        text = patient.name,
                        selected = patient.id == state.selectedPatientId,
                        onClick = { viewModel.onPatientSelected(patient.id) }
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
        }

        when {
            state.medications.isNotEmpty() -> {
                state.medications.forEach { medication ->
                    MedicationCard(
                        medication = medication,
                        onEdit = { onEditMedication(medication) },
                        onDelete = { viewModel.onDeleteRequest(medication) }
                    )
                    Spacer(Modifier.height(10.dp))
                }
            }
            state.isLoading -> {
                Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Navy)
                }
            }
            state.patients.isEmpty() -> EmptyStateCard("Aún no tienes pacientes. Genera el QR de uno primero.")
            else -> EmptyStateCard("Este paciente aún no tiene medicamentos.")
        }

        ErrorMessage(state.error)
        Spacer(Modifier.height(16.dp))
        PrimaryButton(
            text = "+ Agregar medicamento",
            onClick = onAddMedication,
            enabled = state.patients.isNotEmpty()
        )
        Spacer(Modifier.height(16.dp))
    }
}
