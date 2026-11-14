package com.example.medication.core.hardware.domain

/** Programa o cancela UNA alarma del sistema por horario de medicamento. */
interface AlarmScheduler {
    fun schedule(scheduleId: Long, triggerAtMillis: Long)
    fun cancel(scheduleId: Long)
}
