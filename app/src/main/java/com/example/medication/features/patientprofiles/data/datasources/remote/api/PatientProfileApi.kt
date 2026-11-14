package com.example.medication.features.patientprofiles.data.datasources.remote.api

import com.example.medication.core.network.DataResponse
import com.example.medication.features.patientprofiles.data.datasources.remote.models.CreatePatientRequest
import com.example.medication.features.patientprofiles.data.datasources.remote.models.LinkCodeDto
import com.example.medication.features.patientprofiles.data.datasources.remote.models.PatientDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface PatientProfileApi {
    @GET("api/patients")
    suspend fun getPatients(): DataResponse<List<PatientDto>>

    @GET("api/patients/{id}")
    suspend fun getPatient(@Path("id") id: String): DataResponse<PatientDto>

    @POST("api/patients")
    suspend fun createPatient(@Body body: CreatePatientRequest): DataResponse<PatientDto>

    @POST("api/patients/{id}/link-code")
    suspend fun generateLinkCode(@Path("id") id: String): DataResponse<LinkCodeDto>
}
