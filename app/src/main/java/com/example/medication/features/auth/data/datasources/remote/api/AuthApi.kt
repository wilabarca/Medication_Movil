package com.example.medication.features.auth.data.datasources.remote.api

import com.example.medication.features.auth.data.datasources.remote.models.CaregiverDto
import com.example.medication.features.auth.data.datasources.remote.models.LoginRequest
import com.example.medication.features.auth.data.datasources.remote.models.LoginResponse
import com.example.medication.features.auth.data.datasources.remote.models.RegisterRequest
import com.example.medication.features.auth.data.datasources.remote.models.RegisterResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface AuthApi {
    @POST("api/auth/register")
    suspend fun register(@Body body: RegisterRequest): RegisterResponse

    @POST("api/auth/login")
    suspend fun login(@Body body: LoginRequest): LoginResponse

    @GET("api/auth/me")
    suspend fun me(): CaregiverDto
}
