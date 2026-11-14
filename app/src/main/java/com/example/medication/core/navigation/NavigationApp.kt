package com.example.medication.core.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.medication.features.auth.presentation.screens.LoginScreen
import com.example.medication.features.auth.presentation.screens.RegisterScreen
import com.example.medication.features.auth.presentation.screens.RoleSelectorScreen
import com.example.medication.features.home.presentation.screens.CaregiverHomeScreen
import com.example.medication.features.home.presentation.screens.PatientHomeScreen
import com.example.medication.features.medication.presentation.screens.AddMedicationScreen
import com.example.medication.features.medication.presentation.screens.MedicationListScreen
import com.example.medication.features.patientprofiles.presentation.screens.AddPatientScreen
import com.example.medication.features.patientprofiles.presentation.screens.PatientQrScreen
import com.example.medication.features.patients.presentation.screens.PatientLinkScreen

@Composable
fun NavigationApp(startDestination: String) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = startDestination) {

        // ---------- Rol y autenticación ----------
        composable(Routes.ROLE_SELECTOR) {
            RoleSelectorScreen(
                onCaregiverSelected = { navController.navigate(Routes.LOGIN) },
                onPatientSelected = { navController.goToPatientHome() }
            )
        }

        composable(Routes.LOGIN) {
            LoginScreen(
                onLoginSuccess = { navController.goToCaregiverHome() },
                onNavigateToRegister = { navController.navigate(Routes.REGISTER) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.REGISTER) {
            RegisterScreen(
                onRegisterSuccess = { navController.goToCaregiverHome() },
                onNavigateToLogin = { navController.popBackStack() },
                onBack = { navController.popBackStack() }
            )
        }

        // ---------- Cuidador ----------
        composable(Routes.CAREGIVER_HOME) {
            CaregiverHomeScreen(
                onLoggedOut = { navController.goToRoleSelector() },
                onMenuItemClick = { item -> item.route?.let { navController.navigate(it) } },
                onPatientClick = { patient -> navController.navigate(Routes.patientQr(patient.id)) },
                onSeeMedications = { navController.navigate(Routes.MEDICATIONS) }
            )
        }

        composable(Routes.ADD_PATIENT) {
            AddPatientScreen(
                onBack = { navController.popBackStack() },
                onPatientCreated = { patientId ->
                    // Al crear, pasa directo al QR; "atrás" regresa al home
                    navController.navigate(Routes.patientQr(patientId)) {
                        popUpTo(Routes.ADD_PATIENT) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Routes.PATIENT_QR,
            arguments = listOf(navArgument("patientId") { type = NavType.StringType })
        ) {
            PatientQrScreen(onBack = { navController.popBackStack() })
        }

        composable(Routes.MEDICATIONS) {
            MedicationListScreen(
                onBack = { navController.popBackStack() },
                onAddMedication = { navController.navigate(Routes.ADD_MEDICATION) }
            )
        }

        composable(Routes.ADD_MEDICATION) {
            AddMedicationScreen(
                onBack = { navController.popBackStack() },
                onSaved = {
                    // Al guardar vuelve a donde estaba: la lista se actualiza sola
                    navController.popBackStack()
                }
            )
        }

        // ---------- Paciente ----------
        composable(Routes.PATIENT_LINK) {
            PatientLinkScreen(
                onBack = { navController.popBackStack() },
                onLinked = { navController.goToPatientHome() }
            )
        }

        composable(Routes.PATIENT_HOME) {
            PatientHomeScreen(
                onLinkClick = { navController.navigate(Routes.PATIENT_LINK) },
                onChangeRole = { navController.goToRoleSelector() }
            )
        }
    }
}

// Limpia la pila para que "atrás" no regrese a pantallas anteriores
private fun NavController.goToCaregiverHome() {
    navigate(Routes.CAREGIVER_HOME) { popUpTo(graph.id) { inclusive = true } }
}

private fun NavController.goToPatientHome() {
    navigate(Routes.PATIENT_HOME) { popUpTo(graph.id) { inclusive = true } }
}

private fun NavController.goToRoleSelector() {
    navigate(Routes.ROLE_SELECTOR) { popUpTo(graph.id) { inclusive = true } }
}
