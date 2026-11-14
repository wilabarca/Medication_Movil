package com.example.medication.core.hardware.data

import com.example.medication.core.database.doa.MedicationDao
import com.example.medication.core.database.entities.ScheduleWithMedication
import com.example.medication.core.database.entities.days
import com.example.medication.core.hardware.domain.AlarmPlanner
import com.example.medication.core.hardware.domain.AlarmScheduler
import com.example.medication.core.hardware.domain.AlarmTimeCalculator
import javax.inject.Inject
import javax.inject.Singleton

/** Lee los horarios de la base de datos local y programa la próxima alarma de cada uno. */
@Singleton
class RoomAlarmPlanner @Inject constructor(
    private val dao: MedicationDao,
    private val scheduler: AlarmScheduler
) : AlarmPlanner {

    override suspend fun currentScheduleIds(): Set<Long> = dao.getScheduleIds().toSet()

    override suspend fun rescheduleAll(previousIds: Set<Long>) {
        val items = dao.getAllSchedules()

        // Horarios que el cuidador eliminó: se quita su alarma pendiente
        val currentIds = items.map { it.schedule.id }.toSet()
        (previousIds - currentIds).forEach { scheduler.cancel(it) }

        val now = System.currentTimeMillis()
        items.forEach { plan(it, now) }
    }

    override suspend fun scheduleNext(scheduleId: Long) {
        val item = dao.getScheduleWithMedication(scheduleId)
        if (item == null) {
            scheduler.cancel(scheduleId)
            return
        }
        // +60 s para no repetir el minuto que acaba de sonar
        plan(item, System.currentTimeMillis() + 60_000L)
    }

    override suspend fun cancelAll() {
        dao.getScheduleIds().forEach { scheduler.cancel(it) }
    }

    private fun plan(item: ScheduleWithMedication, afterMillis: Long) {
        val schedule = item.schedule
        val medication = item.medication

        val next = if (schedule.enabled) {
            AlarmTimeCalculator.nextTrigger(
                time = schedule.time,
                daysOfWeek = schedule.days(),
                startDate = medication.startDate,
                endDate = medication.endDate,
                afterMillis = afterMillis
            )
        } else null

        if (next != null) scheduler.schedule(schedule.id, next) else scheduler.cancel(schedule.id)
    }
}
