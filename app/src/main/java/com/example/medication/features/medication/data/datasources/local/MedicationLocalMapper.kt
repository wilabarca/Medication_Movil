package com.example.medication.features.medication.data.datasources.local

import com.example.medication.core.database.entities.MedicationEntity
import com.example.medication.core.database.entities.MedicationScheduleEntity
import com.example.medication.core.database.entities.MedicationWithSchedules
import com.example.medication.core.database.entities.days
import com.example.medication.features.medication.domain.entities.Medication
import com.example.medication.features.medication.domain.entities.MedicationSchedule

/** Medicamentos recibidos del backend -> filas de la base de datos local. */
fun List<Medication>.toEntities(): Pair<List<MedicationEntity>, List<MedicationScheduleEntity>> {
    val medications = map {
        MedicationEntity(
            id = it.id.toLong(),
            patientId = it.patientId.toLong(),
            name = it.name,
            description = it.description,
            dosage = it.dosage,
            instructions = it.instructions,
            photo = it.photo,
            startDate = it.startDate,
            endDate = it.endDate
        )
    }
    val schedules = flatMap { medication ->
        medication.schedules.map {
            MedicationScheduleEntity(
                id = it.id.toLong(),
                medicationId = medication.id.toLong(),
                time = it.time,
                daysOfWeek = it.daysOfWeek.joinToString(","),
                enabled = it.enabled
            )
        }
    }
    return medications to schedules
}

fun MedicationWithSchedules.toDomain() = Medication(
    id = medication.id.toString(),
    patientId = medication.patientId.toString(),
    name = medication.name,
    description = medication.description,
    dosage = medication.dosage,
    instructions = medication.instructions,
    photo = medication.photo,
    startDate = medication.startDate,
    endDate = medication.endDate,
    schedules = schedules.sortedBy { it.time }.map {
        MedicationSchedule(
            id = it.id.toString(),
            time = it.time,
            daysOfWeek = it.days(),
            enabled = it.enabled
        )
    }
)
