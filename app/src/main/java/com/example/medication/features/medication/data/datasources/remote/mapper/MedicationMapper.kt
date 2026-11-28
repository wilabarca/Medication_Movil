package com.example.medication.features.medication.data.datasources.remote.mapper

import android.util.Base64
import com.example.medication.features.medication.data.datasources.remote.models.MedicationDto
import com.example.medication.features.medication.data.datasources.remote.models.MedicationRequest
import com.example.medication.features.medication.data.datasources.remote.models.ScheduleRequest
import com.example.medication.features.medication.domain.entities.Medication
import com.example.medication.features.medication.domain.entities.MedicationSchedule
import com.example.medication.features.medication.domain.entities.NewMedication

fun NewMedication.toRequest() = MedicationRequest(
    patientId = patientId,
    name = name.trim(),
    description = description,
    dosage = dosage.trim(),
    instructions = instructions,
    photo = photo?.let { Base64.encodeToString(it, Base64.NO_WRAP) },
    startDate = startDate,
    endDate = endDate,
    schedules = schedules.map { ScheduleRequest(time = it.time, daysOfWeek = it.daysOfWeek, enabled = true) },
    alertBeforeMinutes = alertBeforeMinutes
)

fun MedicationDto.toDomain() = Medication(
    id = id,
    patientId = patientId,
    name = name,
    description = description,
    dosage = dosage,
    instructions = instructions,
    photo = photo?.takeIf { it.isNotBlank() }?.let { runCatching { Base64.decode(it, Base64.DEFAULT) }.getOrNull() },
    startDate = startDate,
    endDate = endDate,
    schedules = schedules.orEmpty().map {
        MedicationSchedule(
            id = it.id,
            time = it.time,
            daysOfWeek = it.daysOfWeek.orEmpty(),
            enabled = it.enabled
        )
    },
    alertBeforeMinutes = alertBeforeMinutes ?: 0
)
