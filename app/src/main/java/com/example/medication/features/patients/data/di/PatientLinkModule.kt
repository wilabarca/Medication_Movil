package com.example.medication.features.patients.data.di

import com.example.medication.features.patients.data.datasources.remote.api.PatientLinkApi
import com.example.medication.features.patients.data.repositories.PatientLinkRepositoryImpl
import com.example.medication.features.patients.domain.repositories.PatientLinkRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class PatientLinkModule {

    @Binds
    @Singleton
    abstract fun bindPatientLinkRepository(impl: PatientLinkRepositoryImpl): PatientLinkRepository

    companion object {
        @Provides
        @Singleton
        fun providePatientLinkApi(retrofit: Retrofit): PatientLinkApi =
            retrofit.create(PatientLinkApi::class.java)
    }
}
