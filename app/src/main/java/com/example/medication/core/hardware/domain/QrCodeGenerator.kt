package com.example.medication.core.hardware.domain

import android.graphics.Bitmap

/** Dibuja un código QR en el propio teléfono (sin backend). */
interface QrCodeGenerator {
    suspend fun generate(content: String, sizePx: Int = 768): Bitmap
}
