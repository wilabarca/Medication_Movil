package com.example.medication.features.patients.domain.repositories

import com.example.medication.features.patients.domain.entities.LinkedPatient

interface PatientLinkRepository {
    /** Canjea el código y guarda el device_token en este teléfono. */
    suspend fun linkDevice(code: String): Result<LinkedPatient>

    /** Envía al backend el token de Firebase de este teléfono (si ya está vinculado). */
    suspend fun updatePushToken(token: String): Result<Unit>

    fun getLinkedPatientName(): String?

    fun unlinkDevice()
}
