package com.example.medication.features.medication.presentation.components

import com.example.medication.core.util.formatTime12h
import com.example.medication.features.medication.domain.entities.Medication

/** "10:00 a. m. y 10:00 p. m. · Todos los días" (un renglón por cada grupo de días distinto). */
fun scheduleSummary(medication: Medication): String =
    medication.schedules
        .filter { it.enabled }
        .sortedBy { it.time }
        .groupBy { it.daysOfWeek.sorted() }
        .entries
        .joinToString("\n") { (days, schedules) ->
            "${joinTimes(schedules.map { formatTime12h(it.time) })} · ${formatDays(days)}"
        }

private fun joinTimes(times: List<String>): String =
    if (times.size <= 1) times.firstOrNull().orEmpty()
    else times.dropLast(1).joinToString(", ") + " y " + times.last()
