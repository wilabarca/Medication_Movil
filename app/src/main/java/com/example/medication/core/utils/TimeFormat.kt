package com.example.medication.core.util

import java.util.Locale

/**
 * Convierte una hora "HH:mm" (formato de 24 h, como la guarda el backend) a 12 h con a. m. / p. m.
 *   "04:00" -> "4:00 a. m."    "19:17" -> "7:17 p. m."    "00:30" -> "12:30 a. m."
 * Si el texto no tiene el formato esperado, lo devuelve tal cual.
 */
fun formatTime12h(time24: String): String {
    val parts = time24.split(":")
    val hour = parts.getOrNull(0)?.toIntOrNull() ?: return time24
    val minute = parts.getOrNull(1)?.toIntOrNull() ?: return time24

    val suffix = if (hour < 12) "a. m." else "p. m."
    val hour12 = if (hour % 12 == 0) 12 else hour % 12
    return String.format(Locale.US, "%d:%02d %s", hour12, minute, suffix)
}