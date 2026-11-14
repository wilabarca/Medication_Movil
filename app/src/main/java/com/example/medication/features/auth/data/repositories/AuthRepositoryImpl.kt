package com.example.medication.features.auth.data.repositories

import com.example.medication.core.network.ApiException
import com.example.medication.core.network.safeApiCall
import com.example.medication.features.auth.data.datasources.local.SessionLocalDataSource
import com.example.medication.features.auth.data.datasources.remote.api.AuthApi
import com.example.medication.features.auth.data.datasources.remote.mapper.toDomain
import com.example.medication.features.auth.data.datasources.remote.models.LoginRequest
import com.example.medication.features.auth.data.datasources.remote.models.RegisterRequest
import com.example.medication.features.auth.domain.entities.Caregiver
import com.example.medication.features.auth.domain.repositories.AuthRepository
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val api: AuthApi,
    private val session: SessionLocalDataSource
) : AuthRepository {

    override suspend fun register(name: String, email: String, password: String): Result<Unit> =
        safeApiCall {
            api.register(RegisterRequest(name.trim(), email.trim(), password))
            Unit
        }

    override suspend fun login(email: String, password: String): Result<Caregiver> =
        safeApiCall {
            val response = api.login(LoginRequest(email.trim(), password))
            val caregiver = response.user.toDomain()
            session.saveCaregiverSession(response.token, caregiver)
            caregiver
        }

    override suspend fun getCurrentCaregiver(): Result<Caregiver> =
        safeApiCall { api.me().toDomain() }
            .onFailure { error ->
                // Token vencido o inválido: se limpia la sesión local
                if (error is ApiException && error.code == 401) session.clearCaregiverSession()
            }

    override fun getCachedCaregiverName(): String? = session.getCaregiverName()

    override fun logout() = session.clearCaregiverSession()
}
