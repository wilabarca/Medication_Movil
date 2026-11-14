package com.example.medication.features.patientprofiles.data.datasources.remote.models

data class PatientDto(
    val id: String,
    val name: String,
    val age: Int?,
    val gender: String?,
    val linkedDevices: Int?
)
