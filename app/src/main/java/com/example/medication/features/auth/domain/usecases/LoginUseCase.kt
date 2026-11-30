package com.example.medication.features.auth.domain.usecases

import com.example.medication.features.auth.domain.entities.Caregiver
import com.example.medication.features.auth.domain.repositories.AuthRepository
import javax.inject.Inject

class LoginUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(email: String, password: String): Result<Caregiver> {
        if (email.isBlank() && password.isBlank()) {
            return Result.failure(IllegalArgumentException("Ingresa tu correo y contraseña"))
        }
        if (email.isBlank()) return Result.failure(IllegalArgumentException("Ingresa tu correo electrónico"))
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) {
            return Result.failure(IllegalArgumentException("El correo no es válido. Ejemplo: nombre@correo.com"))
        }
        if (password.isBlank()) return Result.failure(IllegalArgumentException("Ingresa tu contraseña"))
        return repository.login(email, password)
    }
}
