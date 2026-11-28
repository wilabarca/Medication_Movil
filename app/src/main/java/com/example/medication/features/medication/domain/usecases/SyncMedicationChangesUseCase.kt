package com.example.medication.features.medication.domain.usecases

import com.example.medication.core.hardware.domain.AlarmPlanner
import com.example.medication.core.network.ApiException
import com.example.medication.features.medication.domain.entities.Medication
import com.example.medication.features.medication.domain.repositories.MedicationRepository
import kotlinx.coroutines.flow.first
import javax.inject.Inject

/** Qué cambió en el teléfono después de sincronizar con el backend. */
sealed interface MedicationChange {
    val medication: Medication

    data class Added(override val medication: Medication) : MedicationChange
    data class Updated(override val medication: Medication) : MedicationChange
}

/**
 * Igual que [SyncMyMedicationsUseCase] (descarga, guarda y reprograma alarmas), pero además
 * compara contra lo que había antes y devuelve los medicamentos nuevos o modificados.
 * Lo usa el Worker en segundo plano para avisar con una notificación.
 */
class SyncMedicationChangesUseCase @Inject constructor(
    private val repository: MedicationRepository,
    private val alarmPlanner: AlarmPlanner
) {
    suspend operator fun invoke(): Result<List<MedicationChange>> {
        val before = repository.observeLocalMedications().first()
        val previousIds = alarmPlanner.currentScheduleIds()
        return repository.syncMyMedications().map { after ->
            alarmPlanner.rescheduleAll(previousIds)
            detectChanges(before, after)
        }.onFailure { error ->
            // 401 = el cuidador eliminó al paciente: se apagan las alarmas aunque la app esté cerrada.
            // (El vínculo se termina de borrar la próxima vez que se abra la app.)
            if (error is ApiException && error.code == 401) {
                alarmPlanner.cancelAll()
                repository.clearLocalMedications()
            }
        }
    }
}

/** Compara por id. Los ids de los horarios no cuentan: solo hora, días y si está activo. */
fun detectChanges(before: List<Medication>, after: List<Medication>): List<MedicationChange> {
    val previous = before.associateBy { it.id }
    return after.mapNotNull { med ->
        val old = previous[med.id]
        when {
            old == null -> MedicationChange.Added(med)
            old.signature() != med.signature() -> MedicationChange.Updated(med)
            else -> null
        }
    }
}

private fun Medication.signature(): String {
    val times = schedules
        .sortedWith(compareBy({ it.time }, { it.daysOfWeek.toString() }))
        .joinToString("|") { "${it.time};${it.daysOfWeek.sorted()};${it.enabled}" }
    return listOf(name, description, dosage, instructions, startDate, endDate, times).joinToString("#")
}
