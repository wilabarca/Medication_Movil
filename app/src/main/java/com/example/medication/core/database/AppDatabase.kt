package com.example.medication.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.medication.core.database.doa.MedicationDao
import com.example.medication.core.database.entities.MedicationEntity
import com.example.medication.core.database.entities.MedicationScheduleEntity

@Database(
    entities = [MedicationEntity::class, MedicationScheduleEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun medicationDao(): MedicationDao
}
