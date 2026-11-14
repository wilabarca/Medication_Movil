package com.example.medication.features.home.presentation.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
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
import com.example.medication.core.ui.EmptyStateCard
import com.example.medication.core.ui.ErrorMessage
import com.example.medication.core.ui.MedicationLogoBadge
import com.example.medication.core.ui.PrimaryButton
import com.example.medication.core.ui.ScreenContainer
import com.example.medication.core.ui.SecondaryButton
import com.example.medication.core.ui.SectionHeader
import com.example.medication.features.home.domain.entitie.CaregiverMenuItem
import com.example.medication.features.home.presentation.viewmodels.CaregiverHomeViewModel
import com.example.medication.features.patientprofiles.domain.entities.Patient
import com.example.medication.features.patientprofiles.presentation.components.PatientCard

@Composable
fun CaregiverHomeScreen(
    onLoggedOut: () -> Unit,
    onMenuItemClick: (CaregiverMenuItem) -> Unit,
    onPatientClick: (Patient) -> Unit,
    onSeeMedications: () -> Unit,
    viewModel: CaregiverHomeViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    // Se ejecuta cada vez que el home vuelve a mostrarse
    LaunchedEffect(Unit) { viewModel.refreshPatients() }

    LaunchedEffect(state.shouldLeave) {
        if (state.shouldLeave) onLoggedOut()
    }

    val firstName = state.caregiverName.trim().substringBefore(" ")

    ScreenContainer {
        // Encabezado: logo + campana
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            MedicationLogoBadge()
            Surface(
                modifier = Modifier.size(44.dp),
                shape = RoundedCornerShape(14.dp),
                color = Color.White,
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Notifications, contentDescription = "Notificaciones", tint = Navy)
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        // Saludo + etiqueta de rol
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (firstName.isNotEmpty()) "Hola, $firstName" else "Hola",
                color = InkDark,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f, fill = false)
            )
            Surface(shape = RoundedCornerShape(50), color = SuccessBg) {
                Text(
                    text = "Cuidador",
                    color = SuccessText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Text("Gestiona tus pacientes y medicamentos.", color = InkMuted, fontSize = 15.sp)

        // ---------- Mis pacientes ----------
        Spacer(Modifier.height(24.dp))
        SectionHeader("Mis pacientes")
        Spacer(Modifier.height(12.dp))
        when {
            state.patients.isNotEmpty() -> {
                state.patients.forEachIndexed { index, patient ->
                    PatientCard(
                        patient = patient,
                        highlighted = index == 0, // variante azul oscuro del diseño
                        onClick = { onPatientClick(patient) }
                    )
                    Spacer(Modifier.height(10.dp))
                }
            }
            state.isLoadingPatients -> {
                Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Navy)
                }
            }
            state.patientsError != null -> ErrorMessage(state.patientsError)
            else -> EmptyStateCard("Aún no tienes pacientes. Agrega uno para vincular su teléfono con un código QR.")
        }

        // ---------- Próximos medicamentos ----------
        Spacer(Modifier.height(14.dp))
        SectionHeader("Próximos medicamentos", actionText = "Ver todos", onAction = onSeeMedications)
        Spacer(Modifier.height(12.dp))
        EmptyStateCard("Sin medicamentos programados.")

        // ---------- Acciones rápidas ----------
        Spacer(Modifier.height(24.dp))
        SectionHeader("Acciones rápidas")
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            state.menuItems.forEach { item ->
                if (item.isPrimary) {
                    PrimaryButton(
                        text = item.title,
                        onClick = { onMenuItemClick(item) },
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    SecondaryButton(
                        text = item.title,
                        onClick = { onMenuItemClick(item) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Spacer(Modifier.height(24.dp))
        TextButton(
            onClick = viewModel::onLogout,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text("Cerrar sesión", color = InkMuted, fontSize = 14.sp)
        }
    }
}
