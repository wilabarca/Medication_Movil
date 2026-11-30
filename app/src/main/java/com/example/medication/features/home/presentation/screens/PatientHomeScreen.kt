package com.example.medication.features.home.presentation.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.os.Build
import com.example.medication.core.ui.AppAlerts
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.Medication
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.medication.core.theme.AvatarBg
import com.example.medication.core.theme.CardBorder
import com.example.medication.core.theme.ScreenBackground
import com.example.medication.core.theme.ErrorRed
import com.example.medication.core.theme.InkDark
import com.example.medication.core.theme.InkMuted
import com.example.medication.core.theme.Mint
import com.example.medication.core.theme.Navy
import com.example.medication.core.theme.SuccessBg
import com.example.medication.core.theme.SuccessText
import com.example.medication.core.ui.AppCard
import com.example.medication.core.ui.EmptyStateCard
import com.example.medication.core.ui.LogoutConfirmDialog
import com.example.medication.core.ui.ErrorMessage
import com.example.medication.core.ui.MedicationLogoBadge
import com.example.medication.core.ui.PatientScaffold
import com.example.medication.core.ui.PatientTab
import com.example.medication.core.ui.PrimaryButton
import com.example.medication.core.ui.RoleBadge
import com.example.medication.core.ui.ScreenContainer
import com.example.medication.core.util.canPostNotifications
import com.example.medication.core.util.canScheduleExactAlarms
import com.example.medication.core.util.formatTime12h
import com.example.medication.core.util.openExactAlarmSettings
import com.example.medication.core.util.openNotificationSettings
import com.example.medication.features.home.presentation.viewmodels.PatientHomeViewModel
import com.example.medication.features.medication.domain.entities.Medication
import com.example.medication.features.medication.domain.usecases.UpcomingDose
import com.example.medication.features.medication.domain.usecases.upcomingDosesOf
import com.example.medication.features.medication.presentation.components.formatDays
import com.example.medication.features.medication.presentation.components.scheduleSummary

@Composable
fun PatientHomeScreen(
    onLinkClick: () -> Unit,
    onChangeRole: () -> Unit,
    viewModel: PatientHomeViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    var tabName by rememberSaveable { mutableStateOf(PatientTab.HOME.name) }
    val tab = PatientTab.valueOf(tabName)

    // Android 13+: sin este permiso la alarma suena pero no se ve la notificación
    val notificationPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* si lo niega, se vuelve a pedir la próxima vez que abra la app */ }

    // Avisos de permisos: se revisan cada vez que la app vuelve al frente (p. ej. al volver de Ajustes)
    var notificationsOk by remember { mutableStateOf(true) }
    var exactAlarmsOk by remember { mutableStateOf(true) }
    var confirmUnlink by remember { mutableStateOf(false) }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                notificationsOk = canPostNotifications(context)
                exactAlarmsOk = canScheduleExactAlarms(context)
                viewModel.refresh()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Mensajes de éxito (actualizado, desvinculado…)
    LaunchedEffect(state.message) {
        state.message?.let {
            AppAlerts.success(it)
            viewModel.onMessageShown()
        }
    }

    LaunchedEffect(state.isLinked) {
        val needsPermission = Build.VERSION.SDK_INT >= 33 &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED
        if (state.isLinked && needsPermission) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    // ---------- Sin vincular: botón que abre el escáner ----------
    if (!state.isLinked) {
        ScreenContainer {
            MedicationLogoBadge(height = 52.dp)
            Spacer(Modifier.height(24.dp))
            Text("Hola", color = InkDark, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text("Vincula tu teléfono para ver tus medicamentos.", color = InkMuted, fontSize = 15.sp)
            Spacer(Modifier.height(24.dp))

            AppCard {
                Column(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
                    Text("Vincular con mi cuidador", color = InkDark, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Pídele a tu cuidador que genere un código QR y escanéalo con este teléfono.",
                        color = InkMuted,
                        fontSize = 14.sp
                    )
                    Spacer(Modifier.height(16.dp))
                    PrimaryButton(text = "Vincular", onClick = onLinkClick)
                }
            }
            Spacer(Modifier.height(12.dp))
            ErrorMessage(state.error)

            Spacer(Modifier.height(16.dp))
            TextButton(onClick = onChangeRole, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                Text("Soy cuidador", color = InkMuted, fontSize = 14.sp)
            }
        }
        return
    }

    // ---------- Vinculado ----------
    // Próxima toma calculada con la copia local (funciona sin internet)
    val nextDose = remember(state.medications) { upcomingDosesOf(state.medications).firstOrNull() }

    PatientScaffold(
        selected = tab,
        onTabSelected = { tabName = it.name },
        onLogout = onChangeRole
    ) {
        MedicationLogoBadge(height = 44.dp)
        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (state.patientName.isNotEmpty()) "Hola, ${state.patientName.substringBefore(" ")}" else "Hola",
                color = InkDark,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f, fill = false)
            )
            RoleBadge("Paciente")
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = when {
                state.alarmCount == 1 -> "Tienes 1 alarma programada en este teléfono."
                state.alarmCount > 1 -> "Tienes ${state.alarmCount} alarmas programadas en este teléfono."
                else -> "Estos son tus medicamentos."
            },
            color = InkMuted,
            fontSize = 14.sp
        )

        // ---------- Alertas: si falta un permiso la alarma NO sonará ----------
        if (!notificationsOk) {
            Spacer(Modifier.height(16.dp))
            WarningBanner(
                title = "Notificaciones desactivadas",
                text = "Sin notificaciones no verás ni oirás tus recordatorios.",
                action = "Activar",
                icon = { Icon(Icons.Outlined.NotificationsOff, null, tint = ErrorRed, modifier = Modifier.size(24.dp)) },
                onAction = { openNotificationSettings(context) }
            )
        }
        if (!exactAlarmsOk) {
            Spacer(Modifier.height(12.dp))
            WarningBanner(
                title = "Permiso de alarmas desactivado",
                text = "Activa «Alarmas y recordatorios» para que suene a la hora exacta.",
                action = "Activar",
                icon = { Icon(Icons.Outlined.Warning, null, tint = ErrorRed, modifier = Modifier.size(24.dp)) },
                onAction = { openExactAlarmSettings(context) }
            )
        }

        // Tarjeta azul del próximo medicamento (solo en Inicio)
        if (tab == PatientTab.HOME) {
            Spacer(Modifier.height(16.dp))
            NextDoseCard(nextDose)
        }

        // ---------- Mis medicamentos ----------
        Spacer(Modifier.height(24.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Mis medicamentos", color = InkDark, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
            val count = state.medications.size
            if (count > 0) {
                Text(
                    text = if (count == 1) "1 medicamento" else "$count medicamentos",
                    color = Navy,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Spacer(Modifier.height(12.dp))

        when {
            state.medications.isNotEmpty() -> {
                state.medications.forEach { medication ->
                    PatientMedicationCard(medication)
                    Spacer(Modifier.height(12.dp))
                }
                if (state.isLoading) {
                    Text("Actualizando…", color = InkMuted, fontSize = 13.sp)
                }
            }
            state.isLoading -> {
                Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Navy)
                }
            }
            else -> EmptyStateCard("Tu cuidador aún no ha registrado medicamentos.")
        }

        if (state.error != null) {
            Spacer(Modifier.height(8.dp))
            ErrorMessage(state.error)
            TextButton(onClick = { viewModel.refresh(manual = true) }) {
                Text("Reintentar", color = Navy, fontWeight = FontWeight.SemiBold)
            }
        }

        if (tab == PatientTab.HOME) {
            Spacer(Modifier.height(12.dp))
            CaregiverInfoCard()

            Spacer(Modifier.height(4.dp))
            TextButton(
                onClick = { viewModel.refresh(manual = true) },
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text("Actualizar medicamentos", color = Navy, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            }
            TextButton(
                onClick = { confirmUnlink = true },
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text("Desvincular este teléfono", color = ErrorRed, fontSize = 14.sp)
            }
        }
    }

    if (confirmUnlink) {
        LogoutConfirmDialog(
            title = "¿Desvincular este teléfono?",
            message = "Se borrarán tus medicamentos y alarmas de este teléfono. Para volver a recibirlos, " +
                "tu cuidador tendrá que generar un nuevo código QR.",
            confirmLabel = "Sí, desvincular",
            onConfirm = {
                confirmUnlink = false
                viewModel.onUnlink()
            },
            onDismiss = { confirmUnlink = false }
        )
    }
}

/** Aviso rojo con botón de acción (permisos faltantes). */
@Composable
private fun WarningBanner(
    title: String,
    text: String,
    action: String,
    icon: @Composable () -> Unit,
    onAction: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = ErrorRed.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, ErrorRed.copy(alpha = 0.35f))
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            icon()
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = ErrorRed, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text(text, color = InkDark, fontSize = 13.sp)
            }
            TextButton(onClick = onAction) {
                Text(action, color = ErrorRed, fontWeight = FontWeight.Bold)
            }
        }
    }
}

/** Tarjeta azul oscuro: próximo medicamento, hora en 12 h y día. */
@Composable
private fun NextDoseCard(dose: UpcomingDose?) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = Navy
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Próximo medicamento", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Icon(Icons.Outlined.Alarm, contentDescription = null, tint = Mint, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.height(16.dp))

            if (dose == null) {
                Text("Sin próximas tomas", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Cuando tu cuidador programe medicamentos, aparecerán aquí.",
                    color = Color.White.copy(alpha = 0.75f),
                    fontSize = 14.sp
                )
                return@Column
            }

            Text(dose.medicationName, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(dose.dosage, color = Color.White.copy(alpha = 0.75f), fontSize = 14.sp)
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.AccessTime, contentDescription = null, tint = Mint, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(formatTime12h(dose.time), color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(10.dp))
                Surface(shape = RoundedCornerShape(50), color = SuccessBg) {
                    Text(
                        dose.dayLabel,
                        color = SuccessText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            HorizontalDivider(color = Color.White.copy(alpha = 0.2f))
            Spacer(Modifier.height(12.dp))
            Text(formatDays(dose.daysOfWeek), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            if (!dose.instructions.isNullOrBlank()) {
                Spacer(Modifier.height(6.dp))
                Text("Indicaciones: ${dose.instructions}", color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp)
            }
        }
    }
}

/** Cuántos horarios se muestran antes de pedir "Ver todos". */
private const val VISIBLE_TIMES = 6

/**
 * Tarjeta de medicamento: encabezado (foto/ícono, nombre, dosis), horarios como chips agrupados
 * por días (se ven 6 y el resto se despliega) e indicaciones en un recuadro aparte.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PatientMedicationCard(medication: Medication) {
    val photo = remember(medication.photo) {
        medication.photo?.let { BitmapFactory.decodeByteArray(it, 0, it.size)?.asImageBitmap() }
    }
    val groups = remember(medication.schedules) {
        medication.schedules
            .filter { it.enabled }
            .sortedBy { it.time }
            .groupBy { it.daysOfWeek.sorted() }
    }
    var expanded by rememberSaveable(medication.id) { mutableStateOf(false) }

    AppCard {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            // ---- Encabezado ----
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (photo != null) {
                    Image(
                        bitmap = photo,
                        contentDescription = "Foto de ${medication.name}",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(52.dp).clip(RoundedCornerShape(14.dp))
                    )
                } else {
                    Box(
                        modifier = Modifier.size(52.dp).clip(RoundedCornerShape(14.dp)).background(AvatarBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Outlined.Medication, contentDescription = null, tint = Navy, modifier = Modifier.size(26.dp))
                    }
                }
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(medication.name, color = InkDark, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    Text(medication.dosage, color = InkMuted, fontSize = 14.sp)
                }
            }

            // ---- Horarios: un bloque por grupo de días ----
            groups.entries.forEachIndexed { index, (days, schedules) ->
                Spacer(Modifier.height(14.dp))
                HorizontalDivider(color = CardBorder)
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.AccessTime, null, tint = InkMuted, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        "${formatDays(days)} · ${schedules.size} ${if (schedules.size == 1) "toma" else "tomas"}",
                        color = InkMuted,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                Spacer(Modifier.height(10.dp))
                val shown = if (expanded || index > 0) schedules else schedules.take(VISIBLE_TIMES)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    shown.forEach { schedule ->
                        Surface(shape = RoundedCornerShape(50), color = AvatarBg) {
                            Text(
                                formatTime12h(schedule.time),
                                color = Navy,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
                if (index == 0 && schedules.size > VISIBLE_TIMES) {
                    TextButton(onClick = { expanded = !expanded }) {
                        Text(
                            if (expanded) "Ver menos" else "Ver las ${schedules.size} tomas",
                            color = Navy,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
            if (groups.isEmpty()) {
                Spacer(Modifier.height(10.dp))
                Text("Sin horarios activos", color = ErrorRed, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            }

            // ---- Indicaciones en un recuadro propio ----
            if (!medication.instructions.isNullOrBlank()) {
                Spacer(Modifier.height(14.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = ScreenBackground
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Indicaciones", color = InkMuted, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(2.dp))
                        Text(medication.instructions, color = InkDark, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}

/** Franja verde: el cuidador gestiona los medicamentos. */
@Composable
private fun CaregiverInfoCard() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = SuccessBg,
        border = BorderStroke(1.dp, SuccessText.copy(alpha = 0.2f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Outlined.VerifiedUser, contentDescription = null, tint = SuccessText, modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(12.dp))
            Column {
                Text("Tu cuidador", color = SuccessText, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text(
                    "Gestiona tus medicamentos y horarios.",
                    color = InkMuted,
                    fontSize = 13.sp
                )
            }
        }
    }
}
