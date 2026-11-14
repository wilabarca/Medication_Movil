package com.example.medication.features.patientprofiles.domain.usecases

import com.example.medication.features.patientprofiles.domain.repositories.PatientProfileRepository
import javax.inject.Inject

class GenerateLinkCodeUseCase @Inject constructor(private val repository: PatientProfileRepository) {
    suspend operator fun invoke(patientId: String): Result<String> =
        repository.generateLinkCode(patientId)
}
