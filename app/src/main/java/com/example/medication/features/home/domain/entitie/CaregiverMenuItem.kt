package com.example.medication.features.home.domain.entitie

/** Acción rápida del home del cuidador. route = null mientras la pantalla destino no exista. */
data class CaregiverMenuItem(
    val id: String,
    val title: String,
    val route: String?,
    val isPrimary: Boolean
)
