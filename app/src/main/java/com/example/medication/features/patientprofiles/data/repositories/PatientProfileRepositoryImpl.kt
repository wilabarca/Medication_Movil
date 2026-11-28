package com.example.medication.features.patientprofiles.data.repositories

import com.example.medication.core.network.safeApiCall
import com.example.medication.features.patientprofiles.data.datasources.remote.api.PatientProfileApi
import com.example.medication.features.patientprofiles.data.datasources.remote.mapper.toDomain
import com.example.medication.features.patientprofiles.data.datasources.remote.models.CreatePatientRequest
import com.example.medication.features.patientprofiles.domain.entities.Patient
import com.example.medication.features.patientprofiles.domain.repositories.PatientProfileRepository
import javax.inject.Inject

class PatientProfileRepositoryImpl @Inject constructor(
    private val api: PatientProfileApi
) : PatientProfileRepository {

    override suspend fun getPatients(): Result<List<Patient>> =
        safeApiCall { api.getPatients().data.map { it.toDomain() } }

    override suspend fun getPatient(id: String): Result<Patient> =
        safeApiCall { api.getPatient(id).data.toDomain() }

    override suspend fun createPatient(name: String, age: Int?, gender: String?): Result<Patient> =
        safeApiCall { api.createPatient(CreatePatientRequest(name, age, gender)).data.toDomain() }

    override suspend fun updatePatient(id: String, name: String, age: Int?, gender: String?): Result<Unit> =
        safeApiCall {
            // Gson no envía los null: con "" el backend borra el sexo ("".trim() || null)
            api.updatePatient(id, CreatePatientRequest(name, age, gender ?: ""))
            Unit
        }

    override suspend fun deletePatient(id: String): Result<Unit> =
        safeApiCall {
            api.deletePatient(id)
            Unit
        }

    override suspend fun generateLinkCode(patientId: String): Result<String> =
        safeApiCall { api.generateLinkCode(patientId).data.code }
}
