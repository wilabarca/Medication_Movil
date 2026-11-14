package com.example.medication.features.patients.data.datasources

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Vínculo de ESTE teléfono con un paciente.
 * Lo que guarda es lo que identifica al paciente ante el backend: el device_token.
 */
@Singleton
class PatientLinkLocalDataSource @Inject constructor(
    @ApplicationContext context: Context
) {
    private val prefs = context.getSharedPreferences("medication_patient_link", Context.MODE_PRIVATE)

    /** Identificador de esta instalación; sobrevive a la desvinculación. */
    fun getOrCreateDeviceId(): String =
        prefs.getString(KEY_DEVICE_ID, null)
            ?: UUID.randomUUID().toString().also { prefs.edit().putString(KEY_DEVICE_ID, it).apply() }

    fun saveLink(deviceToken: String, patientId: String, patientName: String) {
        prefs.edit()
            .putString(KEY_DEVICE_TOKEN, deviceToken)
            .putString(KEY_PATIENT_ID, patientId)
            .putString(KEY_PATIENT_NAME, patientName)
            .apply()
    }

    fun getDeviceToken(): String? = prefs.getString(KEY_DEVICE_TOKEN, null)

    fun getPatientName(): String? = prefs.getString(KEY_PATIENT_NAME, null)

    fun clearLink() {
        prefs.edit()
            .remove(KEY_DEVICE_TOKEN)
            .remove(KEY_PATIENT_ID)
            .remove(KEY_PATIENT_NAME)
            .apply()
    }

    private companion object {
        const val KEY_DEVICE_ID = "device_id"
        const val KEY_DEVICE_TOKEN = "device_token"
        const val KEY_PATIENT_ID = "patient_id"
        const val KEY_PATIENT_NAME = "patient_name"
    }
}
