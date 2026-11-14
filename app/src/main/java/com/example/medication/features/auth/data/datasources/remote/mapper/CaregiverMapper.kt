package com.example.medication.features.auth.data.datasources.remote.mapper

import com.example.medication.features.auth.data.datasources.remote.models.CaregiverDto
import com.example.medication.features.auth.domain.entities.Caregiver

fun CaregiverDto.toDomain() = Caregiver(id = id, name = name, email = email)
