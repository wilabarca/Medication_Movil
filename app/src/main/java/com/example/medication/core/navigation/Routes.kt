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

    const val PATIENT_DETAIL = "patient_detail/{patientId}"   // medicamentos y dispositivo de un paciente
    fun patientDetail(patientId: String) = "patient_detail/$patientId"

    const val PATIENTS = "patients"                 // todos los pacientes del cuidador

    const val MEDICATIONS = "medications"           // lista de medicamentos por paciente

    // Formulario de medicamento: sirve para agregar y para editar.
    //  - ADD_MEDICATION: ruta simple (acciones rápidas del home), sin argumentos
    //  - ADD_MEDICATION_ROUTE: patrón que registra el NavHost (argumentos opcionales)
    const val ADD_MEDICATION = "add_medication"
    const val ADD_MEDICATION_ROUTE = "add_medication?patientId={patientId}&medicationId={medicationId}"
    fun addMedication(patientId: String) = "add_medication?patientId=$patientId"
    fun editMedication(patientId: String, medicationId: String) =
        "add_medication?patientId=$patientId&medicationId=$medicationId"

    // Paciente
    const val PATIENT_HOME = "patient_home"
    const val PATIENT_LINK = "patient_link"         // escáner del QR
}
