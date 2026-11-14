package com.example.medication.core.database.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "medication_schedules",
    foreignKeys = [
        ForeignKey(
            entity = MedicationEntity::class,
            parentColumns = ["id"],
            childColumns = ["medicationId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("medicationId")]
)
data class MedicationScheduleEntity(
    @PrimaryKey val id: Long,
    val medicationId: Long,
    val time: String,          // "HH:mm"
    val daysOfWeek: String,    // "0,1,2": 0 = domingo ... 6 = sábado
    val enabled: Boolean
)

fun MedicationScheduleEntity.days(): List<Int> =
    daysOfWeek.split(",").mapNotNull { it.trim().toIntOrNull() }
