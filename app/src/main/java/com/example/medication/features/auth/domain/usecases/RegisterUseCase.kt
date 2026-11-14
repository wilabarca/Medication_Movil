package com.example.medication.features.auth.domain.usecases

import com.example.medication.features.auth.domain.entities.Caregiver
import com.example.medication.features.auth.domain.repositories.AuthRepository
import javax.inject.Inject

class RegisterUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    // Misma regla de correo que el backend
    private val emailRegex = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")

    /** Valida, registra al cuidador e inicia sesión automáticamente. */
    suspend operator fun invoke(
        name: String,
        email: String,
        password: String,
        confirmPassword: String
    ): Result<Caregiver> {
        if (name.isBlank()) return fail("Ingresa tu nombre")
        if (!emailRegex.matches(email.trim())) return fail("Ingresa un correo electrónico válido")
        if (password.length < 8) return fail("La contraseña debe tener al menos 8 caracteres")
        if (password != confirmPassword) return fail("Las contraseñas no coinciden")

        return repository.register(name, email, password).fold(
            onSuccess = { repository.login(email, password) },
            onFailure = { Result.failure(it) }
        )
    }

    private fun fail(message: String): Result<Caregiver> =
        Result.failure(IllegalArgumentException(message))
}
