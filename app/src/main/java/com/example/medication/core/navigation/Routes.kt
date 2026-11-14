package com.example.medication.core.navigation

object Routes {
    const val ROLE_SELECTOR = "role_selector"
    const val LOGIN = "login"
    const val REGISTER = "register"

    // Cuidador
    const val CAREGIVER_HOME = "caregiver_home"
    const val ADD_PATIENT = "add_patient"           // registra al paciente y genera el QR
    const val PATIENT_QR = "patient_qr/{patientId}"
    fun patientQr(patientId: String) = "patient_qr/$patientId"
    const val MEDICATIONS = "medications"           // lista de medicamentos por paciente
    const val ADD_MEDICATION = "add_medication"     // formulario con foto y horarios

    // Paciente
    const val PATIENT_HOME = "patient_home"
    const val PATIENT_LINK = "patient_link"         // escáner del QR
}
