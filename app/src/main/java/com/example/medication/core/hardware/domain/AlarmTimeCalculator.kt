package com.example.medication.core.hardware.domain

import java.util.Calendar
import java.util.Locale

object AlarmTimeCalculator {

    /**
     * Próximo momento (en milisegundos) posterior a [afterMillis] en que debe sonar el horario.
     * [daysOfWeek]: 0 = domingo ... 6 = sábado. Fechas en formato "YYYY-MM-DD".
     * Devuelve null si el tratamiento ya terminó o no hay días válidos.
     */
    fun nextTrigger(
        time: String,
        daysOfWeek: List<Int>,
        startDate: String,
        endDate: String?,
        afterMillis: Long
    ): Long? {
        val parts = time.split(":")
        val hour = parts.getOrNull(0)?.toIntOrNull() ?: return null
        val minute = parts.getOrNull(1)?.toIntOrNull() ?: return null
        val days = daysOfWeek.toSet()
        if (days.isEmpty()) return null

        val calendar = Calendar.getInstance().apply {
            timeInMillis = afterMillis
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (calendar.timeInMillis <= afterMillis) calendar.add(Calendar.DAY_OF_YEAR, 1)

        repeat(MAX_DAYS_AHEAD) {
            calendar.set(Calendar.HOUR_OF_DAY, hour) // evita desfases por cambio de horario
            calendar.set(Calendar.MINUTE, minute)

            val date = formatDate(calendar)
            if (endDate != null && date > endDate) return null

            val dayIndex = calendar.get(Calendar.DAY_OF_WEEK) - 1 // Calendar: domingo = 1
            if (dayIndex in days && date >= startDate) return calendar.timeInMillis

            calendar.add(Calendar.DAY_OF_YEAR, 1)
        }
        return null
    }

    private fun formatDate(calendar: Calendar): String =
        String.format(
            Locale.US, "%04d-%02d-%02d",
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH) + 1,
            calendar.get(Calendar.DAY_OF_MONTH)
        )

    private const val MAX_DAYS_AHEAD = 366
}
