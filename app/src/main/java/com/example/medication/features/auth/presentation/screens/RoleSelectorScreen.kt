package com.example.medication.features.auth.presentation.screens

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Person
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.medication.core.ui.MedicationLogoBadge
import com.example.medication.core.ui.ScreenContainer
import com.example.medication.core.ui.ScreenTitle
import com.example.medication.features.auth.domain.entities.UserRole
import com.example.medication.features.auth.presentation.components.RoleOptionCard
import com.example.medication.features.auth.presentation.viewmodels.RoleSelectorViewModel

@Composable
fun RoleSelectorScreen(
    onCaregiverSelected: () -> Unit,
    onPatientSelected: () -> Unit,
    viewModel: RoleSelectorViewModel = hiltViewModel()
) {
    ScreenContainer {
        Spacer(Modifier.height(24.dp))
        MedicationLogoBadge()
        Spacer(Modifier.height(32.dp))
        ScreenTitle(
            title = "Bienvenido",
            subtitle = "Elige cómo vas a usar Medication."
        )
        Spacer(Modifier.height(32.dp))

        RoleOptionCard(
            title = "Soy cuidador",
            subtitle = "Registra pacientes, medicamentos y horarios.",
            icon = Icons.Default.Person,
            onClick = { viewModel.onRoleSelected(UserRole.CAREGIVER, onCaregiverSelected) }
        )
        Spacer(Modifier.height(12.dp))
        RoleOptionCard(
            title = "Soy paciente",
            subtitle = "Vincula tu teléfono escaneando el código QR de tu cuidador.",
            icon = Icons.Default.Face,
            onClick = { viewModel.onRoleSelected(UserRole.PATIENT, onPatientSelected) }
        )
    }
}
