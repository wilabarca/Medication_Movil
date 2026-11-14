package com.example.medication.core.di

import com.example.medication.core.hardware.data.AndroidAlarmScheduler
import com.example.medication.core.hardware.data.CameraPhotoCapture
import com.example.medication.core.hardware.data.GoogleQrCodeScanner
import com.example.medication.core.hardware.data.RoomAlarmPlanner
import com.example.medication.core.hardware.data.ZxingQrCodeGenerator
import com.example.medication.core.hardware.domain.AlarmPlanner
import com.example.medication.core.hardware.domain.AlarmScheduler
import com.example.medication.core.hardware.domain.PhotoCapture
import com.example.medication.core.hardware.domain.QrCodeGenerator
import com.example.medication.core.hardware.domain.QrCodeScanner
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class HardwareModulo {

    // ---- QR ----
    @Binds
    @Singleton
    abstract fun bindQrCodeGenerator(impl: ZxingQrCodeGenerator): QrCodeGenerator

    @Binds
    @Singleton
    abstract fun bindQrCodeScanner(impl: GoogleQrCodeScanner): QrCodeScanner

    // ---- Cámara ----
    @Binds
    @Singleton
    abstract fun bindPhotoCapture(impl: CameraPhotoCapture): PhotoCapture

    // ---- Alarmas ----
    @Binds
    @Singleton
    abstract fun bindAlarmScheduler(impl: AndroidAlarmScheduler): AlarmScheduler

    @Binds
    @Singleton
    abstract fun bindAlarmPlanner(impl: RoomAlarmPlanner): AlarmPlanner
}
