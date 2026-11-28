package com.example.medication.features.patients.domain.usecases

import com.example.medication.core.push.FcmTokenProvider
import com.example.medication.features.patients.domain.repositories.PatientLinkRepository
import javax.inject.Inject

/** Manda al backend el token de Firebase de este teléfono. Sin internet o sin Firebase no hace nada. */
class RegisterPushTokenUseCase @Inject constructor(
    private val repository: PatientLinkRepository,
    private val tokenProvider: FcmTokenProvider
) {
    suspend operator fun invoke() {
        val token = tokenProvider.currentToken() ?: return
        repository.updatePushToken(token)
    }
}
