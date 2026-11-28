package com.example.medication.features.home.presentation.viewmodels

import androidx.lifecycle.ViewModel
import com.example.medication.features.auth.domain.usecases.LogoutUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

/** Cierra la sesión del cuidador desde el botón "Salir" de la barra inferior. */
@HiltViewModel
class CaregiverSessionViewModel @Inject constructor(
    private val logoutUseCase: LogoutUseCase
) : ViewModel() {

    fun onLogout() = logoutUseCase()
}
