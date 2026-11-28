package com.example.medication.features.medication.domain.repositories

import com.example.medication.features.medication.domain.entities.Medication
import com.example.medication.features.medication.domain.entities.NewMedication
import kotlinx.coroutines.flow.Flow

interface MedicationRepository {
    // ---------- Cuidador (backend) ----------
    suspend fun createMedication(medication: NewMedication): Result<Medication>
    suspend fun getPatientMedications(patientId: String): Result<List<Medication>>
    suspend fun updateMedication(id: String, medication: NewMedication): Result<Unit>
    suspend fun deleteMedication(id: String): Result<Unit>

    // ---------- Paciente (copia local en la base de datos SQL del teléfono) ----------
    fun observeLocalMedications(): Flow<List<Medication>>

    /** Descarga los medicamentos del paciente y reemplaza la copia local. */
    suspend fun syncMyMedications(): Result<List<Medication>>

    suspend fun clearLocalMedications()
}
