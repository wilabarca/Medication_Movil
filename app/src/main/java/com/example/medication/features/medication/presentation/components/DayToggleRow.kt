package com.example.medication.features.medication.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.medication.core.theme.CardBorder
import com.example.medication.core.theme.InkMuted
import com.example.medication.core.theme.Navy

// Índices 0..6 = domingo..sábado (igual que el backend)
private val DAY_LABELS = listOf("D", "L", "M", "M", "J", "V", "S")

@Composable
fun DayToggleRow(
    selected: Set<Int>,
    onToggle: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        DAY_LABELS.forEachIndexed { index, label ->
            val isOn = index in selected
            Surface(
                onClick = { onToggle(index) },
                modifier = Modifier.weight(1f).height(40.dp),
                shape = RoundedCornerShape(10.dp),
                color = if (isOn) Navy else Color.White,
                border = BorderStroke(1.dp, if (isOn) Navy else CardBorder)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = label,
                        color = if (isOn) Color.White else InkMuted,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}
