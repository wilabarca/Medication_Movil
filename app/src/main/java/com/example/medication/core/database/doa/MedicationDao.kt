package com.example.medication.core.database.doa

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.medication.core.database.entities.MedicationEntity
import com.example.medication.core.database.entities.MedicationScheduleEntity
import com.example.medication.core.database.entities.MedicationWithSchedules
import com.example.medication.core.database.entities.ScheduleWithMedication
import kotlinx.coroutines.flow.Flow

@Dao
abstract class MedicationDao {

    @Transaction
    @Query("SELECT * FROM medications ORDER BY name COLLATE NOCASE")
    abstract fun observeAll(): Flow<List<MedicationWithSchedules>>

    @Transaction
    @Query("SELECT * FROM medication_schedules")
    abstract suspend fun getAllSchedules(): List<ScheduleWithMedication>

    @Transaction
    @Query("SELECT * FROM medication_schedules WHERE id = :scheduleId")
    abstract suspend fun getScheduleWithMedication(scheduleId: Long): ScheduleWithMedication?

    @Query("SELECT id FROM medication_schedules")
    abstract suspend fun getScheduleIds(): List<Long>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    protected abstract suspend fun insertMedications(items: List<MedicationEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    protected abstract suspend fun insertSchedules(items: List<MedicationScheduleEntity>)

    // Los horarios se borran solos (ON DELETE CASCADE)
    @Query("DELETE FROM medications")
    abstract suspend fun clear()

    /** Reemplaza todo lo guardado por lo que llegó del backend, en una sola transacción. */
    @Transaction
    open suspend fun replaceAll(
        medications: List<MedicationEntity>,
        schedules: List<MedicationScheduleEntity>
    ) {
        clear()
        insertMedications(medications)
        insertSchedules(schedules)
    }
}
