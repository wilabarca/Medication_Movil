package com.example.medication.features.auth.presentation.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.medication.core.theme.AvatarBg
import com.example.medication.core.theme.CardBorder
import com.example.medication.core.theme.InkDark
import com.example.medication.core.theme.InkMuted
import com.example.medication.core.theme.Navy
import com.example.medication.core.theme.ScreenBackground
import com.example.medication.core.theme.SuccessBg
import com.example.medication.core.theme.SuccessText

/**
 * Opción de rol del diseño: ícono en cuadro de color, título, descripción y flecha en círculo.
 * highlighted = borde verde (variante "Soy cuidador").
 */
@Composable
fun RoleOptionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    highlighted: Boolean = false
) {
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        border = BorderStroke(
            width = if (highlighted) 1.5.dp else 1.dp,
            color = if (highlighted) SuccessText.copy(alpha = 0.55f) else CardBorder
        )
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (highlighted) SuccessBg else AvatarBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = if (highlighted) SuccessText else Navy)
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = InkDark, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(2.dp))
                Text(subtitle, color = InkMuted, fontSize = 13.sp)
            }
            Spacer(Modifier.width(8.dp))
            Box(
                modifier = Modifier.size(34.dp).clip(CircleShape).background(ScreenBackground),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = Navy)
            }
        }
    }
}
