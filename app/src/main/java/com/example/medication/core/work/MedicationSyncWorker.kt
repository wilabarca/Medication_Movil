package com.example.medication.core.work

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.medication.core.hardware.data.NotificationHelper
import com.example.medication.core.network.ApiException
import com.example.medication.features.medication.domain.usecases.MedicationChange
import com.example.medication.features.medication.domain.usecases.SyncMedicationChangesUseCase
import com.example.medication.features.patients.domain.usecases.GetLinkedPatientNameUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

/**
 * Cada ~15 min (aunque la app esté cerrada): descarga los medicamentos del cuidador, los guarda,
 * reprograma las alarmas y avisa con una notificación si se agregó o cambió alguno.
 */
@HiltWorker
class MedicationSyncWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val getLinkedPatientName: GetLinkedPatientNameUseCase,
    private val syncChanges: SyncMedicationChangesUseCase,
    private val notifications: NotificationHelper
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        // Teléfono sin vincular (o es el cuidador): no hay nada que sincronizar
        if (getLinkedPatientName() == null) return Result.success()

        return syncChanges().fold(
            onSuccess = { changes ->
                changes.forEach { change -> notify(change) }
                Result.success()
            },
            onFailure = { error ->
                val unlinked = error is ApiException && error.code == 401
                // Sin internet / error del servidor: reintenta unas veces; después espera al siguiente ciclo
                if (unlinked || runAttemptCount >= MAX_RETRIES) Result.success() else Result.retry()
            }
        )
    }

    private fun notify(change: MedicationChange) {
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

    private companion object {
        const val MAX_RETRIES = 3
        const val NOTIFICATION_ID_BASE = 2_000_000
    }
}
