package com.example.medication.core.ui

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Medication
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.medication.core.theme.ErrorRed

/** Pestañas de la barra inferior del paciente. "Salir" no abre pantalla: pide confirmación. */
enum class PatientTab(val label: String, val icon: ImageVector) {
    HOME("Inicio", Icons.Outlined.Home),
    MEDICATIONS("Medicamentos", Icons.Outlined.Medication),
    LOGOUT("Salir", Icons.AutoMirrored.Outlined.Logout)
}

/**
 * Barra del paciente: Inicio, Medicamentos y Salir.
 * Al confirmar "Salir" se llama a [onLogout] (vuelve a la pantalla principal).
 * El teléfono sigue vinculado, así que las alarmas siguen sonando.
 */
@Composable
fun PatientScaffold(
    selected: PatientTab,
    onTabSelected: (PatientTab) -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val tabs = PatientTab.entries
    var confirmLogout by remember { mutableStateOf(false) }

    BottomBarScaffold(
        items = tabs.map { tab ->
            NavItem(tab.label, tab.icon, tint = if (tab == PatientTab.LOGOUT) ErrorRed else null)
        },
        selectedIndex = tabs.indexOf(selected),
        onItemSelected = { index ->
            val tab = tabs[index]
            if (tab == PatientTab.LOGOUT) confirmLogout = true else onTabSelected(tab)
        },
        modifier = modifier,
        content = content
    )

    if (confirmLogout) {
        LogoutConfirmDialog(
            message = "¿Seguro que quieres salir? Volverás a la pantalla principal. " +
                "Este teléfono seguirá vinculado y tus alarmas seguirán sonando.",
            onConfirm = {
                confirmLogout = false
                onLogout()
            },
            onDismiss = { confirmLogout = false },
            title = "¿Salir de la app?"
        )
    }
}
