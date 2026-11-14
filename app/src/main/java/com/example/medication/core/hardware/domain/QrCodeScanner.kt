package com.example.medication.core.hardware.domain

import android.content.Context

sealed interface QrScanResult {
    data class Success(val value: String) : QrScanResult
    object Cancelled : QrScanResult
    data class Failure(val message: String) : QrScanResult
}

/** Abre la cámara del teléfono y lee un código QR. */
interface QrCodeScanner {
    /** [context] debe ser el de la pantalla (Activity), no el de la aplicación. */
    suspend fun scan(context: Context): QrScanResult
}
