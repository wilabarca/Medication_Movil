package com.example.medication.core.di

import android.content.Context
import androidx.room.Room
import com.example.medication.core.database.AppDatabase
import com.example.medication.core.database.doa.MedicationDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModulo {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "medication.db")
            // Es una copia del backend: si cambia el esquema se vuelve a descargar
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()

    @Provides
    fun provideMedicationDao(database: AppDatabase): MedicationDao = database.medicationDao()
}
