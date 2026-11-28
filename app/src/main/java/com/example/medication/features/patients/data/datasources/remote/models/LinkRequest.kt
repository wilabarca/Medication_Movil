package com.example.medication.features.patients.data.datasources.remote.models

data class LinkRequest(val code: String, val deviceId: String, val fcmToken: String? = null)

data class FcmTokenRequest(val token: String)
