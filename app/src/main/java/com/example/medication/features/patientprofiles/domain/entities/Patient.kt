package com.example.medication.features.patientprofiles.domain.entities

/** Perfil de paciente que registra el cuidador. */
data class Patient(
    val id: String,
    val name: String,
    val age: Int?,
    val gender: String?,
    /** Teléfonos vinculados a este paciente (los que ya escanearon su QR). */
    val linkedDevices: Int
) {
    val isLinked: Boolean get() = linkedDevices > 0
}
