package com.example.medication.features.auth.presentation.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.medication.core.theme.InkDark
import com.example.medication.core.theme.InkMuted
import com.example.medication.core.theme.Navy
import com.example.medication.core.ui.ErrorMessage
import com.example.medication.core.ui.IconTextField
import com.example.medication.core.ui.MedicationLogoBadge
import com.example.medication.core.ui.PasswordIconField
import com.example.medication.core.ui.PrimaryButton
import com.example.medication.core.ui.PrivacyFooter
import com.example.medication.core.ui.ScreenContainer
import com.example.medication.features.auth.presentation.viewmodels.LoginViewModel

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    onNavigateToRegister: () -> Unit,
    onBack: () -> Unit,
    viewModel: LoginViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(state.isSuccess) {
        if (state.isSuccess) {
            Toast.makeText(context, "Sesión iniciada correctamente", Toast.LENGTH_SHORT).show()
            onLoginSuccess()
        }
    }

    ScreenContainer {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = InkDark)
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            MedicationLogoBadge(height = 56.dp)
            Spacer(Modifier.height(20.dp))
            Text(
                text = "Iniciar sesión",
                color = InkDark,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Accede para gestionar el cuidado de tus pacientes.",
                color = InkMuted,
                fontSize = 15.sp,
                textAlign = TextAlign.Center
            )
        }
        Spacer(Modifier.height(24.dp))

        // Tarjeta del formulario
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            shadowElevation = 4.dp
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                FieldLabel("Correo electrónico")
                IconTextField(
                    value = state.email,
                    onValueChange = viewModel::onEmailChange,
                    placeholder = "nombre@correo.com",
                    icon = Icons.Outlined.Email,
                    keyboardType = KeyboardType.Email,
                    enabled = !state.isLoading
                )

                Spacer(Modifier.height(16.dp))
                FieldLabel("Contraseña")
                PasswordIconField(
                    value = state.password,
                    onValueChange = viewModel::onPasswordChange,
                    placeholder = "••••••••",
                    enabled = !state.isLoading
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = {
                        Toast.makeText(context, "Próximamente", Toast.LENGTH_SHORT).show()
                    }) {
                        Text("¿Olvidaste tu contraseña?", color = Navy, fontSize = 13.sp)
                    }
                }

                ErrorMessage(state.error)
                Spacer(Modifier.height(8.dp))

                PrimaryButton(
                    text = "Iniciar sesión",
                    onClick = viewModel::onLoginClick,
                    isLoading = state.isLoading,
                    trailingIcon = Icons.AutoMirrored.Filled.ArrowForward
                )
            }
        }

        Spacer(Modifier.height(20.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("¿No tienes una cuenta?", color = InkMuted, fontSize = 14.sp)
            TextButton(onClick = onNavigateToRegister) {
                Text(
                    "Regístrate",
                    color = Navy,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    textDecoration = TextDecoration.Underline
                )
            }
        }

        Spacer(Modifier.height(32.dp))
        PrivacyFooter()
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun FieldLabel(text: String) {
    Text(text, color = InkDark, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    Spacer(Modifier.height(8.dp))
}
