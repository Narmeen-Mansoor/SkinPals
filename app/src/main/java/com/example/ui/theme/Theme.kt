package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = EmeraldAccent,
    secondary = EmeraldDark,
    tertiary = WarningOrange,
    background = DarkBg,
    surface = SlateCard,
    onPrimary = Color.Black,
    onSecondary = Color.White,
    onTertiary = Color.Black,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    primaryContainer = SlateHeader,
    onPrimaryContainer = TextPrimary,
    surfaceVariant = Color(0xFF1E1E24),
    onSurfaceVariant = TextSecondary,
    outline = BorderColor
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Force dark theme for DermisAI Suite
    dynamicColor: Boolean = false, // Use our professional hand-crafted palette
    content: @Composable () -> Unit
) {
    // We always use our gorgeous dark color scheme
    val colorScheme = DarkColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
