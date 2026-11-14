package com.example.medication.features.patientprofiles.presentation.components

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.medication.core.theme.AvatarBg
import com.example.medication.core.theme.InkDark
import com.example.medication.core.theme.InkMuted
import com.example.medication.core.theme.Navy
import com.example.medication.core.theme.NavyLight
import com.example.medication.core.theme.SuccessText
import com.example.medication.core.ui.AppCard
import com.example.medication.features.patientprofiles.domain.entities.Patient

/** Tarjeta de paciente del home. highlighted = variante azul oscuro del diseño. */
@Composable
fun PatientCard(
    patient: Patient,
    highlighted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val container = if (highlighted) Navy else Color.White
    val titleColor = if (highlighted) Color.White else InkDark
    val subtitleColor = if (highlighted) Color.White.copy(alpha = 0.75f) else InkMuted
    val avatarBg = if (highlighted) NavyLight else AvatarBg
    val avatarText = if (highlighted) Color.White else Navy

    val details = listOfNotNull(patient.age?.let { "$it años" }, patient.gender).joinToString(" · ")
    val statusText = if (patient.isLinked) "Vinculado" else "Sin vincular · toca para generar QR"
    val statusColor = when {
        patient.isLinked && highlighted -> Color(0xFFB7F0DC)
        patient.isLinked -> SuccessText
        else -> subtitleColor
    }

    AppCard(modifier = modifier, onClick = onClick, containerColor = container) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(44.dp).clip(CircleShape).background(avatarBg),
                contentAlignment = Alignment.Center
            ) {
                Text(initialsOf(patient.name), color = avatarText, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(patient.name, color = titleColor, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(2.dp))
                if (details.isNotEmpty()) {
                    Text(details, color = subtitleColor, fontSize = 13.sp)
                }
                Text(statusText, color = statusColor, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            }
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = if (highlighted) Color.White else Navy
            )
        }
    }
}

private fun initialsOf(name: String): String =
    name.trim().split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
