package com.example.medication.core.hardware.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.exifinterface.media.ExifInterface
import com.example.medication.core.hardware.domain.PhotoCapture
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import javax.inject.Inject
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * La foto la toma la app de cámara del sistema (no se necesita el permiso CAMERA).
 * Después se reduce a 640 px y se comprime a JPEG para que pese ~60 KB:
 * así cabe cómodo en la base de datos local y viaja rápido al teléfono del paciente.
 */
class CameraPhotoCapture @Inject constructor(
    @ApplicationContext private val context: Context
) : PhotoCapture {

    override fun createPhotoUri(): Uri {
        val directory = File(context.cacheDir, "photos").apply { mkdirs() }
        val file = File.createTempFile("medication_", ".jpg", directory)
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }

    override suspend fun processPhoto(uri: Uri): ByteArray? = withContext(Dispatchers.IO) {
        try {
            val resolver = context.contentResolver

            // 1) Leer solo las dimensiones y decodificar ya reducida (evita quedarse sin memoria)
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
            var sampleSize = 1
            while (max(bounds.outWidth, bounds.outHeight) / sampleSize > MAX_SIDE * 2) sampleSize *= 2

            val decoded = resolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sampleSize })
            } ?: return@withContext null

            // 2) Corregir la rotación que guarda la cámara en los datos EXIF
            val orientation = resolver.openInputStream(uri)?.use {
                ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
            } ?: ExifInterface.ORIENTATION_NORMAL
            val degrees = when (orientation) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
            val rotated = if (degrees == 0f) decoded else
                Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, Matrix().apply { postRotate(degrees) }, true)

            // 3) Lado mayor a 640 px
            val scale = MAX_SIDE.toFloat() / max(rotated.width, rotated.height)
            val finalBitmap = if (scale < 1f) {
                Bitmap.createScaledBitmap(
                    rotated,
                    (rotated.width * scale).roundToInt(),
                    (rotated.height * scale).roundToInt(),
                    true
                )
            } else rotated

            // 4) JPEG; si pesa demasiado se baja la calidad
            var quality = 75
            var bytes: ByteArray
            do {
                val output = ByteArrayOutputStream()
                finalBitmap.compress(Bitmap.CompressFormat.JPEG, quality, output)
                bytes = output.toByteArray()
                quality -= 10
            } while (bytes.size > MAX_BYTES && quality >= 35)

            // El archivo temporal ya no hace falta
            runCatching { resolver.delete(uri, null, null) }
            bytes
        } catch (e: Exception) {
            null
        }
    }

    private companion object {
        const val MAX_SIDE = 640
        const val MAX_BYTES = 120_000
    }
}
