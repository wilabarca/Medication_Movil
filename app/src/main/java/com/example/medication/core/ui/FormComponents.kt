package com.example.medication.core.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.medication.core.theme.CardBorder
import com.example.medication.core.theme.InkDark
import com.example.medication.core.theme.InkMuted
import com.example.medication.core.theme.Navy
import com.example.medication.core.theme.ScreenBackground

/** Encabezado de sección del formulario: ícono + título. */
@Composable
fun FormSectionTitle(title: String, icon: ImageVector) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = Navy, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(10.dp))
        Text(title, color = InkDark, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
    }
}

/** Etiqueta en negrita sobre un campo. */
@Composable
fun FormLabel(text: String) {
    Text(text, color = InkDark, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    Spacer(Modifier.height(8.dp))
}

/** Texto pequeño debajo de un campo. */
@Composable
fun FormHint(text: String) {
    Spacer(Modifier.height(6.dp))
    Text(text, color = InkMuted, fontSize = 12.sp)
}

/** Campo de texto del formulario con fondo suave y texto de ayuda (varias líneas con minLines). */
@Composable
fun FormTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    minLines: Int = 1,
    keyboardType: KeyboardType = KeyboardType.Text,
    enabled: Boolean = true
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder, color = InkMuted) },
        singleLine = minLines == 1,
        minLines = minLines,
        enabled = enabled,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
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

/** Campo que no se escribe: al tocarlo ejecuta onClick (selector de fecha/hora) y muestra un ícono a la derecha. */
@Composable
fun PickerField(
    text: String,
    placeholder: String,
    trailingIcon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null
) {
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().heightIn(min = 56.dp),
        shape = RoundedCornerShape(14.dp),
        color = ScreenBackground,
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (leadingIcon != null) {
                Icon(leadingIcon, contentDescription = null, tint = Navy, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(12.dp))
            }
            Text(
                text = text.ifBlank { placeholder },
                color = if (text.isBlank()) InkMuted else InkDark,
                fontSize = 16.sp,
                modifier = Modifier.weight(1f)
            )
            Icon(trailingIcon, contentDescription = null, tint = Navy, modifier = Modifier.size(22.dp))
        }
    }
}

/**
 * Lista desplegable: al tocar el campo se abre un menú con todas las opciones.
 * itemContent permite dibujar cada opción a medida (p. ej. con avatar).
 */
@Composable
fun <T> DropdownField(
    selectedText: String,
    placeholder: String,
    options: List<T>,
    onSelected: (T) -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    enabled: Boolean = true,
    itemContent: @Composable (T) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    var fieldWidthPx by remember { mutableStateOf(0) }
    val fieldWidth = with(LocalDensity.current) { fieldWidthPx.toDp() }

    Column(modifier = modifier.fillMaxWidth()) {
        PickerField(
            text = selectedText,
            placeholder = placeholder,
            trailingIcon = Icons.Default.KeyboardArrowDown,
            leadingIcon = leadingIcon,
            onClick = { if (enabled) expanded = true },
            modifier = Modifier.onSizeChanged { fieldWidthPx = it.width }
        )
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.width(fieldWidth)
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { itemContent(option) },
                    onClick = {
                        expanded = false
                        onSelected(option)
                    }
                )
            }
        }
    }
}

/** Versión sencilla de DropdownField para opciones de texto. */
@Composable
fun TextDropdownField(
    selectedText: String,
    placeholder: String,
    options: List<String>,
    onSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    DropdownField(
        selectedText = selectedText,
        placeholder = placeholder,
        options = options,
        onSelected = onSelected,
        modifier = modifier
    ) { option ->
        Text(option, color = InkDark, fontSize = 15.sp)
    }
}
