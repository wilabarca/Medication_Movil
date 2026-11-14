package com.example.medication.features.auth.domain.usecases

import com.example.medication.features.auth.domain.entities.Caregiver
import com.example.medication.features.auth.domain.repositories.AuthRepository
import javax.inject.Inject

class GetCurrentCaregiverUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    /** Nombre guardado en el teléfono (disponible sin red). */
    fun cachedName(): String? = repository.getCachedCaregiverName()

    /** Consulta /api/auth/me. Si el token expiró, falla con código 401. */
    suspend operator fun invoke(): Result<Caregiver> = repository.getCurrentCaregiver()
}
