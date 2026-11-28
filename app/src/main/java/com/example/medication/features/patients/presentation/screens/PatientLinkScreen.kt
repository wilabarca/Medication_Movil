package com.example.medication.features.patients.presentation.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.medication.core.theme.InkMuted
import com.example.medication.core.ui.BackButton
import com.example.medication.core.ui.ErrorMessage
import com.example.medication.core.ui.PrimaryButton
import com.example.medication.core.ui.ScreenContainer
import com.example.medication.core.ui.ScreenTitle
import com.example.medication.core.ui.SecondaryButton
import com.example.medication.features.patients.presentation.components.CodeInputField
import com.example.medication.features.patients.presentation.viewmodels.PatientLinkViewModel

@Composable
fun PatientLinkScreen(
    onBack: () -> Unit,
    onLinked: () -> Unit,
    viewModel: PatientLinkViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(state.isLinked) {
        if (state.isLinked) {
            Toast.makeText(context, "Teléfono vinculado correctamente con tu cuidador", Toast.LENGTH_LONG).show()
            onLinked()
        }
    }

    ScreenContainer {
        BackButton(onBack)
        Spacer(Modifier.height(16.dp))
        ScreenTitle(
            title = "Vincular con tu cuidador",
            subtitle = "Escanea el código QR que aparece en el teléfono de tu cuidador."
        )
        Spacer(Modifier.height(28.dp))

        PrimaryButton(
            text = "Escanear código QR",
            onClick = { viewModel.onScanClick(context) },
            isLoading = state.isLoading
        )

        Spacer(Modifier.height(24.dp))
        Text(
            text = "o escribe el código de 6 caracteres",
            color = InkMuted,
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        CodeInputField(
            value = state.code,
            onValueChange = viewModel::onCodeChange,
            enabled = !state.isLoading
        )
        Spacer(Modifier.height(12.dp))
        SecondaryButton(
            text = "Vincular con código",
            onClick = viewModel::onLinkClick,
            enabled = !state.isLoading && state.code.length == 6
        )

        Spacer(Modifier.height(12.dp))
        ErrorMessage(state.error)
    }
}
