package com.example.medication.core.hardware.data

import android.Manifest
import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.util.Log
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.medication.MainActivity
import com.example.medication.core.hardware.presentation.AlarmActivity
import com.example.medication.R
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/** Muestra la notificación del recordatorio (con sonido de alarma, vibración y la foto). */
@Singleton
class NotificationHelper @Inject constructor(
    @ApplicationContext private val context: Context
) {

    /** Aviso normal (sin alarma): el cuidador agregó o cambió un medicamento. */
    @SuppressLint("MissingPermission") // el permiso se comprueba en canNotify()
    fun showMedicationUpdate(notificationId: Int, title: String, text: String) {
        if (!canNotify()) return
        ensureUpdatesChannel()

        val openApp = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val notification = NotificationCompat.Builder(context, UPDATES_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(openApp)
            .build()
        NotificationManagerCompat.from(context).notify(notificationId, notification)
    }

    private fun canNotify() = Build.VERSION.SDK_INT < 33 ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED

    private fun ensureUpdatesChannel() {
        if (Build.VERSION.SDK_INT < 26) return
        val manager = context.getSystemService(NotificationManager::class.java)
        if (manager.getNotificationChannel(UPDATES_CHANNEL_ID) != null) return
        manager.createNotificationChannel(
            NotificationChannel(
                UPDATES_CHANNEL_ID,
                "Cambios de tu cuidador",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply { description = "Avisa cuando tu cuidador agrega o modifica un medicamento" }
        )
    }

    @SuppressLint("MissingPermission") // el permiso se comprueba justo abajo
    fun showMedicationReminder(
        notificationId: Int,
        title: String,
        text: String,
        details: String?,
        photo: ByteArray?
    ) {
        val notificationsAllowed = Build.VERSION.SDK_INT < 33 ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
        if (!notificationsAllowed) {
            Log.w(TAG, "Sin permiso de notificaciones: el recordatorio no se puede mostrar")
            return
        }

        ensureChannel()

        val openApp = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        // Pantalla completa: con el teléfono bloqueado o en uso se abre la pantalla de la alarma
        val fullScreen = PendingIntent.getActivity(
            context,
            notificationId,
            AlarmActivity.intent(context, notificationId, title, text, details),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(if (details.isNullOrBlank()) text else "$text\n$details"))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setAutoCancel(true)
            .setContentIntent(fullScreen)
            .setFullScreenIntent(fullScreen, true)
            .setOnlyAlertOnce(false)
            .setTimeoutAfter(ALARM_TIMEOUT_MS) // se quita sola si nadie la atiende
            // Android 7-8: el sonido y la vibración se definen aquí (en 8+ manda el canal)
            .setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM))
            .setVibrate(VIBRATION)

        photo?.let { bytes ->
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.let { builder.setLargeIcon(it) }
        }

        val notification = builder.build()
        // INSISTENT: el sonido se repite hasta que el paciente la atienda (como una alarma de verdad)
        notification.flags = notification.flags or Notification.FLAG_INSISTENT
        NotificationManagerCompat.from(context).notify(notificationId, notification)
        Log.d(TAG, "Recordatorio mostrado (horario $notificationId)") // sin nombre del medicamento: dato de salud
    }

    private fun ensureChannel() {
        if (Build.VERSION.SDK_INT < 26) return
        val manager = context.getSystemService(NotificationManager::class.java)
        // El canal viejo ya no se puede modificar (Android conserva su sonido): se reemplaza por uno nuevo
        manager.deleteNotificationChannel(LEGACY_CHANNEL_ID)
        if (manager.getNotificationChannel(CHANNEL_ID) != null) return

        val channel = NotificationChannel(
            CHANNEL_ID,
            "Recordatorios de medicamentos",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Avisa cuando es hora de tomar un medicamento"
            setSound(
                RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM),
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            enableVibration(true)
            vibrationPattern = VIBRATION
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
        }
        manager.createNotificationChannel(channel)
    }

    private companion object {
        const val TAG = "MedAlarm"
        const val LEGACY_CHANNEL_ID = "medication_alarms"
        const val CHANNEL_ID = "medication_alarms_v2"
        const val ALARM_TIMEOUT_MS = 2 * 60_000L
        const val UPDATES_CHANNEL_ID = "medication_updates"
        val VIBRATION = longArrayOf(0, 500, 250, 500)
    }
}
