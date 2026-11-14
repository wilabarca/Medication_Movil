package com.example.medication.features.auth.domain.repositories

import com.example.medication.features.auth.domain.entities.Caregiver

interface AuthRepository {
    suspend fun register(name: String, email: String, password: String): Result<Unit>

    /** Inicia sesión y guarda el JWT en el dispositivo. */
    suspend fun login(email: String, password: String): Result<Caregiver>

    /** Valida el token contra el backend (GET /api/auth/me). */
    suspend fun getCurrentCaregiver(): Result<Caregiver>

    fun getCachedCaregiverName(): String?

    fun logout()
}
