package com.example.medication.features.medication.domain.usecases

import com.example.medication.features.medication.domain.entities.Medication
import com.example.medication.features.medication.domain.entities.NewMedication
import com.example.medication.features.medication.domain.repositories.MedicationRepository
import javax.inject.Inject

class CreateMedicationUseCase @Inject constructor(
    private val repository: MedicationRepository
) {
    suspend operator fun invoke(medication: NewMedication): Result<Medication> {
        if (medication.patientId.isBlank()) return fail("Elige el paciente")
        if (medication.name.isBlank()) return fail("Ingresa el nombre del medicamento")
        if (medication.dosage.isBlank()) return fail("Ingresa la dosis")
        if (medication.endDate != null && medication.endDate < medication.startDate) {
            return fail("La fecha final no puede ser anterior a la de inicio")
        }
        if (medication.schedules.isEmpty()) return fail("Agrega al menos un horario")
        if (medication.schedules.any { it.daysOfWeek.isEmpty() }) {
            return fail("Cada horario debe tener al menos un día seleccionado")
        }
        return repository.createMedication(medication)
    }

    private fun fail(message: String): Result<Medication> =
        Result.failure(IllegalArgumentException(message))
}
