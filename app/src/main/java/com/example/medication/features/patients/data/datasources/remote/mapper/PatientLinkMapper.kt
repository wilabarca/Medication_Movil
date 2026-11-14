package com.example.medication.features.patients.data.datasources.remote.mapper

import com.example.medication.features.patients.data.datasources.remote.models.LinkResultDto
import com.example.medication.features.patients.domain.entities.LinkedPatient

fun LinkResultDto.toDomain() = LinkedPatient(id = patientId, name = patientName)
