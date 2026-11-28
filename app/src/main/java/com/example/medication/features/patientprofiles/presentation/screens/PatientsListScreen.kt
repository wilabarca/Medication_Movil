package com.example.medication.features.patientprofiles.presentation.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.medication.core.theme.Navy
import com.example.medication.core.ui.CaregiverScaffold
import com.example.medication.core.ui.CaregiverTab
import com.example.medication.core.ui.EmptyStateCard
import com.example.medication.core.ui.ErrorMessage
import com.example.medication.core.ui.MedicationLogoBadge
import com.example.medication.core.ui.PrimaryButton
import com.example.medication.core.ui.ScreenTitle
import com.example.medication.features.patientprofiles.domain.entities.Patient
import com.example.medication.features.patientprofiles.presentation.components.PatientCard
import com.example.medication.features.patientprofiles.presentation.viewmodels.PatientsListViewModel

/** Todos los pacientes del cuidador (pestaña "Pacientes" de la barra inferior). */
@Composable
fun PatientsListScreen(
    onPatientClick: (Patient) -> Unit,
    onAddPatient: () -> Unit,
    onTabSelected: (CaregiverTab) -> Unit,
    viewModel: PatientsListViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) { viewModel.refresh() }

    CaregiverScaffold(selected = CaregiverTab.PATIENTS, onTabSelected = onTabSelected) {
        MedicationLogoBadge(height = 52.dp)
        Spacer(Modifier.height(20.dp))
        ScreenTitle(
            title = "Mis pacientes",
            subtitle = "Toca un paciente para ver y editar sus medicamentos."
        )
        Spacer(Modifier.height(20.dp))

        when {
            state.patients.isNotEmpty() -> {
                state.patients.forEach { patient ->
                    PatientCard(
                        patient = patient,
                        highlighted = false,
                        onClick = { onPatientClick(patient) }
                    )
                    Spacer(Modifier.height(10.dp))
                }
            }
            state.isLoading -> {
                Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Navy)
                }
            }
            state.error != null -> ErrorMessage(state.error)
            else -> EmptyStateCard("Aún no tienes pacientes. Agrega uno para vincular su teléfono con un código QR.")
        }

        Spacer(Modifier.height(12.dp))
        PrimaryButton(
            text = "Agregar paciente",
            onClick = onAddPatient,
            icon = Icons.Outlined.PersonAdd
        )
        Spacer(Modifier.height(8.dp))
    }
}
