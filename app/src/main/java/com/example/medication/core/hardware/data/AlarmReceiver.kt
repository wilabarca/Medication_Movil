package com.example.medication.core.hardware.data

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/** Suena a la hora del medicamento: muestra la notificación y programa la siguiente alarma. */
class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != AndroidAlarmScheduler.ACTION_MEDICATION_ALARM) return

        val scheduleId = intent.getLongExtra(AndroidAlarmScheduler.EXTRA_SCHEDULE_ID, -1L)
        if (scheduleId < 0) return
        Log.d(TAG, "Alarma recibida (horario $scheduleId)")

        val entryPoint = EntryPointAccessors.fromApplication(
            context.applicationContext,
            ReceiverEntryPoint::class.java
        )

        val pendingResult = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val item = entryPoint.medicationDao().getScheduleWithMedication(scheduleId)
                if (item == null) {
                    Log.w(TAG, "El horario $scheduleId ya no existe en la base de datos local")
                } else {
                    val medication = item.medication
                    entryPoint.notificationHelper().showMedicationReminder(
                        notificationId = scheduleId.toInt(),
                        title = "Hora de tu medicamento",
                        text = "${medication.name} · ${medication.dosage}",
                        details = medication.instructions,
                        photo = medication.photo
                    )
                }
                // Cada alarma es de una sola vez: se programa la siguiente
                entryPoint.alarmPlanner().scheduleNext(scheduleId)
            } finally {
                pendingResult.finish()
            }
        }
    }

    private companion object {
        const val TAG = "MedAlarm"
    }
}
