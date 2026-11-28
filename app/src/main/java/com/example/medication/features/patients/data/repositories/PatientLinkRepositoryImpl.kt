package com.example.medication.features.patients.data.repositories

import com.example.medication.core.network.safeApiCall
import com.example.medication.core.push.FcmTokenProvider
import com.example.medication.features.patients.data.datasources.PatientLinkLocalDataSource
import com.example.medication.features.patients.data.datasources.remote.api.PatientLinkApi
import com.example.medication.features.patients.data.datasources.remote.mapper.toDomain
import com.example.medication.features.patients.data.datasources.remote.models.FcmTokenRequest
import com.example.medication.features.patients.data.datasources.remote.models.LinkRequest
import com.example.medication.features.patients.domain.entities.LinkedPatient
import com.example.medication.features.patients.domain.repositories.PatientLinkRepository
import javax.inject.Inject

class PatientLinkRepositoryImpl @Inject constructor(
    private val api: PatientLinkApi,
    private val local: PatientLinkLocalDataSource,
    private val fcmTokenProvider: FcmTokenProvider
) : PatientLinkRepository {

    override suspend fun linkDevice(code: String): Result<LinkedPatient> =
        safeApiCall {
            val result = api.link(LinkRequest(code, local.getOrCreateDeviceId(), fcmTokenProvider.currentToken())).data
            // Desde aquí el teléfono queda identificado como este paciente
            local.saveLink(result.deviceToken, result.patientId, result.patientName)
            result.toDomain()
        }

    override suspend fun updatePushToken(token: String): Result<Unit> {
        if (local.getDeviceToken() == null) return Result.success(Unit) // aún sin vincular
        return safeApiCall {
            api.updateFcmToken(FcmTokenRequest(token))
            Unit
        }
    }

    override fun getLinkedPatientName(): String? = local.getPatientName()

    override fun unlinkDevice() = local.clearLink()
}
