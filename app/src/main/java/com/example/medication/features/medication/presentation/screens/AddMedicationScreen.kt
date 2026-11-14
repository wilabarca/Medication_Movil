package com.example.medication.features.medication.presentation.screens

import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.medication.core.theme.ErrorRed
import com.example.medication.core.theme.InkDark
import com.example.medication.core.theme.InkMuted
import com.example.medication.core.theme.Navy
import com.example.medication.core.ui.AppCard
import com.example.medication.core.ui.AppTextField
import com.example.medication.core.ui.BackButton
import com.example.medication.core.ui.EmptyStateCard
import com.example.medication.core.ui.ErrorMessage
import com.example.medication.core.ui.PrimaryButton
import com.example.medication.core.ui.ScreenContainer
import com.example.medication.core.ui.ScreenTitle
import com.example.medication.core.ui.SecondaryButton
import com.example.medication.features.medication.presentation.components.ChoiceChip
import com.example.medication.features.medication.presentation.components.DayToggleRow
import com.example.medication.features.medication.presentation.components.showDatePicker
import com.example.medication.features.medication.presentation.components.showTimePicker
import com.example.medication.features.medication.presentation.viewmodels.AddMedicationViewModel

@Composable
fun AddMedicationScreen(
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: AddMedicationViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(state.isSaved) {
        if (state.isSaved) onSaved()
    }

    // Cámara del sistema: la foto queda en el archivo temporal que prepara el ViewModel
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        viewModel.onPhotoResult(success)
    }

    val photoBitmap = remember(state.photo) {
        state.photo?.let { BitmapFactory.decodeByteArray(it, 0, it.size)?.asImageBitmap() }
    }

    ScreenContainer {
        BackButton(onBack)
        Spacer(Modifier.height(16.dp))
        ScreenTitle(
            title = "Agregar medicamento",
            subtitle = "Tu paciente recibirá la alarma en su teléfono."
        )

        // ---------- Paciente ----------
        Spacer(Modifier.height(24.dp))
        Label("Paciente")
        when {
            state.isLoadingPatients -> CircularProgressIndicator(color = Navy)
            state.patients.isEmpty() -> EmptyStateCard("Primero registra un paciente con \"Generar QR\".")
            else -> Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                state.patients.forEach { patient ->
                    ChoiceChip(
                        text = patient.name,
                        selected = patient.id == state.patientId,
                        onClick = { viewModel.onPatientSelected(patient.id) }
                    )
                }
            }
        }

        // ---------- Datos ----------
        Spacer(Modifier.height(20.dp))
        AppTextField(
            value = state.name,
            onValueChange = viewModel::onNameChange,
            label = "Nombre del medicamento",
            enabled = !state.isSaving
        )
        Spacer(Modifier.height(12.dp))
        AppTextField(
            value = state.dosage,
            onValueChange = viewModel::onDosageChange,
            label = "Dosis (ej. 500 mg · 1 tableta)",
            enabled = !state.isSaving
        )
        Spacer(Modifier.height(12.dp))
        AppTextField(
            value = state.instructions,
            onValueChange = viewModel::onInstructionsChange,
            label = "Indicaciones (opcional)",
            enabled = !state.isSaving
        )

        // ---------- Foto ----------
        Spacer(Modifier.height(20.dp))
        Label("Foto del medicamento")
        AppCard {
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                if (photoBitmap != null) {
                    Image(
                        bitmap = photoBitmap,
                        contentDescription = "Foto del medicamento",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth().height(180.dp).clip(RoundedCornerShape(12.dp))
                    )
                    Spacer(Modifier.height(12.dp))
                } else {
                    Text(
                        "Ayuda a tu paciente a reconocer la caja o las pastillas.",
                        color = InkMuted,
                        fontSize = 13.sp
                    )
                    Spacer(Modifier.height(12.dp))
                }
                SecondaryButton(
                    text = if (state.photo == null) "Tomar foto" else "Volver a tomar",
                    onClick = { cameraLauncher.launch(viewModel.preparePhotoUri()) },
                    enabled = !state.isProcessingPhoto && !state.isSaving
                )
                if (state.isProcessingPhoto) {
                    Spacer(Modifier.height(8.dp))
                    Text("Procesando foto…", color = InkMuted, fontSize = 13.sp)
                }
                if (state.photo != null) {
                    TextButton(onClick = viewModel::onRemovePhoto) {
                        Text("Quitar foto", color = ErrorRed, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        // ---------- Fechas ----------
        Spacer(Modifier.height(20.dp))
        Label("Tratamiento")
        SecondaryButton(
            text = "Inicio: ${state.startDate}",
            onClick = { showDatePicker(context, state.startDate, viewModel::onStartDatePicked) }
        )
        Spacer(Modifier.height(10.dp))
        if (state.endDate.isBlank()) {
            SecondaryButton(
                text = "Fin (opcional)",
                onClick = { showDatePicker(context, state.startDate, viewModel::onEndDatePicked) }
            )
        } else {
            SecondaryButton(
                text = "Fin: ${state.endDate}",
                onClick = { showDatePicker(context, state.endDate, viewModel::onEndDatePicked) }
            )
            TextButton(onClick = viewModel::onClearEndDate) {
                Text("Quitar fecha final", color = InkMuted, fontSize = 13.sp)
            }
        }

        // ---------- Horarios ----------
        Spacer(Modifier.height(20.dp))
        Label("Horarios de la alarma")
        state.schedules.forEachIndexed { index, schedule ->
            AppCard {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(schedule.time, color = Navy, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        TextButton(onClick = { viewModel.onRemoveSchedule(index) }) {
                            Text("Quitar", color = ErrorRed, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    DayToggleRow(
                        selected = schedule.days,
                        onToggle = { day -> viewModel.onToggleDay(index, day) }
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
        }
        SecondaryButton(
            text = "+ Agregar horario",
            onClick = { showTimePicker(context, viewModel::onAddSchedule) }
        )

        // ---------- Guardar ----------
        Spacer(Modifier.height(16.dp))
        ErrorMessage(state.error)
        Spacer(Modifier.height(16.dp))
        PrimaryButton(
            text = "Guardar medicamento",
            onClick = viewModel::onSaveClick,
            isLoading = state.isSaving,
            enabled = !state.isProcessingPhoto
        )
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun Label(text: String) {
    Text(text, color = InkDark, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
    Spacer(Modifier.height(10.dp))
}
