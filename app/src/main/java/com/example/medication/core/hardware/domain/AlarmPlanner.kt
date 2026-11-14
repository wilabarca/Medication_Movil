package com.example.medication.core.hardware.domain

/** Decide cuándo suena cada horario guardado en el teléfono y lo programa. */
interface AlarmPlanner {
    suspend fun currentScheduleIds(): Set<Long>

    /** Programa la próxima alarma de todos los horarios y cancela los [previousIds] que ya no existen. */
    suspend fun rescheduleAll(previousIds: Set<Long> = emptySet())

    /** Programa la siguiente ocurrencia de un horario (después de que sonó). */
    suspend fun scheduleNext(scheduleId: Long)

    suspend fun cancelAll()
}
