package com.example.medication.features.auth.domain.usecases

import com.example.medication.features.auth.domain.entities.Caregiver
import com.example.medication.features.auth.domain.repositories.AuthRepository
import javax.inject.Inject

class LoginUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(email: String, password: String): Result<Caregiver> {
        if (email.isBlank() || password.isBlank()) {
            return Result.failure(IllegalArgumentException("Ingresa tu correo y contraseña"))
        }
        return repository.login(email, password)
    }
}
