package com.example.medication.features.patientprofiles.presentation.screens

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.medication.core.theme.InkDark
import com.example.medication.core.theme.InkMuted
import com.example.medication.core.theme.Navy
import com.example.medication.core.theme.SuccessText
import com.example.medication.core.ui.AppCard
import com.example.medication.core.ui.BackButton
import com.example.medication.core.ui.ErrorMessage
import com.example.medication.core.ui.PrimaryButton
import com.example.medication.core.ui.ScreenContainer
import com.example.medication.core.ui.ScreenTitle
import com.example.medication.core.ui.SecondaryButton
import com.example.medication.features.patientprofiles.presentation.viewmodels.PatientQrViewModel

@Composable
fun PatientQrScreen(
    onBack: () -> Unit,
    viewModel: PatientQrViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val patient = state.patient
    val context = LocalContext.current

    // Aviso en el teléfono del cuidador cuando el paciente escanea el QR
    LaunchedEffect(state.isLinked) {
        if (state.isLinked) {
            val name = state.patient?.name
            val message = if (name.isNullOrBlank()) "Paciente vinculado correctamente"
            else "$name se vinculó correctamente"
            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
        }
    }

    ScreenContainer {
        BackButton(onBack)
        Spacer(Modifier.height(16.dp))

        if (state.isLinked && patient != null) {
            // El paciente ya escaneó: se muestra su información
            ScreenTitle(
                title = "¡Paciente vinculado!",
                subtitle = "El teléfono de ${patient.name} ya quedó conectado."
            )
            Spacer(Modifier.height(24.dp))
            AppCard {
                Column(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
                    Text("Paciente", color = InkMuted, fontSize = 13.sp)
                    Text(patient.name, color = InkDark, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))
                    patient.age?.let { InfoRow("Edad", "$it años") }
                    patient.gender?.let { InfoRow("Sexo", it) }
                    InfoRow("Estado", "Vinculado", valueColor = SuccessText)
                }
            }
            Spacer(Modifier.height(20.dp))
            PrimaryButton(text = "Listo", onClick = onBack)
            return@ScreenContainer
        }

        ScreenTitle(
            title = if (patient != null) "Vincular a ${patient.name}" else "Vincular paciente",
            subtitle = "Pídele que abra Medication, toque \"Vincular\" y escanee este código."
        )
        Spacer(Modifier.height(24.dp))

        AppCard {
            Column(
                modifier = Modifier.fillMaxWidth().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val qr = state.qr
                when {
                    state.isLoading -> CircularProgressIndicator(color = Navy)
                    qr != null -> {
                        Image(
                            bitmap = qr.asImageBitmap(),
                            contentDescription = "Código QR de vinculación",
                            filterQuality = FilterQuality.None,
                            modifier = Modifier.size(240.dp)
                        )
                        Spacer(Modifier.height(16.dp))
                        Text(
                            text = state.code.orEmpty().chunked(3).joinToString(" "),
                            color = Navy,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 4.sp
                        )
                        Spacer(Modifier.height(4.dp))
                        Text("Vence en 10 minutos y solo sirve una vez.", color = InkMuted, fontSize = 13.sp)
                        Spacer(Modifier.height(10.dp))
                        Text("Esperando que el paciente escanee…", color = InkMuted, fontSize = 13.sp)
                    }
                    else -> ErrorMessage(state.error)
                }
            }
        }

        Spacer(Modifier.height(20.dp))
        SecondaryButton(
            text = "Generar nuevo código",
            onClick = viewModel::onRegenerate,
            enabled = !state.isLoading
        )
        Spacer(Modifier.height(12.dp))
        PrimaryButton(text = "Listo", onClick = onBack)
    }
}

@Composable
private fun InfoRow(label: String, value: String, valueColor: androidx.compose.ui.graphics.Color = InkDark) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(label, color = InkMuted, fontSize = 13.sp)
        Text(value, color = valueColor, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
    }
}
