package com.example.medication.features.auth.data.datasources.local

import android.content.Context
import com.example.medication.features.auth.domain.entities.Caregiver
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Sesión del CUIDADOR (JWT + nombre).
 * El vínculo del teléfono del paciente vive en PatientLinkLocalDataSource.
 * SharedPreferences porque el interceptor de red necesita lectura síncrona.
 */
@Singleton
class SessionLocalDataSource @Inject constructor(
    @ApplicationContext context: Context
) {
    private val prefs = context.getSharedPreferences("medication_session", Context.MODE_PRIVATE)

    fun saveCaregiverSession(token: String, caregiver: Caregiver) {
        prefs.edit()
            .putString(KEY_CAREGIVER_TOKEN, token)
            .putString(KEY_CAREGIVER_ID, caregiver.id)
            .putString(KEY_CAREGIVER_NAME, caregiver.name)
            .putString(KEY_CAREGIVER_EMAIL, caregiver.email)
            .apply()
    }

    fun getCaregiverToken(): String? = prefs.getString(KEY_CAREGIVER_TOKEN, null)

    fun getCaregiverName(): String? = prefs.getString(KEY_CAREGIVER_NAME, null)

    fun clearCaregiverSession() {
        prefs.edit()
            .remove(KEY_CAREGIVER_TOKEN)
            .remove(KEY_CAREGIVER_ID)
            .remove(KEY_CAREGIVER_NAME)
            .remove(KEY_CAREGIVER_EMAIL)
            .apply()
    }

    private companion object {
        const val KEY_CAREGIVER_TOKEN = "caregiver_token"
        const val KEY_CAREGIVER_ID = "caregiver_id"
        const val KEY_CAREGIVER_NAME = "caregiver_name"
        const val KEY_CAREGIVER_EMAIL = "caregiver_email"
    }
}
