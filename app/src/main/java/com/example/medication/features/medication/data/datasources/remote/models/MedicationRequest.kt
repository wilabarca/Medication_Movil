package com.example.medication.features.medication.data.datasources.remote.models

data class MedicationRequest(
    val patientId: String,
    val name: String,
    val description: String?,
    val dosage: String,
    val instructions: String?,
    /** JPEG en base64 (sin prefijo "data:"). */
    val photo: String?,
    val startDate: String,
    val endDate: String?,
    val schedules: List<ScheduleRequest>,
    val alertBeforeMinutes: Int = 0
)

data class ScheduleRequest(
    val time: String,
    val daysOfWeek: List<Int>,
    val enabled: Boolean
)
