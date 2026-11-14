package com.example.medication.features.patientprofiles.presentation.screens

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.medication.core.ui.AppTextField
import com.example.medication.core.ui.BackButton
import com.example.medication.core.ui.ErrorMessage
import com.example.medication.core.ui.PrimaryButton
import com.example.medication.core.ui.ScreenContainer
import com.example.medication.core.ui.ScreenTitle
import com.example.medication.features.patientprofiles.presentation.viewmodels.AddPatientViewModel

@Composable
fun AddPatientScreen(
    onBack: () -> Unit,
    onPatientCreated: (patientId: String) -> Unit,
    viewModel: AddPatientViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(state.createdPatientId) {
        state.createdPatientId?.let(onPatientCreated)
    }

    ScreenContainer {
        BackButton(onBack)
        Spacer(Modifier.height(16.dp))
        ScreenTitle(
            title = "Generar QR",
            subtitle = "Registra al paciente y genera el código QR para vincular su teléfono."
        )
        Spacer(Modifier.height(28.dp))

        AppTextField(
            value = state.name,
            onValueChange = viewModel::onNameChange,
            label = "Nombre del paciente",
            enabled = !state.isLoading
        )
        Spacer(Modifier.height(14.dp))
        AppTextField(
            value = state.age,
            onValueChange = viewModel::onAgeChange,
            label = "Edad (opcional)",
            keyboardType = KeyboardType.Number,
            enabled = !state.isLoading
        )
        Spacer(Modifier.height(14.dp))
        AppTextField(
            value = state.gender,
            onValueChange = viewModel::onGenderChange,
            label = "Sexo (opcional)",
            enabled = !state.isLoading
        )

        Spacer(Modifier.height(12.dp))
        ErrorMessage(state.error)
        Spacer(Modifier.height(20.dp))

        PrimaryButton(
            text = "Generar QR",
            onClick = viewModel::onSaveClick,
            isLoading = state.isLoading
        )
    }
}
