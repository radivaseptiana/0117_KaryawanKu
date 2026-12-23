package com.example.karyawanku.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = PrimaryBlue,
    onPrimary = BackgroundWhite,

    primaryContainer = LightBlue,
    onPrimaryContainer = DarkBlue,

    secondary = TextSecondary,
    onSecondary = BackgroundWhite,

    background = BackgroundBlue,
    onBackground = TextDark,

    surface = BackgroundWhite,
    onSurface = TextDark,

    surfaceVariant = LightBlue,
    onSurfaceVariant = TextSecondary,

    outline = BorderBlue,

    error = ErrorRed,
    onError = BackgroundWhite,
    errorContainer = ErrorBackground
)

@Composable
fun KaryawankuTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        content = content
    )
}