package com.android.finance.calendar.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val DeepSpace = Color(0xFF0B0D17)
val NebulaPurple = Color(0xFF4B0082)
val Starlight = Color(0xFFE0E0E0)
val MoonGlow = Color(0xFFFFF9C4)

private val CosmicColorScheme = darkColorScheme(
    primary = NebulaPurple,
    onPrimary = Color.White,
    secondary = Color(0xFF1A237E),
    surface = DeepSpace,
    onSurface = Starlight,
    background = DeepSpace,
    onBackground = Starlight
)

@Composable
fun CosmicCalendarTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = CosmicColorScheme,
        content = content
    )
}
