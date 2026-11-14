package com.example.medication.features.patients.domain.repositories

import com.example.medication.features.patients.domain.entities.LinkedPatient

interface PatientLinkRepository {
    /** Canjea el código y guarda el device_token en este teléfono. */
    suspend fun linkDevice(code: String): Result<LinkedPatient>

    fun getLinkedPatientName(): String?

    fun unlinkDevice()
}
