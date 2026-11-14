package com.example.medication.features.medication.data.di

import com.example.medication.features.medication.data.datasources.remote.api.MedicationApi
import com.example.medication.features.medication.data.repositories.MedicationRepositoryImpl
import com.example.medication.features.medication.domain.repositories.MedicationRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class MedicationModule {

    @Binds
    @Singleton
    abstract fun bindMedicationRepository(impl: MedicationRepositoryImpl): MedicationRepository

    companion object {
        @Provides
        @Singleton
        fun provideMedicationApi(retrofit: Retrofit): MedicationApi =
            retrofit.create(MedicationApi::class.java)
    }
}
