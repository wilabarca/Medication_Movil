package com.example.medication.features.home.presentation.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.medication.core.theme.InkDark
import com.example.medication.core.theme.InkMuted
import com.example.medication.core.theme.Navy
import com.example.medication.core.ui.AppCard
import com.example.medication.core.ui.EmptyStateCard
import com.example.medication.core.ui.ErrorMessage
import com.example.medication.core.ui.MedicationLogoBadge
import com.example.medication.core.ui.PrimaryButton
import com.example.medication.core.ui.ScreenContainer
import com.example.medication.core.ui.SectionHeader
import com.example.medication.features.home.presentation.viewmodels.PatientHomeViewModel
import com.example.medication.features.medication.presentation.components.MedicationCard

@Composable
fun PatientHomeScreen(
    onLinkClick: () -> Unit,
    onChangeRole: () -> Unit,
    viewModel: PatientHomeViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    // Android 13+: sin este permiso la alarma suena pero no se ve la notificación
    val notificationPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* si lo niega, se vuelve a pedir la próxima vez que abra la app */ }

    LaunchedEffect(Unit) { viewModel.refresh() }

    LaunchedEffect(state.isLinked) {
        val needsPermission = Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        if (state.isLinked && needsPermission) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    ScreenContainer {
        MedicationLogoBadge()
        Spacer(Modifier.height(24.dp))

        if (!state.isLinked) {
            // ---------- Sin vincular: botón que abre el escáner ----------
            Text("Hola", color = InkDark, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text("Vincula tu teléfono para ver tus medicamentos.", color = InkMuted, fontSize = 15.sp)
            Spacer(Modifier.height(24.dp))

            AppCard {
                Column(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
                    Text("Vincular con mi cuidador", color = InkDark, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Pídele a tu cuidador que genere un código QR y escanéalo con este teléfono.",
                        color = InkMuted,
                        fontSize = 14.sp
                    )
                    Spacer(Modifier.height(16.dp))
                    PrimaryButton(text = "Vincular", onClick = onLinkClick)
                }
            }
            Spacer(Modifier.height(12.dp))
            ErrorMessage(state.error)

            Spacer(Modifier.height(16.dp))
            TextButton(onClick = onChangeRole, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                Text("Soy cuidador", color = InkMuted, fontSize = 14.sp)
            }
            return@ScreenContainer
        }

        // ---------- Vinculado: sus medicamentos y alarmas ----------
        Text(
            text = if (state.patientName.isNotEmpty()) "Hola, ${state.patientName}" else "Hola",
            color = InkDark,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = if (state.alarmCount > 0) "Tienes ${state.alarmCount} alarmas programadas en este teléfono."
            else "Tu teléfono está vinculado con tu cuidador.",
            color = InkMuted,
            fontSize = 15.sp
        )

        Spacer(Modifier.height(24.dp))
        SectionHeader("Mis medicamentos")
        Spacer(Modifier.height(12.dp))

        when {
            state.medications.isNotEmpty() -> {
                state.medications.forEach { medication ->
                    MedicationCard(medication)
                    Spacer(Modifier.height(10.dp))
                }
                if (state.isLoading) {
                    Text("Actualizando…", color = InkMuted, fontSize = 13.sp)
                }
            }
            state.isLoading -> {
                Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Navy)
                }
            }
            else -> EmptyStateCard("Tu cuidador aún no ha registrado medicamentos.")
        }

        if (state.error != null) {
            Spacer(Modifier.height(8.dp))
            ErrorMessage(state.error)
            TextButton(onClick = viewModel::refresh) {
                Text("Reintentar", color = Navy, fontWeight = FontWeight.SemiBold)
            }
        }

        Spacer(Modifier.height(24.dp))
        TextButton(
            onClick = viewModel::onUnlink,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text("Desvincular este teléfono", color = InkMuted, fontSize = 14.sp)
        }
    }
}
