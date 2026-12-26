package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val ArcadeDarkColorScheme = darkColorScheme(
    primary = HydroCyan,
    onPrimary = InkBlack,
    primaryContainer = HydroDeep,
    onPrimaryContainer = PaperWhite,
    secondary = SatireAmber,
    onSecondary = InkBlack,
    tertiary = WindowTeal,
    onTertiary = InkBlack,
    background = UrbanNight,
    onBackground = PaperWhite,
    surface = UrbanSurface,
    onSurface = PaperWhite,
    surfaceVariant = UrbanElevated,
    onSurfaceVariant = MutedSlate,
    outline = UrbanOutline,
    error = AlertRed,
    onError = PaperWhite,
)

@Composable
fun EdificioCriticasTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ArcadeDarkColorScheme,
        typography = Typography,
        content = content,
    )
}
