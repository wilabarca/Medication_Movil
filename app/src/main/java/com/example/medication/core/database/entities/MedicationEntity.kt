package com.example.medication.core.database.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/** Medicamento guardado en el teléfono (copia local para verlo y programar alarmas sin internet). */
@Entity(tableName = "medications")
data class MedicationEntity(
    @PrimaryKey val id: Long,
    val patientId: Long,
    val name: String,
    val description: String?,
    val dosage: String,
    val instructions: String?,
    /** Foto en JPEG, guardada como BLOB en la base de datos SQL del teléfono. */
    @ColumnInfo(typeAffinity = ColumnInfo.BLOB) val photo: ByteArray?,
    val startDate: String,   // "YYYY-MM-DD"
    val endDate: String?
)
