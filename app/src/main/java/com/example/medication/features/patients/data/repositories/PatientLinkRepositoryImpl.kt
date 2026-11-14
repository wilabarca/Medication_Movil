package com.example.medication.features.patients.data.repositories

import com.example.medication.core.network.safeApiCall
import com.example.medication.features.patients.data.datasources.PatientLinkLocalDataSource
import com.example.medication.features.patients.data.datasources.remote.api.PatientLinkApi
import com.example.medication.features.patients.data.datasources.remote.mapper.toDomain
import com.example.medication.features.patients.data.datasources.remote.models.LinkRequest
import com.example.medication.features.patients.domain.entities.LinkedPatient
import com.example.medication.features.patients.domain.repositories.PatientLinkRepository
import javax.inject.Inject

class PatientLinkRepositoryImpl @Inject constructor(
    private val api: PatientLinkApi,
    private val local: PatientLinkLocalDataSource
) : PatientLinkRepository {

    override suspend fun linkDevice(code: String): Result<LinkedPatient> =
        safeApiCall {
            val result = api.link(LinkRequest(code, local.getOrCreateDeviceId())).data
            // Desde aquí el teléfono queda identificado como este paciente
            local.saveLink(result.deviceToken, result.patientId, result.patientName)
            result.toDomain()
        }

    override fun getLinkedPatientName(): String? = local.getPatientName()

    override fun unlinkDevice() = local.clearLink()
}
