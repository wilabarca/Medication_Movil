package com.example.medication.features.medication.domain.entities

data class Medication(
    val id: String,
    val patientId: String,
    val name: String,
    val description: String?,
    val dosage: String,
    val instructions: String?,
    /** Foto del medicamento (JPEG ya reducido), o null si no tiene. */
    val photo: ByteArray?,
    val startDate: String,   // "YYYY-MM-DD"
    val endDate: String?,
    val schedules: List<MedicationSchedule>,
    /** Minutos de aviso previo antes de cada toma (0 = sin aviso). */
    val alertBeforeMinutes: Int = 0
)

data class MedicationSchedule(
    val id: String,
    val time: String,            // "HH:mm"
    val daysOfWeek: List<Int>,   // 0 = domingo ... 6 = sábado
    val enabled: Boolean
)

/** Lo que captura el cuidador en el formulario. */
data class NewMedication(
    val patientId: String,
    val name: String,
    val description: String?,
    val dosage: String,
    val instructions: String?,
    val photo: ByteArray?,
    val startDate: String,
    val endDate: String?,
    val schedules: List<NewSchedule>,
    val alertBeforeMinutes: Int = 0
)

data class NewSchedule(
    val time: String,
    val daysOfWeek: List<Int>
)
