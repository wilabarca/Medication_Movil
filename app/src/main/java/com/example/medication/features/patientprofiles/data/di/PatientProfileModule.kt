package com.example.medication.features.patientprofiles.data.di

import com.example.medication.features.patientprofiles.data.datasources.remote.api.PatientProfileApi
import com.example.medication.features.patientprofiles.data.repositories.PatientProfileRepositoryImpl
import com.example.medication.features.patientprofiles.domain.repositories.PatientProfileRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class PatientProfileModule {

    @Binds
    @Singleton
    abstract fun bindPatientProfileRepository(impl: PatientProfileRepositoryImpl): PatientProfileRepository

    companion object {
        @Provides
        @Singleton
        fun providePatientProfileApi(retrofit: Retrofit): PatientProfileApi =
            retrofit.create(PatientProfileApi::class.java)
    }
}
