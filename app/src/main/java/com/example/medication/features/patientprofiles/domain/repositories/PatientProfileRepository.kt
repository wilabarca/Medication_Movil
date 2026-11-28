package com.example.medication.features.patientprofiles.domain.repositories

import com.example.medication.features.patientprofiles.domain.entities.Patient

interface PatientProfileRepository {
    suspend fun getPatients(): Result<List<Patient>>
    suspend fun getPatient(id: String): Result<Patient>
    suspend fun createPatient(name: String, age: Int?, gender: String?): Result<Patient>

    suspend fun updatePatient(id: String, name: String, age: Int?, gender: String?): Result<Unit>

    /** Elimina al paciente (el backend borra también sus medicamentos y desvincula sus teléfonos). */
    suspend fun deletePatient(id: String): Result<Unit>

    /** Pide al backend un código de un solo uso (vence en 10 min). */
    suspend fun generateLinkCode(patientId: String): Result<String>
}
