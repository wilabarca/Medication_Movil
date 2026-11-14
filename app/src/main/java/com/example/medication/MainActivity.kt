package com.example.medication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.medication.core.navigation.NavigationApp
import com.example.medication.core.navigation.Routes
import com.example.medication.core.theme.MedicationTheme
import com.example.medication.features.auth.data.datasources.local.RoleLocalDataSource
import com.example.medication.features.auth.data.datasources.local.SessionLocalDataSource
import com.example.medication.features.auth.domain.entities.UserRole
import com.example.medication.features.patients.data.datasources.PatientLinkLocalDataSource
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var session: SessionLocalDataSource

    @Inject
    lateinit var patientLink: PatientLinkLocalDataSource

    @Inject
    lateinit var roleLocal: RoleLocalDataSource

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Cuidador con sesión -> su home; rol paciente (vinculado o no) -> home del paciente
        val startDestination = when {
            session.getCaregiverToken() != null -> Routes.CAREGIVER_HOME
            patientLink.getDeviceToken() != null || roleLocal.getRole() == UserRole.PATIENT -> Routes.PATIENT_HOME
            else -> Routes.ROLE_SELECTOR
        }

        setContent {
            MedicationTheme {
                NavigationApp(startDestination = startDestination)
            }
        }
    }
}