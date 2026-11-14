package com.example.medication.core.hardware.data

import com.example.medication.core.database.doa.MedicationDao
import com.example.medication.core.hardware.domain.AlarmPlanner
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/**
 * Los BroadcastReceiver los crea Android, no Hilt. Con este punto de entrada
 * obtienen lo que necesitan sin depender de @AndroidEntryPoint.
 */
@EntryPoint
@InstallIn(SingletonComponent::class)
interface ReceiverEntryPoint {
    fun medicationDao(): MedicationDao
    fun alarmPlanner(): AlarmPlanner
    fun notificationHelper(): NotificationHelper
}
