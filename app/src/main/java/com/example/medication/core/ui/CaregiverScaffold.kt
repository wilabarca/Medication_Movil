package com.example.medication.core.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Medication
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.medication.core.theme.AvatarBg
import com.example.medication.core.theme.CardBorder
import com.example.medication.core.theme.ErrorRed
import com.example.medication.core.theme.InkMuted
import com.example.medication.core.theme.Navy

/** Pestañas de la barra inferior del cuidador. */
enum class CaregiverTab(val label: String, val icon: ImageVector) {
    HOME("Inicio", Icons.Outlined.Home),
    PATIENTS("Pacientes", Icons.Outlined.Group),
    MEDICATIONS("Medicamentos", Icons.Outlined.Medication),
    LOGOUT("Salir", Icons.AutoMirrored.Outlined.Logout) // no abre pantalla: pide confirmación y cierra sesión
}

/** Un botón de la barra inferior. tint = color propio cuando no está seleccionado (p. ej. rojo para salir). */
data class NavItem(val label: String, val icon: ImageVector, val tint: Color? = null)

/**
 * Pantalla con scroll y barra de navegación inferior fija (fondo, insets y teclado incluidos).
 * La usan el cuidador y el paciente.
 */
@Composable
fun BottomBarScaffold(
    items: List<NavItem>,
    selectedIndex: Int,
    onItemSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp),
            content = content
        )
        BottomNavBar(items = items, selectedIndex = selectedIndex, onSelected = onItemSelected)
    }
}

/**
 * Barra del cuidador: Inicio, Pacientes, Medicamentos y Salir.
 * "Salir" pregunta primero si de verdad se quiere cerrar sesión; solo si se confirma
 * llama a onTabSelected(CaregiverTab.LOGOUT).
 */
@Composable
fun CaregiverScaffold(
    selected: CaregiverTab,
    onTabSelected: (CaregiverTab) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val tabs = CaregiverTab.entries
    var confirmLogout by remember { mutableStateOf(false) }

    BottomBarScaffold(
        items = tabs.map { tab ->
            NavItem(tab.label, tab.icon, tint = if (tab == CaregiverTab.LOGOUT) ErrorRed else null)
        },
        selectedIndex = tabs.indexOf(selected),
        onItemSelected = { index ->
            val tab = tabs[index]
            if (tab == CaregiverTab.LOGOUT) confirmLogout = true else onTabSelected(tab)
        },
        modifier = modifier,
        content = content
    )

    if (confirmLogout) {
        AlertDialog(
            onDismissRequest = { confirmLogout = false },
            title = { Text("¿Cerrar sesión?") },
            text = { Text("¿Seguro que deseas cerrar sesión? Tendrás que iniciar sesión de nuevo para ver a tus pacientes.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmLogout = false
                    onTabSelected(CaregiverTab.LOGOUT)
                }) {
                    Text("Sí, cerrar sesión", color = ErrorRed, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmLogout = false }) {
                    Text("Cancelar", color = Navy)
                }
            }
        )
    }
}

@Composable
fun BottomNavBar(
    items: List<NavItem>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            items.forEachIndexed { index, item ->
                val isSelected = index == selectedIndex
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (isSelected) AvatarBg else Color.Transparent)
                        .clickable { onSelected(index) }
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label,
                        tint = if (isSelected) Navy else (item.tint ?: InkMuted),
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = item.label,
                        color = if (isSelected) Navy else (item.tint ?: InkMuted),
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
