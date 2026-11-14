package com.example.medication.features.patients.domain.usecases

import com.example.medication.core.hardware.domain.LinkQrPayload
import com.example.medication.features.patients.domain.entities.LinkedPatient
import com.example.medication.features.patients.domain.repositories.PatientLinkRepository
import javax.inject.Inject

class LinkDeviceUseCase @Inject constructor(private val repository: PatientLinkRepository) {

    /** [rawInput] es el contenido del QR escaneado o el código escrito a mano. */
    suspend operator fun invoke(rawInput: String): Result<LinkedPatient> {
        val code = LinkQrPayload.decode(rawInput)
            ?: return Result.failure(IllegalArgumentException("Este código no es válido para Medication"))
        return repository.linkDevice(code)
    }
}
