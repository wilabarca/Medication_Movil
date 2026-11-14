package com.example.medication.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Navy,
    onPrimary = Color.White,
    primaryContainer = AvatarBg,
    onPrimaryContainer = Navy,
    secondary = InkMuted,
    onSecondary = Color.White,
    tertiary = SuccessText,
    tertiaryContainer = SuccessBg,
    onTertiaryContainer = SuccessText,
    background = ScreenBackground,
    onBackground = InkDark,
    surface = Color.White,
    onSurface = InkDark,
    surfaceVariant = AvatarBg,
    onSurfaceVariant = InkMuted,
    outline = CardBorder,
    outlineVariant = CardBorder,
    error = ErrorRed
)

@Composable
fun MedicationTheme(content: @Composable () -> Unit) {
    // Solo tema claro: el diseño no define modo oscuro
    MaterialTheme(colorScheme = LightColors, content = content)
}
