package com.example.medication.core.work

import com.example.medication.core.hardware.data.NotificationHelper
import com.example.medication.features.medication.domain.usecases.MedicationChange
import javax.inject.Inject
import javax.inject.Singleton

/** Muestra "Nuevo medicamento" / "Medicamento actualizado". Lo usan el Worker y el push de Firebase. */
@Singleton
class MedicationChangeNotifier @Inject constructor(
    private val notifications: NotificationHelper
) {
    fun notify(changes: List<MedicationChange>) {
        changes.forEach { change ->
            val med = change.medication
            val detail = "${med.name} · ${med.dosage}"
            val (title, text) = when (change) {
                is MedicationChange.Added -> "Nuevo medicamento" to "Tu cuidador agregó $detail"
                is MedicationChange.Updated -> "Medicamento actualizado" to "Tu cuidador modificó $detail"
            }
            // Id distinto de los de las alarmas (esos son ids de horarios)
            val id = NOTIFICATION_ID_BASE + (med.id.toLongOrNull()?.toInt() ?: med.id.hashCode())
            notifications.showMedicationUpdate(id, title, text)
        }
    }

    private companion object {
        const val NOTIFICATION_ID_BASE = 2_000_000
    }
}
