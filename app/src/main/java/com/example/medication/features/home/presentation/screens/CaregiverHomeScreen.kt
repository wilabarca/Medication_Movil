package com.example.medication.features.home.presentation.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.medication.core.theme.CardBorder
import com.example.medication.core.theme.InkDark
import com.example.medication.core.theme.InkMuted
import com.example.medication.core.theme.Mint
import com.example.medication.core.theme.Navy
import com.example.medication.core.ui.AppCard
import com.example.medication.core.ui.CaregiverScaffold
import com.example.medication.core.ui.CaregiverTab
import com.example.medication.core.ui.EmptyStateCard
import com.example.medication.core.ui.ErrorMessage
import com.example.medication.core.ui.MedicationLogoBadge
import com.example.medication.core.ui.RoleBadge
import com.example.medication.core.ui.SectionHeader
import com.example.medication.core.util.formatTime12h
import com.example.medication.features.home.domain.entitie.CaregiverMenuItem
import com.example.medication.features.home.presentation.viewmodels.CaregiverHomeViewModel
import com.example.medication.features.medication.domain.usecases.UpcomingDose
import com.example.medication.features.patientprofiles.domain.entities.Patient
import com.example.medication.features.patientprofiles.presentation.components.PatientCard

@Composable
fun CaregiverHomeScreen(
    onLoggedOut: () -> Unit,
    onMenuItemClick: (CaregiverMenuItem) -> Unit,
    onPatientClick: (Patient) -> Unit,
    onSeeMedications: () -> Unit,
    onTabSelected: (CaregiverTab) -> Unit,
    viewModel: CaregiverHomeViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    // Se ejecuta cada vez que el home vuelve a mostrarse
    LaunchedEffect(Unit) { viewModel.refreshPatients() }

    LaunchedEffect(state.shouldLeave) {
        if (state.shouldLeave) onLoggedOut()
    }

    // Si el nombre guardado es un correo, se muestra solo la parte antes de la @
    val firstName = state.caregiverName.trim().substringBefore("@").substringBefore(" ")

    CaregiverScaffold(selected = CaregiverTab.HOME, onTabSelected = onTabSelected) {
        // Encabezado: solo el logo
        MedicationLogoBadge(height = 52.dp)

        Spacer(Modifier.height(20.dp))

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
            RoleBadge("Cuidador")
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
        when {
            state.upcomingDoses.isNotEmpty() -> {
                state.upcomingDoses.forEach { dose ->
                    UpcomingDoseCard(
                        dose = dose,
                        onClick = {
                            state.patients.firstOrNull { it.id == dose.patientId }?.let(onPatientClick)
                        }
                    )
                    Spacer(Modifier.height(10.dp))
                }
            }
            state.isLoadingUpcoming -> {
                Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Navy)
                }
            }
            else -> EmptyStateCard("Sin medicamentos programados.")
        }

        // ---------- Acciones rápidas ----------
        Spacer(Modifier.height(24.dp))
        SectionHeader("Acciones rápidas")
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            state.menuItems.forEach { item ->
                QuickAction(
                    title = item.title,
                    icon = if (item.id == "generate_qr") Icons.Outlined.PersonAdd else Icons.Default.Add,
                    primary = item.isPrimary,
                    onClick = { onMenuItemClick(item) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(Modifier.height(8.dp))
    }
}

/** Una toma próxima: hora en 12 h y día, medicamento, dosis, paciente y flecha. */
@Composable
private fun UpcomingDoseCard(dose: UpcomingDose, onClick: () -> Unit) {
    AppCard(onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.width(92.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(formatTime12h(dose.time), color = Navy, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text(dose.dayLabel, color = InkMuted, fontSize = 12.sp)
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(dose.medicationName, color = InkDark, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Text(dose.dosage, color = InkMuted, fontSize = 13.sp)
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Person, contentDescription = null, tint = InkMuted, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(dose.patientName, color = InkMuted, fontSize = 13.sp)
                }
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = Navy)
        }
    }
}

/** Botón grande con ícono arriba y texto abajo (acciones rápidas del diseño). */
@Composable
private fun QuickAction(
    title: String,
    icon: ImageVector,
    primary: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(84.dp),
        shape = RoundedCornerShape(16.dp),
        color = if (primary) Navy else Color.White,
        border = BorderStroke(1.dp, if (primary) Navy else CardBorder)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = null, tint = if (primary) Mint else Navy, modifier = Modifier.size(24.dp))
            Spacer(Modifier.height(6.dp))
            Text(
                text = title,
                color = if (primary) Color.White else Navy,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )
        }
    }
}
