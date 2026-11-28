package com.example.medication.features.medication.data.datasources.remote.api

import com.example.medication.core.network.DataResponse
import com.example.medication.features.medication.data.datasources.remote.models.MedicationDto
import com.example.medication.features.medication.data.datasources.remote.models.MedicationRequest
import com.example.medication.features.medication.data.datasources.remote.models.MessageResponse
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface MedicationApi {
    // ---- Cuidador (JWT) ----
    @POST("api/medications")
    suspend fun createMedication(@Body body: MedicationRequest): DataResponse<MedicationDto>

    @GET("api/patients/{patientId}/medications")
    suspend fun getPatientMedications(@Path("patientId") patientId: String): DataResponse<List<MedicationDto>>

    @PUT("api/medications/{id}")
    suspend fun updateMedication(
        @Path("id") id: String,
        @Body body: MedicationRequest
    ): MessageResponse

    @DELETE("api/medications/{id}")
    suspend fun deleteMedication(@Path("id") id: String): MessageResponse

    // ---- Teléfono del paciente (device_token) ----
    @GET("api/device/medications")
    suspend fun getMyMedications(): DataResponse<List<MedicationDto>>
}
