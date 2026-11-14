package com.example.medication.core.database.entities

import androidx.room.Embedded
import androidx.room.Relation

/** Un medicamento con todos sus horarios. */
data class MedicationWithSchedules(
    @Embedded val medication: MedicationEntity,
    @Relation(parentColumn = "id", entityColumn = "medicationId")
    val schedules: List<MedicationScheduleEntity>
)

/** Un horario con su medicamento (lo usa la alarma al dispararse). */
data class ScheduleWithMedication(
    @Embedded val schedule: MedicationScheduleEntity,
    @Relation(parentColumn = "medicationId", entityColumn = "id")
    val medication: MedicationEntity
)
