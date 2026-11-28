package com.example.medication.features.medication.data.repositories

import com.example.medication.core.database.doa.MedicationDao
import com.example.medication.core.network.safeApiCall
import com.example.medication.features.medication.data.datasources.local.toDomain
import com.example.medication.features.medication.data.datasources.local.toEntities
import com.example.medication.features.medication.data.datasources.remote.api.MedicationApi
import com.example.medication.features.medication.data.datasources.remote.mapper.toDomain
import com.example.medication.features.medication.data.datasources.remote.mapper.toRequest
import com.example.medication.features.medication.domain.entities.Medication
import com.example.medication.features.medication.domain.entities.NewMedication
import com.example.medication.features.medication.domain.repositories.MedicationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class MedicationRepositoryImpl @Inject constructor(
    private val api: MedicationApi,
    private val dao: MedicationDao
) : MedicationRepository {

    // ---------- Cuidador ----------
    override suspend fun createMedication(medication: NewMedication): Result<Medication> =
        safeApiCall { api.createMedication(medication.toRequest()).data.toDomain() }

    override suspend fun getPatientMedications(patientId: String): Result<List<Medication>> =
        safeApiCall { api.getPatientMedications(patientId).data.map { it.toDomain() } }

    override suspend fun updateMedication(id: String, medication: NewMedication): Result<Unit> =
        safeApiCall {
            api.updateMedication(id, medication.toRequest())
            Unit
        }

    override suspend fun deleteMedication(id: String): Result<Unit> =
        safeApiCall {
            api.deleteMedication(id)
            Unit
        }

    // ---------- Paciente: copia local ----------
    override fun observeLocalMedications(): Flow<List<Medication>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun syncMyMedications(): Result<List<Medication>> =
        safeApiCall {
            val remote = api.getMyMedications().data.map { it.toDomain() }
            val (medications, schedules) = remote.toEntities()
            dao.replaceAll(medications, schedules)
            remote
        }

    override suspend fun clearLocalMedications() = dao.clear()
}
