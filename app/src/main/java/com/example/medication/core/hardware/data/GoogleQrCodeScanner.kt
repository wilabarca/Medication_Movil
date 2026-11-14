package com.example.medication.core.hardware.data

import android.content.Context
import com.example.medication.core.hardware.domain.QrCodeScanner
import com.example.medication.core.hardware.domain.QrScanResult
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import kotlin.coroutines.resume

/**
 * Escáner de Google (Play Services): trae su propia pantalla de cámara,
 * por eso no se necesita el permiso CAMERA ni CameraX.
 */
class GoogleQrCodeScanner @Inject constructor() : QrCodeScanner {

    override suspend fun scan(context: Context): QrScanResult =
        suspendCancellableCoroutine { continuation ->
            val options = GmsBarcodeScannerOptions.Builder()
                .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
                .enableAutoZoom()
                .build()

            GmsBarcodeScanning.getClient(context, options)
                .startScan()
                .addOnSuccessListener { barcode ->
                    if (continuation.isActive) {
                        continuation.resume(QrScanResult.Success(barcode.rawValue.orEmpty()))
                    }
                }
                .addOnCanceledListener {
                    if (continuation.isActive) continuation.resume(QrScanResult.Cancelled)
                }
                .addOnFailureListener {
                    if (continuation.isActive) {
                        continuation.resume(
                            QrScanResult.Failure(
                                "No se pudo abrir el escáner. Actualiza Google Play Services e inténtalo de nuevo."
                            )
                        )
                    }
                }
        }
}
