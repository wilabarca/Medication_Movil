package com.example.medication.features.patients.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.medication.core.theme.CardBorder
import com.example.medication.core.theme.InkDark
import com.example.medication.core.theme.Navy

/** Código de vinculación en casillas (una por carácter). */
@Composable
fun CodeInputField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    length: Int = 6,
    enabled: Boolean = true
) {
    BasicTextField(
        value = value,
        onValueChange = { if (it.length <= length) onValueChange(it) },
        enabled = enabled,
        singleLine = true,
        modifier = modifier,
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Characters,
            keyboardType = KeyboardType.Ascii,
            imeAction = ImeAction.Done
        ),
        decorationBox = { innerTextField ->
            Box(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    repeat(length) { index ->
                        CodeBox(
                            char = value.getOrNull(index)?.toString().orEmpty(),
                            isActive = enabled && index == value.length.coerceAtMost(length - 1),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                // El campo real queda encima, invisible, para recibir el teclado
                Box(modifier = Modifier.matchParentSize().alpha(0f)) { innerTextField() }
            }
        }
    )
}

@Composable
private fun CodeBox(char: String, isActive: Boolean, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.height(56.dp),
        shape = RoundedCornerShape(12.dp),
        color = Color.White,
        border = BorderStroke(if (isActive) 2.dp else 1.dp, if (isActive) Navy else CardBorder)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(char, color = InkDark, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }
    }
}
