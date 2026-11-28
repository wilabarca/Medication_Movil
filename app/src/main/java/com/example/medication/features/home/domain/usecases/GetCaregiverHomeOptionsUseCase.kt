package com.example.medication.features.home.domain.usecases

import com.example.medication.core.navigation.Routes
import com.example.medication.features.home.domain.entitie.CaregiverMenuItem
import javax.inject.Inject

class GetCaregiverHomeOptionsUseCase @Inject constructor() {

    operator fun invoke(): List<CaregiverMenuItem> = listOf(
        // Registra al paciente y muestra el QR para vincular su teléfono
        CaregiverMenuItem(id = "generate_qr", title = "Agregar paciente", route = Routes.ADD_PATIENT, isPrimary = true),
        CaregiverMenuItem(id = "add_medication", title = "Agregar medicamento", route = Routes.ADD_MEDICATION, isPrimary = false)
    )
}
