package com.example.medication.features.medication.domain.usecases

import com.example.medication.core.hardware.domain.AlarmPlanner
import com.example.medication.features.medication.domain.entities.Medication
import com.example.medication.features.medication.domain.repositories.MedicationRepository
import javax.inject.Inject

/**
 * Descarga los medicamentos del paciente, los guarda en la base de datos local
 * y programa en ESTE teléfono una alarma por cada horario.
 */
class SyncMyMedicationsUseCase @Inject constructor(
    private val repository: MedicationRepository,
    private val alarmPlanner: AlarmPlanner
) {
    suspend operator fun invoke(): Result<List<Medication>> {
        val previousIds = alarmPlanner.currentScheduleIds()
        return repository.syncMyMedications().onSuccess {
            alarmPlanner.rescheduleAll(previousIds)
        }
    }
}
