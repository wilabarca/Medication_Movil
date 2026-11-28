package com.example.medication.core.push

import com.example.medication.core.work.MedicationChangeNotifier
import com.example.medication.core.work.MedicationSyncScheduler
import com.example.medication.features.medication.domain.usecases.SyncMedicationChangesUseCase
import com.example.medication.features.patients.domain.repositories.PatientLinkRepository
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject

/**
 * Push de Firebase. El backend lo envía cuando el cuidador agrega, edita o elimina algo.
 * Funciona aunque la app esté cerrada: sincroniza, reprograma las alarmas y avisa del cambio.
 * Si no hay internet o falla, WorkManager lo reintenta (y de todos modos sincroniza cada ~15 min).
 */
@AndroidEntryPoint
class MedicationMessagingService : FirebaseMessagingService() {

    @Inject lateinit var syncChanges: SyncMedicationChangesUseCase
    @Inject lateinit var notifier: MedicationChangeNotifier
    @Inject lateinit var patientLink: PatientLinkRepository

    // Firebase renueva el token de vez en cuando: se avisa al backend
    override fun onNewToken(token: String) {
        runBlocking { patientLink.updatePushToken(token) }
    }

    // Se ejecuta en un hilo de fondo con ~20 s de margen, por eso se puede esperar la red aquí
    override fun onMessageReceived(message: RemoteMessage) {
        if (patientLink.getLinkedPatientName() == null) return // teléfono sin vincular

        val result = runBlocking { withTimeoutOrNull(SYNC_TIMEOUT_MS) { syncChanges() } }
        val changes = result?.getOrNull()
        if (changes != null) {
            notifier.notify(changes)
        } else {
            MedicationSyncScheduler.syncNow(applicationContext)
        }
    }

    private companion object {
        const val SYNC_TIMEOUT_MS = 15_000L
    }
}
