package com.example.medication.features.patients.domain.usecases

import com.example.medication.features.patients.domain.repositories.PatientLinkRepository
import javax.inject.Inject

class UnlinkDeviceUseCase @Inject constructor(private val repository: PatientLinkRepository) {
    operator fun invoke() = repository.unlinkDevice()
}
