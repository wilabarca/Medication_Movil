package com.example.medication.features.auth.data.datasources.remote.models

data class LoginResponse(val message: String?, val token: String, val user: CaregiverDto)
