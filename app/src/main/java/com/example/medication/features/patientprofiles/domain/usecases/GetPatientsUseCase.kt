package com.example.medication.features.patientprofiles.domain.usecases

import com.example.medication.features.patientprofiles.domain.entities.Patient
import com.example.medication.features.patientprofiles.domain.repositories.PatientProfileRepository
import javax.inject.Inject

class GetPatientsUseCase @Inject constructor(private val repository: PatientProfileRepository) {
    suspend operator fun invoke(): Result<List<Patient>> = repository.getPatients()
}
