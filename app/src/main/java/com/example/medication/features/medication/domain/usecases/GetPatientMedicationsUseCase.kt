package com.example.medication.features.medication.domain.usecases

import com.example.medication.features.medication.domain.entities.Medication
import com.example.medication.features.medication.domain.repositories.MedicationRepository
import javax.inject.Inject

class GetPatientMedicationsUseCase @Inject constructor(
    private val repository: MedicationRepository
) {
    suspend operator fun invoke(patientId: String): Result<List<Medication>> =
        repository.getPatientMedications(patientId)
}
