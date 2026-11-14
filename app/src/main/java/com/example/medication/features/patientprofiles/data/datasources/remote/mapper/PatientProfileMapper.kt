package com.example.medication.features.patientprofiles.data.datasources.remote.mapper

import com.example.medication.features.patientprofiles.data.datasources.remote.models.PatientDto
import com.example.medication.features.patientprofiles.domain.entities.Patient

fun PatientDto.toDomain() = Patient(
    id = id,
    name = name,
    age = age,
    gender = gender,
    linkedDevices = linkedDevices ?: 0
)
