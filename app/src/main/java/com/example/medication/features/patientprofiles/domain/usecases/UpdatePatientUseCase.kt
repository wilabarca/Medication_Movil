package com.example.medication.features.patientprofiles.domain.usecases

import com.example.medication.features.patientprofiles.domain.repositories.PatientProfileRepository
import javax.inject.Inject

/** Edita nombre, edad y sexo del paciente con las mismas validaciones que al registrarlo. */
class UpdatePatientUseCase @Inject constructor(private val repository: PatientProfileRepository) {

    suspend operator fun invoke(id: String, name: String, age: String, gender: String): Result<Unit> {
        if (name.isBlank()) return fail("Ingresa el nombre del paciente")
        if (name.trim().length > 120) return fail("El nombre no puede superar 120 caracteres")

        val ageValue: Int? = if (age.isBlank()) null else age.toIntOrNull()
        if (age.isNotBlank() && (ageValue == null || ageValue !in 0..120)) {
            return fail("La edad debe ser un número entre 0 y 120")
        }

        val genderValue = gender.trim().ifBlank { null }
        if (genderValue != null && genderValue.length > 20) {
            return fail("El sexo no puede superar 20 caracteres")
        }

        return repository.updatePatient(id, name.trim(), ageValue, genderValue)
    }

    private fun fail(message: String): Result<Unit> =
        Result.failure(IllegalArgumentException(message))
}
