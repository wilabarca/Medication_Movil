package com.example.medication.core.ui

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Medication
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector

/** Pestañas de la barra inferior del paciente. */
enum class PatientTab(val label: String, val icon: ImageVector) {
    HOME("Inicio", Icons.Outlined.Home),
    MEDICATIONS("Medicamentos", Icons.Outlined.Medication)
}

@Composable
fun PatientScaffold(
    selected: PatientTab,
    onTabSelected: (PatientTab) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val tabs = PatientTab.entries
    BottomBarScaffold(
        items = tabs.map { NavItem(it.label, it.icon) },
        selectedIndex = tabs.indexOf(selected),
        onItemSelected = { index -> onTabSelected(tabs[index]) },
        modifier = modifier,
        content = content
    )
}
