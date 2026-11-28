package com.example.medication.features.auth.presentation.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.medication.core.theme.InkDark
import com.example.medication.core.theme.InkMuted
import com.example.medication.core.theme.Navy
import com.example.medication.core.ui.AppTextField
import com.example.medication.core.ui.ErrorMessage
import com.example.medication.core.ui.PasswordField
import com.example.medication.core.ui.PrimaryButton
import com.example.medication.core.ui.ScreenContainer
import com.example.medication.core.ui.ScreenTitle
import com.example.medication.features.auth.presentation.viewmodels.RegisterViewModel

@Composable
fun RegisterScreen(
    onRegisterSuccess: () -> Unit,
    onNavigateToLogin: () -> Unit,
    onBack: () -> Unit,
    viewModel: RegisterViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(state.isSuccess) {
        if (state.isSuccess) {
            Toast.makeText(context, "Cuenta creada correctamente. ¡Bienvenido!", Toast.LENGTH_LONG).show()
            onRegisterSuccess()
        }
    }

    ScreenContainer {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = InkDark)
        }
        Spacer(Modifier.height(16.dp))
        ScreenTitle(
            title = "Crear cuenta de cuidador",
            subtitle = "Registra a tus pacientes y programa sus medicamentos."
        )
        Spacer(Modifier.height(28.dp))

        AppTextField(
            value = state.name,
            onValueChange = viewModel::onNameChange,
            label = "Nombre completo",
            enabled = !state.isLoading
        )
        Spacer(Modifier.height(14.dp))
        AppTextField(
            value = state.email,
            onValueChange = viewModel::onEmailChange,
            label = "Correo electrónico",
            keyboardType = KeyboardType.Email,
            enabled = !state.isLoading
        )
        Spacer(Modifier.height(14.dp))
        PasswordField(
            value = state.password,
            onValueChange = viewModel::onPasswordChange,
            label = "Contraseña (mínimo 8 caracteres)",
            enabled = !state.isLoading
        )
        Spacer(Modifier.height(14.dp))
        PasswordField(
            value = state.confirmPassword,
            onValueChange = viewModel::onConfirmPasswordChange,
            label = "Confirmar contraseña",
            enabled = !state.isLoading
        )

        Spacer(Modifier.height(12.dp))
        ErrorMessage(state.error)
        Spacer(Modifier.height(20.dp))

        PrimaryButton(
            text = "Crear cuenta",
            onClick = viewModel::onRegisterClick,
            isLoading = state.isLoading
        )

        Spacer(Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("¿Ya tienes cuenta?", color = InkMuted, fontSize = 14.sp)
            TextButton(onClick = onNavigateToLogin) {
                Text("Inicia sesión", color = Navy, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            }
        }
    }
}
