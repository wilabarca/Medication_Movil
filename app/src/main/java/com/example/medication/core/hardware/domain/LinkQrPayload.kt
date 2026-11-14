package com.example.medication.core.hardware.domain

/**
 * Contenido del QR. Lleva un prefijo para rechazar QR de otras apps,
 * pero el backend solo recibe el código de 6 caracteres.
 */
object LinkQrPayload {
    private const val PREFIX = "medication://link/"

    // Mismo alfabeto que el backend (sin 0, 1, I, O)
    private val CODE_REGEX = Regex("^[ABCDEFGHJKLMNPQRSTUVWXYZ23456789]{6}$")

    fun encode(code: String): String = PREFIX + code

    /** Acepta el contenido completo del QR o el código escrito a mano. */
    fun decode(raw: String): String? {
        val value = raw.trim().uppercase().removePrefix(PREFIX.uppercase())
        return value.takeIf { CODE_REGEX.matches(it) }
    }
}
