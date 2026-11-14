package com.example.medication.features.medication.domain.usecases

import com.example.medication.core.hardware.domain.AlarmPlanner
import com.example.medication.features.medication.domain.repositories.MedicationRepository
import javax.inject.Inject

/** Al desvincular el teléfono: cancela las alarmas y borra la copia local. */
class ClearLocalMedicationsUseCase @Inject constructor(
    private val repository: MedicationRepository,
    private val alarmPlanner: AlarmPlanner
) {
    suspend operator fun invoke() {
        alarmPlanner.cancelAll()
        repository.clearLocalMedications()
    }
}
