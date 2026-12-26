package com.rahatgul.shiftmate.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Calm, high-contrast palette: readable outdoors and on night shifts.
private val Navy = Color(0xFF12355B)
private val Teal = Color(0xFF0E7C7B)
private val Amber = Color(0xFFF2A900)

private val LightColors = lightColorScheme(
    primary = Navy, secondary = Teal, tertiary = Amber
)
private val DarkColors = darkColorScheme(
    primary = Color(0xFF9FC2E8), secondary = Color(0xFF5FD3D0), tertiary = Amber
)

@Composable
fun ShiftMateTheme(darkTheme: Boolean = false, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}
