package com.example.medication.features.patients.data.datasources.remote.api

import com.example.medication.core.network.DataResponse
import com.example.medication.features.medication.data.datasources.remote.models.MessageResponse
import com.example.medication.features.patients.data.datasources.remote.models.FcmTokenRequest
import com.example.medication.features.patients.data.datasources.remote.models.LinkRequest
import com.example.medication.features.patients.data.datasources.remote.models.LinkResultDto
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.PUT

interface PatientLinkApi {
    // Pública: la usa el teléfono del paciente (aún sin token)
    @POST("api/patients/link")
    suspend fun link(@Body body: LinkRequest): DataResponse<LinkResultDto>

    // Con el device_token del teléfono (la ruta /api/device la firma AuthInterceptor)
    @PUT("api/device/fcm-token")
    suspend fun updateFcmToken(@Body body: FcmTokenRequest): MessageResponse
}
