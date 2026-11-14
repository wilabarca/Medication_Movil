package com.example.medication.features.patientprofiles.domain.usecases

import com.example.medication.features.patientprofiles.domain.entities.Patient
import com.example.medication.features.patientprofiles.domain.repositories.PatientProfileRepository
import javax.inject.Inject

class CreatePatientUseCase @Inject constructor(private val repository: PatientProfileRepository) {

    suspend operator fun invoke(name: String, age: String, gender: String): Result<Patient> {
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

        return repository.createPatient(name.trim(), ageValue, genderValue)
    }

    private fun fail(message: String): Result<Patient> =
        Result.failure(IllegalArgumentException(message))
}
