package com.example.medication.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.medication.core.theme.AvatarBg
import com.example.medication.core.theme.CardBorder
import com.example.medication.core.theme.InkMuted
import com.example.medication.core.theme.Navy
import com.example.medication.core.theme.ScreenBackground
import com.example.medication.core.theme.SuccessBg
import com.example.medication.core.theme.SuccessText

/** Campo de texto del diseño: ícono dentro de un cuadro de color a la izquierda y texto de ayuda. */
@Composable
fun IconTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    enabled: Boolean = true,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailingContent: (@Composable () -> Unit)? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder, color = InkMuted) },
        leadingIcon = {
            Box(
                modifier = Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(AvatarBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = Navy, modifier = Modifier.size(20.dp))
            }
        },
        trailingIcon = trailingContent,
        singleLine = true,
        enabled = enabled,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        visualTransformation = visualTransformation,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Navy,
            unfocusedBorderColor = CardBorder,
            cursorColor = Navy,
            focusedContainerColor = ScreenBackground,
            unfocusedContainerColor = ScreenBackground,
            disabledContainerColor = ScreenBackground
        )
    )
}

/** Contraseña con candado a la izquierda y ojo para mostrar/ocultar. */
@Composable
fun PasswordIconField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    var visible by remember { mutableStateOf(false) }
    IconTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = placeholder,
        icon = Icons.Outlined.Lock,
        modifier = modifier,
        keyboardType = KeyboardType.Password,
        enabled = enabled,
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        trailingContent = {
            IconButton(onClick = { visible = !visible }) {
                Icon(
                    imageVector = if (visible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                    contentDescription = if (visible) "Ocultar contraseña" else "Mostrar contraseña",
                    tint = InkMuted
                )
            }
        }
    )
}

/** Pie de pantalla: "Tus datos de salud permanecen protegidos." */
@Composable
fun PrivacyFooter(modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Outlined.VerifiedUser, contentDescription = null, tint = SuccessText, modifier = Modifier.size(18.dp))
            Box(Modifier.width(8.dp))
            Text("Tus datos de salud permanecen protegidos.", color = InkMuted, fontSize = 13.sp)
        }
        Box(Modifier.height(10.dp))
        // Aviso legal/médico de la propuesta del proyecto
        Surface(shape = RoundedCornerShape(12.dp), color = InkMuted.copy(alpha = 0.08f)) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Outlined.Info, contentDescription = null, tint = InkMuted, modifier = Modifier.size(16.dp))
                Box(Modifier.width(8.dp))
                Text(
                    "Medication es una herramienta de organización y no sustituye el criterio médico profesional.",
                    color = InkMuted,
                    fontSize = 12.sp
                )
            }
        }
    }
}

/** Etiqueta redonda de rol: "Cuidador" / "Paciente". */
@Composable
fun RoleBadge(text: String, modifier: Modifier = Modifier) {
    Surface(modifier = modifier, shape = RoundedCornerShape(50), color = SuccessBg) {
        Text(
            text = text,
            color = SuccessText,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}
