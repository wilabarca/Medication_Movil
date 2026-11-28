package com.example.medication.features.medication.presentation.components

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.medication.core.theme.AvatarBg
import com.example.medication.core.theme.ErrorRed
import com.example.medication.core.theme.InkDark
import com.example.medication.core.theme.InkMuted
import com.example.medication.core.theme.Navy
import com.example.medication.core.util.formatTime12h
import com.example.medication.core.ui.AppCard
import com.example.medication.features.medication.domain.entities.Medication

/** Tarjeta de medicamento: la usa el paciente (solo ver) y el cuidador (con opción de editar y eliminar). */
@Composable
fun MedicationCard(
    medication: Medication,
    modifier: Modifier = Modifier,
    onEdit: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null
) {
    val photo = remember(medication.photo) {
        medication.photo?.let { BitmapFactory.decodeByteArray(it, 0, it.size)?.asImageBitmap() }
    }
    val activeSchedules = medication.schedules.filter { it.enabled }

    AppCard(modifier = modifier) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                if (photo != null) {
                    Image(
                        bitmap = photo,
                        contentDescription = "Foto de ${medication.name}",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(72.dp).clip(RoundedCornerShape(12.dp))
                    )
                } else {
                    Box(
                        modifier = Modifier.size(72.dp).clip(RoundedCornerShape(12.dp)).background(AvatarBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = medication.name.take(1).uppercase(),
                            color = Navy,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(medication.name, color = InkDark, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(2.dp))
                    Text(medication.dosage, color = InkMuted, fontSize = 14.sp)
                    if (!medication.instructions.isNullOrBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text(medication.instructions, color = InkMuted, fontSize = 13.sp)
                    }
                }
            }

            if (activeSchedules.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                activeSchedules.forEach { schedule ->
                    Row(modifier = Modifier.padding(vertical = 2.dp)) {
                        Text(
                            formatTime12h(schedule.time),
                            color = Navy,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.width(96.dp)
                        )
                        Text(formatDays(schedule.daysOfWeek), color = InkMuted, fontSize = 13.sp)
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            Text(
                text = if (medication.endDate != null) "Del ${medication.startDate} al ${medication.endDate}"
                else "Desde el ${medication.startDate}",
                color = InkMuted,
                fontSize = 12.sp
            )

            if (onEdit != null || onDelete != null) {
                Row {
                    if (onEdit != null) {
                        TextButton(onClick = onEdit) {
                            Text("Editar", color = Navy, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    if (onDelete != null) {
                        TextButton(onClick = onDelete) {
                            Text("Eliminar", color = ErrorRed, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

private val DAY_NAMES = listOf("Dom", "Lun", "Mar", "Mié", "Jue", "Vie", "Sáb")

/** Texto de los días: "Todos los días" o "Lun, Mié, Vie". Lo usa también el detalle del paciente. */
fun formatDays(days: List<Int>): String =
    if (days.size == 7) "Todos los días"
    else days.sorted().joinToString(", ") { DAY_NAMES.getOrElse(it) { "?" } }
