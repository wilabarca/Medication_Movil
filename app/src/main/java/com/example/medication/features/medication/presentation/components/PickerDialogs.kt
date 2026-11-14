package com.example.medication.features.medication.presentation.components

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Context
import java.util.Calendar
import java.util.Locale

/** Selector de fecha del sistema. Devuelve "YYYY-MM-DD". */
fun showDatePicker(context: Context, initial: String?, onPicked: (String) -> Unit) {
    val calendar = Calendar.getInstance()
    initial?.split("-")?.takeIf { it.size == 3 }?.let { parts ->
        val year = parts[0].toIntOrNull()
        val month = parts[1].toIntOrNull()
        val day = parts[2].toIntOrNull()
        if (year != null && month != null && day != null) calendar.set(year, month - 1, day)
    }
    DatePickerDialog(
        context,
        { _, year, month, day ->
            onPicked(String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, day))
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    ).show()
}

/** Selector de hora del sistema (24 h). Devuelve "HH:mm". */
fun showTimePicker(context: Context, onPicked: (String) -> Unit) {
    TimePickerDialog(
        context,
        { _, hour, minute -> onPicked(String.format(Locale.US, "%02d:%02d", hour, minute)) },
        8,
        0,
        true
    ).show()
}
