package com.example.medication.features.medication.data.datasources.remote.models

data class MedicationDto(
    val id: String,
    val patientId: String,
    val name: String,
    val description: String?,
    val dosage: String,
    val instructions: String?,
    val photo: String?,
    val startDate: String,
    val endDate: String?,
    val schedules: List<ScheduleDto>?,
    val alertBeforeMinutes: Int? = null
)

data class ScheduleDto(
    val id: String,
    val time: String,
    val daysOfWeek: List<Int>?,
    val enabled: Boolean
)
