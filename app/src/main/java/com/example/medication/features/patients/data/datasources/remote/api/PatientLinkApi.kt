package com.example.medication.features.patients.data.datasources.remote.api

import com.example.medication.core.network.DataResponse
import com.example.medication.features.patients.data.datasources.remote.models.LinkRequest
import com.example.medication.features.patients.data.datasources.remote.models.LinkResultDto
import retrofit2.http.Body
import retrofit2.http.POST

interface PatientLinkApi {
    // Pública: la usa el teléfono del paciente (aún sin token)
    @POST("api/patients/link")
    suspend fun link(@Body body: LinkRequest): DataResponse<LinkResultDto>
}
