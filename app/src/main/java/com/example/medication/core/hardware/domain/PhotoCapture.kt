package com.example.medication.core.hardware.domain

import android.net.Uri

/** Cámara del teléfono: toma la foto del medicamento y la deja lista para guardar. */
interface PhotoCapture {
    /** Crea el archivo temporal donde la cámara guardará la foto. */
    fun createPhotoUri(): Uri

    /** Reduce la foto (lado mayor 640 px), corrige la rotación y la devuelve como JPEG. */
    suspend fun processPhoto(uri: Uri): ByteArray?
}
