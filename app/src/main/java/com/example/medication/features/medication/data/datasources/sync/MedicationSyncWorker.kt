package com.example.medication.features.medication.data.sync

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.medication.core.hardware.domain.AlarmPlanner
import com.example.medication.features.medication.domain.repositories.MedicationRepository
import com.example.medication.features.patients.data.datasources.PatientLinkLocalDataSource
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

/**
 * Sincroniza en segundo plano (aunque la app esté cerrada):
 *  1. descarga los medicamentos del paciente (GET /api/device/medications) y los guarda en Room,
 *  2. reprograma las alarmas y cancela las de medicamentos que ya no existen.
 * Solo trabaja si este teléfono está vinculado a un paciente.
 */
@HiltWorker
class MedicationSyncWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val repository: MedicationRepository,
    private val alarmPlanner: AlarmPlanner,
    private val patientLink: PatientLinkLocalDataSource
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        // Teléfono sin vincular (o del cuidador): no hay nada que sincronizar
        if (patientLink.getDeviceToken().isNullOrBlank()) return Result.success()

        return try {
            // Ids de horarios antes de sincronizar, para cancelar los que desaparezcan
            val previousIds = alarmPlanner.currentScheduleIds()

            val sync = repository.syncMyMedications()
            if (sync.isSuccess) {
                alarmPlanner.rescheduleAll(previousIds)
                Result.success()
            } else {
                Log.w(TAG, "Fallo la sincronización (intento $runAttemptCount)", sync.exceptionOrNull())
                if (runAttemptCount < MAX_ATTEMPTS) Result.retry() else Result.failure()
            }
        } catch (e: Exception) {
            Log.w(TAG, "Error inesperado en la sincronización", e)
            if (runAttemptCount < MAX_ATTEMPTS) Result.retry() else Result.failure()
        }
    }

    companion object {
        private const val TAG = "MedicationSyncWorker"
        private const val MAX_ATTEMPTS = 3

        /** Nombre único del trabajo periódico, para no programarlo dos veces. */
        const val UNIQUE_WORK_NAME = "medication_periodic_sync"
    }
}