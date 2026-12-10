package com.arabicbible.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF8A6D1B),
    onPrimary = Color.White,
    secondary = Color(0xFFC9A227),
    background = Color(0xFFF7F1E3),
    surface = Color(0xFFFFFBF0),
    onBackground = Color(0xFF1E1B16),
    onSurface = Color(0xFF1E1B16)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFD9B84A),
    onPrimary = Color(0xFF1E1B16),
    secondary = Color(0xFFC9A227),
    background = Color(0xFF12100D),
    surface = Color(0xFF1E1B16),
    onBackground = Color(0xFFF7F1E3),
    onSurface = Color(0xFFF7F1E3)
)

/**
 * App theme. [darkMode] is "system" | "dark" | "light" (from Settings).
 * The app is Arabic-first, so callers should also set the layout
 * direction to RTL — MainActivity does that for the whole composition.
 */
@Composable
fun ArabicBibleTheme(
    darkMode: String = "system",
    content: @Composable () -> Unit
) {
    val dark = when (darkMode) {
        "dark" -> true
        "light" -> false
        else -> isSystemInDarkTheme()
    }
    MaterialTheme(
        colorScheme = if (dark) DarkColors else LightColors,
        content = content
    )
}
