package com.example.medication.features.patientprofiles.domain.usecases

import com.example.medication.features.patientprofiles.domain.repositories.PatientProfileRepository
import javax.inject.Inject

class DeletePatientUseCase @Inject constructor(private val repository: PatientProfileRepository) {
    suspend operator fun invoke(id: String): Result<Unit> = repository.deletePatient(id)
}
