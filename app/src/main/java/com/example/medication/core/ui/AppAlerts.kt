package com.example.medication.core.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.collectLatest

/** Tipos de alerta: cada acción tiene su color e icono. */
enum class AlertType(val color: Color, val icon: ImageVector, val title: String, val durationMs: Long) {
    SUCCESS(Color(0xFF1FA971), Icons.Outlined.CheckCircle, "Listo", 3000),
    ERROR(Color(0xFFE5484D), Icons.Outlined.ErrorOutline, "Algo salió mal", 5000),
    WARNING(Color(0xFFF5A524), Icons.Outlined.Warning, "Atención", 4500),
    INFO(Color(0xFF3E8BFF), Icons.Outlined.Info, "Aviso", 3500)
}

data class AppAlert(val type: AlertType, val message: String)

/**
 * Alertas modernas dentro de la app (reemplazan al Toast del sistema).
 * Se pueden llamar desde cualquier pantalla: AppAlerts.success("Guardado").
 */
object AppAlerts {
    internal val events = MutableSharedFlow<AppAlert>(extraBufferCapacity = 8)

    fun success(message: String) { events.tryEmit(AppAlert(AlertType.SUCCESS, message)) }
    fun error(message: String) { events.tryEmit(AppAlert(AlertType.ERROR, message)) }
    fun warning(message: String) { events.tryEmit(AppAlert(AlertType.WARNING, message)) }
    fun info(message: String) { events.tryEmit(AppAlert(AlertType.INFO, message)) }
}

/** Se coloca una sola vez sobre toda la navegación: muestra la alerta arriba, con animación. */
@Composable
fun AlertHost(modifier: Modifier = Modifier) {
    var current by remember { mutableStateOf<AppAlert?>(null) }
    var visible by remember { mutableStateOf(false) }
    // Se conserva la última para que el texto no desaparezca durante la animación de salida
    var shown by remember { mutableStateOf<AppAlert?>(null) }

    LaunchedEffect(Unit) {
        AppAlerts.events.collectLatest { alert ->
            current = alert
            shown = alert
            visible = true
            delay(alert.type.durationMs)
            visible = false
        }
    }

    Box(modifier = modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 16.dp, vertical = 8.dp)) {
        AnimatedVisibility(
            visible = visible,
            enter = slideInVertically { -it } + fadeIn(),
            exit = slideOutVertically { -it } + fadeOut()
        ) {
            shown?.let { AlertCard(it, onDismiss = { visible = false }) }
        }
    }
}

@Composable
private fun AlertCard(alert: AppAlert, onDismiss: () -> Unit) {
    val type = alert.type
    Surface(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onDismiss),
        shape = RoundedCornerShape(18.dp),
        color = Color(0xFF14233A),
        shadowElevation = 10.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(38.dp).clip(CircleShape).background(type.color.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(type.icon, contentDescription = null, tint = type.color, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(12.dp))
            androidx.compose.foundation.layout.Column(modifier = Modifier.weight(1f)) {
                Text(type.title, color = type.color, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text(alert.message, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}
