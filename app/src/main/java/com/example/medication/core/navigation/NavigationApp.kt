package com.example.medication.core.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.medication.core.ui.AlertHost
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.medication.core.ui.CaregiverTab
import com.example.medication.features.auth.presentation.screens.LoginScreen
import com.example.medication.features.auth.presentation.screens.RegisterScreen
import com.example.medication.features.auth.presentation.screens.RoleSelectorScreen
import com.example.medication.features.home.presentation.screens.CaregiverHomeScreen
import com.example.medication.features.home.presentation.screens.PatientHomeScreen
import com.example.medication.features.home.presentation.viewmodels.CaregiverSessionViewModel
import com.example.medication.features.medication.presentation.screens.AddMedicationScreen
import com.example.medication.features.medication.presentation.screens.MedicationListScreen
import com.example.medication.features.patientprofiles.presentation.screens.AddPatientScreen
import com.example.medication.features.patientprofiles.presentation.screens.PatientDetailScreen
import com.example.medication.features.patientprofiles.presentation.screens.PatientQrScreen
import com.example.medication.features.patientprofiles.presentation.screens.PatientsListScreen
import com.example.medication.features.patients.presentation.screens.PatientLinkScreen

@Composable
fun NavigationApp(startDestination: String) {
    val navController = rememberNavController()
    val sessionViewModel: CaregiverSessionViewModel = hiltViewModel()

    // Barra inferior del cuidador: "Salir" (ya confirmado en el diálogo) cierra sesión y va al login
    val onCaregiverTab: (CaregiverTab) -> Unit = { tab ->
        if (tab == CaregiverTab.LOGOUT) {
            sessionViewModel.onLogout()
            navController.goToLogin()
        } else {
            navController.openCaregiverTab(tab)
        }
    }

    androidx.compose.foundation.layout.Box(Modifier.fillMaxSize()) {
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
                onBack = {
                    // Tras cerrar sesión no hay pantalla anterior: se vuelve a elegir el rol
                    if (navController.previousBackStackEntry != null) navController.popBackStack()
                    else navController.goToRoleSelector()
                }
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
                // Al tocar la card del paciente se abre su detalle con sus medicamentos
                onPatientClick = { patient -> navController.navigate(Routes.patientDetail(patient.id)) },
                onSeeMedications = { navController.navigate(Routes.MEDICATIONS) },
                onTabSelected = onCaregiverTab
            )
        }

        // Pestaña "Pacientes": todos los pacientes del cuidador
        composable(Routes.PATIENTS) {
            PatientsListScreen(
                onPatientClick = { patient -> navController.navigate(Routes.patientDetail(patient.id)) },
                onAddPatient = { navController.navigate(Routes.ADD_PATIENT) },
                onTabSelected = onCaregiverTab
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
            route = Routes.PATIENT_DETAIL,
            arguments = listOf(navArgument("patientId") { type = NavType.StringType })
        ) {
            PatientDetailScreen(
                onBack = { navController.popBackStack() },
                onViewQr = { patientId -> navController.navigate(Routes.patientQr(patientId)) },
                onAddMedication = { patientId -> navController.navigate(Routes.addMedication(patientId)) },
                onEditMedication = { patientId, medicationId ->
                    navController.navigate(Routes.editMedication(patientId, medicationId))
                },
                onPatientDeleted = { navController.popBackStack() },
                onTabSelected = onCaregiverTab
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
                onAddMedication = { navController.navigate(Routes.ADD_MEDICATION) },
                onEditMedication = { medication ->
                    navController.navigate(Routes.editMedication(medication.patientId, medication.id))
                },
                onTabSelected = onCaregiverTab
            )
        }

        // Agregar (sin argumentos) o editar (patientId + medicationId)
        composable(
            route = Routes.ADD_MEDICATION_ROUTE,
            arguments = listOf(
                navArgument("patientId") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                },
                navArgument("medicationId") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) {
            AddMedicationScreen(
                onBack = { navController.popBackStack() },
                onSaved = {
                    // Al guardar vuelve a donde estaba: la pantalla anterior se actualiza sola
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
    AlertHost()
    }
}

// Barra inferior del cuidador. Cada pestaña se abre encima del Inicio, así "atrás" siempre regresa a él.
private fun NavController.openCaregiverTab(tab: CaregiverTab) {
    val route = when (tab) {
        CaregiverTab.HOME -> Routes.CAREGIVER_HOME
        CaregiverTab.PATIENTS -> Routes.PATIENTS
        CaregiverTab.MEDICATIONS -> Routes.MEDICATIONS
        CaregiverTab.LOGOUT -> return // lo maneja NavigationApp
    }
    navigate(route) {
        popUpTo(Routes.CAREGIVER_HOME) { inclusive = false }
        launchSingleTop = true
    }
}

// Limpia la pila para que "atrás" no regrese a pantallas anteriores
private fun NavController.goToCaregiverHome() {
    navigate(Routes.CAREGIVER_HOME) { popUpTo(graph.id) { inclusive = true } }
}

// Después de cerrar sesión: pantalla de inicio de sesión con la pila limpia
private fun NavController.goToLogin() {
    navigate(Routes.LOGIN) { popUpTo(graph.id) { inclusive = true } }
}

private fun NavController.goToPatientHome() {
    navigate(Routes.PATIENT_HOME) { popUpTo(graph.id) { inclusive = true } }
}

private fun NavController.goToRoleSelector() {
    navigate(Routes.ROLE_SELECTOR) { popUpTo(graph.id) { inclusive = true } }
}
