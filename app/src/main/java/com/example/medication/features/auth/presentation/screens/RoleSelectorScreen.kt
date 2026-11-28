package com.example.medication.features.auth.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.medication.core.theme.InkDark
import com.example.medication.core.theme.InkMuted
import com.example.medication.core.ui.MedicationLogoBadge
import com.example.medication.core.ui.PrivacyFooter
import com.example.medication.core.ui.ScreenContainer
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
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(16.dp))
            MedicationLogoBadge(height = 64.dp)
            Spacer(Modifier.height(32.dp))
            Text(
                text = "¿Cómo deseas ingresar?",
                color = InkDark,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Elige tu perfil para continuar de forma segura.",
                color = InkMuted,
                fontSize = 15.sp,
                textAlign = TextAlign.Center
            )
        }
        Spacer(Modifier.height(28.dp))

        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            RoleOptionCard(
                title = "Soy cuidador",
                subtitle = "Administra pacientes, horarios y medicamentos.",
                icon = Icons.Outlined.VolunteerActivism,
                highlighted = true,
                onClick = { viewModel.onRoleSelected(UserRole.CAREGIVER, onCaregiverSelected) }
            )
            RoleOptionCard(
                title = "Soy paciente",
                subtitle = "Vincula este dispositivo con el código de tu cuidador.",
                icon = Icons.Outlined.Person,
                onClick = { viewModel.onRoleSelected(UserRole.PATIENT, onPatientSelected) }
            )
        }

        Spacer(Modifier.height(56.dp))
        PrivacyFooter()
        Spacer(Modifier.height(8.dp))
    }
}
