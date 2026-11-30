package com.example.medication.core.hardware.data

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.medication.MainActivity
import com.example.medication.core.hardware.domain.AlarmScheduler
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Usa AlarmManager.setAlarmClock: es exacta y atraviesa el modo Doze.
 * En Android 12+ exige el permiso de alarmas exactas (USE_EXACT_ALARM / SCHEDULE_EXACT_ALARM,
 * declarados en el manifest). Android muestra el ícono de alarma en la barra de estado.
 * Cada alarma es de una sola vez; AlarmReceiver programa la siguiente al sonar.
 */
@Singleton
class AndroidAlarmScheduler @Inject constructor(
    @ApplicationContext private val context: Context
) : AlarmScheduler {

    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    override fun schedule(scheduleId: Long, triggerAtMillis: Long) {
        // Lo que se abre al tocar el ícono de alarma de la barra de estado
        val showIntent = PendingIntent.getActivity(
            context, 0, Intent(context, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE
        )
        try {
            alarmManager.setAlarmClock(
                AlarmManager.AlarmClockInfo(triggerAtMillis, showIntent),
                alarmIntent(scheduleId)
            )
            Log.d(TAG, "Alarma programada (horario $scheduleId) para ${java.util.Date(triggerAtMillis)}")
        } catch (e: SecurityException) {
            // Sin permiso de alarmas exactas: no se programa esta alarma, pero la app no se cierra
            Log.w(TAG, "No se pudo programar la alarma $scheduleId (falta permiso de alarma exacta)", e)
        }
    }

    override fun cancel(scheduleId: Long) {
        alarmManager.cancel(alarmIntent(scheduleId))
    }

    private fun alarmIntent(scheduleId: Long): PendingIntent {
        val intent = Intent(context, AlarmReceiver::class.java)
            .setAction(ACTION_MEDICATION_ALARM)
            .putExtra(EXTRA_SCHEDULE_ID, scheduleId)
        return PendingIntent.getBroadcast(
            context,
            scheduleId.toInt(), // un requestCode distinto por horario
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    companion object {
        private const val TAG = "MedAlarm"
        const val ACTION_MEDICATION_ALARM = "com.example.medication.ACTION_MEDICATION_ALARM"
        const val EXTRA_SCHEDULE_ID = "schedule_id"
    }
}