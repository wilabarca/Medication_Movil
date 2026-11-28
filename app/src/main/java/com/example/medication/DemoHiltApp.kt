package com.example.medication

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.example.medication.core.work.MedicationSyncScheduler
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class DemoHiltApp : Application(), Configuration.Provider {

    @Inject lateinit var workerFactory: HiltWorkerFactory

    // WorkManager crea los Worker con Hilt (así pueden usar casos de uso inyectados)
    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder().setWorkerFactory(workerFactory).build()

    override fun onCreate() {
        super.onCreate()
        // KEEP: si ya estaba programado no se reinicia. Si el teléfono no está vinculado, el Worker no hace nada.
        MedicationSyncScheduler.schedule(this)
    }
}
