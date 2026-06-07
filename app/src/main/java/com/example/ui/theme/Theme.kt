package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val CosmicColorScheme = darkColorScheme(
    primary = IndigoPrimary,
    onPrimary = TextPrimary,
    secondary = CyanAccent,
    onSecondary = SlateBack,
    tertiary = EmeraldSuccess,
    background = SlateBack,
    onBackground = TextPrimary,
    surface = SlateSurf,
    onSurface = TextPrimary,
    error = CrimsonAlert
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Force gorgeous sleek terminal style by default
    dynamicColor: Boolean = false, // Force consistent Synapse Cosmic colors
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = CosmicColorScheme,
        typography = Typography,
        content = content
    )
}
