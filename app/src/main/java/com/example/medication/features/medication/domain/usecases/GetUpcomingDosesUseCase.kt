package com.example.medication.features.medication.domain.usecases

import com.example.medication.features.medication.domain.entities.Medication
import com.example.medication.features.medication.domain.entities.MedicationSchedule
import com.example.medication.features.medication.domain.repositories.MedicationRepository
import com.example.medication.features.patientprofiles.domain.entities.Patient
import java.util.Calendar
import java.util.Locale
import javax.inject.Inject

/** Una toma próxima (para "Próximos medicamentos" del cuidador y "Próximo medicamento" del paciente). */
data class UpcomingDose(
    val patientId: String,
    val patientName: String,
    val medicationName: String,
    val dosage: String,
    val instructions: String?,
    val time: String,              // "HH:mm"
    val daysOfWeek: List<Int>,     // días en que suena este horario
    val dayLabel: String,          // "Hoy", "Mañana", "Lunes"...
    val triggerAtMillis: Long
)

/** Calcula las próximas tomas de todos los pacientes, ordenadas de la más cercana a la más lejana. */
class GetUpcomingDosesUseCase @Inject constructor(
    private val repository: MedicationRepository
) {
    suspend operator fun invoke(patients: List<Patient>, limit: Int = 5): List<UpcomingDose> {
        val doses = mutableListOf<UpcomingDose>()
        for (patient in patients) {
            // Si un paciente falla, se omite y se siguen mostrando los demás
            val medications = repository.getPatientMedications(patient.id).getOrNull() ?: continue
            doses += upcomingDosesOf(medications, patient.id, patient.name)
        }
        return doses.sortedBy { it.triggerAtMillis }.take(limit)
    }
}

/**
 * Próxima toma de cada horario de [medications], ordenadas por cercanía.
 * No necesita red: la usa también el teléfono del paciente con su copia local.
 */
fun upcomingDosesOf(
    medications: List<Medication>,
    patientId: String = "",
    patientName: String = "",
    now: Calendar = Calendar.getInstance()
): List<UpcomingDose> {
    val doses = mutableListOf<UpcomingDose>()
    for (medication in medications) {
        for (schedule in medication.schedules.filter { it.enabled }) {
            val next = nextOccurrence(medication, schedule, now) ?: continue
            doses += UpcomingDose(
                patientId = patientId,
                patientName = patientName,
                medicationName = medication.name,
                dosage = medication.dosage,
                instructions = medication.instructions,
                time = schedule.time,
                daysOfWeek = schedule.daysOfWeek,
                dayLabel = next.dayLabel,
                triggerAtMillis = next.millis
            )
        }
    }
    return doses.sortedBy { it.triggerAtMillis }
}

private class Occurrence(val millis: Long, val dayLabel: String)

private val DAY_NAMES = listOf("Domingo", "Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado")

/** Próxima vez (en los siguientes 7 días) que suena este horario, respetando días y fechas del tratamiento. */
private fun nextOccurrence(
    medication: Medication,
    schedule: MedicationSchedule,
    now: Calendar
): Occurrence? {
    val parts = schedule.time.split(":")
    val hour = parts.getOrNull(0)?.toIntOrNull() ?: return null
    val minute = parts.getOrNull(1)?.toIntOrNull() ?: return null

    for (offset in 0..7) {
        val candidate = (now.clone() as Calendar).apply {
            add(Calendar.DAY_OF_YEAR, offset)
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (candidate.timeInMillis <= now.timeInMillis) continue

        val dayOfWeek = candidate.get(Calendar.DAY_OF_WEEK) - 1 // 0 = domingo ... 6 = sábado
        if (dayOfWeek !in schedule.daysOfWeek) continue

        val date = String.format(
            Locale.US, "%04d-%02d-%02d",
            candidate.get(Calendar.YEAR),
            candidate.get(Calendar.MONTH) + 1,
            candidate.get(Calendar.DAY_OF_MONTH)
        )
        if (date < medication.startDate) continue
        val end = medication.endDate
        if (end != null && date > end) continue

        val label = when (offset) {
            0 -> "Hoy"
            1 -> "Mañana"
            else -> DAY_NAMES.getOrElse(dayOfWeek) { "" }
        }
        return Occurrence(candidate.timeInMillis, label)
    }
    return null
}
