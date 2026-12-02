package com.riostudio.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// RIO Studio premium dark studio palette.
private val DarkColorScheme = ColorScheme(
    background = Color(0xFF0E1013),
    surface = Color(0xFF15181D),
    surfaceContainer = Color(0xFF1C2027),
    surfaceContainerHighest = Color(0xFF2A2F37),
    inverseSurface = Color(0xFFE8EAED),
    inverseOnSurface = Color(0xFF0E1013),
    primary = Color(0xFF4C8DFF),
    primaryFixed = Color(0xFF4C8DFF),
    onPrimary = Color(0xFF0E1013),
    onPrimaryFixed = Color(0xFF0E1013),
    secondary = Color(0xFF8A93A0),
    secondaryFixed = Color(0xFFA3A9B3),
    onSecondary = Color(0xFF0E1013),
    onSecondaryFixed = Color(0xFF0E1013),
    tertiary = Color(0xFF3FB27F),
    surfaceFixed = Color(0xFF15181D),
    onSurfaceFixed = Color(0xFFE8EAED),
    surfaceFixedDim = Color(0xFF15181D),
    surfaceFixedBright = Color(0xFF1C2027),
    onSurface = Color(0xFFE8EAED),
    surfaceDim = Color(0xFF15181D),
    surfaceBright = Color(0xFF1C2027),
    surfaceContainerLow = Color(0xFF15181D),
    surfaceContainerLowest = Color(0xFF0E1013),
    onSurfaceFixedDim = Color(0xFF8A93A0),
    onSurfaceFixedBright = Color(0xFFE8EAED),
    onSurfaceVariant = Color(0xFFA3A9B3),
    outline = Color(0xFF2A2F37),
    outlineVariant = Color(0xFF1C2027),
    scrim = Color(0xFF000000),
    inversePrimary = Color(0xFF4C8DFF),
    surfaceTint = Color(0xFF4C8DFF),
    error = Color(0xFFE5534B),
    errorContainer = Color(0xFF2C1A19),
    onError = Color(0xFF0E1013),
    onErrorContainer = Color(0xFFE5534B)
)

private val LightColorScheme = dynamicLightColorScheme(isSystemInDarkTheme())

@Composable
fun RIOTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    SideEffect {
        // Keep the status/navigation bars dark to match the studio appearance.
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = MaterialTheme.typography,
        shapes = MaterialTheme.shapes,
        content = content
    )
}

@Composable
fun SurfaceElevated(content: @Composable () -> Unit) = androidx.compose.material3.Surface(
    color = MaterialTheme.colorScheme.surfaceContainer,
    content = content
)

@Composable
fun SurfaceBase(content: @Composable () -> Unit) = androidx.compose.material3.Surface(
    color = MaterialTheme.colorScheme.surface,
    content = content
)
