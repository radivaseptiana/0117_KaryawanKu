package com.example.karyawanku.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = PrimaryGray,
    onPrimary = BackgroundWhite,

    secondary = MediumGray,
    onSecondary = BackgroundWhite,

    primaryContainer = LightGray,
    onPrimaryContainer = TextDark,

    background = BackgroundWhite,
    onBackground = TextDark,

    surface = BackgroundWhite,
    onSurface = TextDark,

    surfaceVariant = LightGray,
    onSurfaceVariant = MediumGray,

    outline = BorderGray,

    error = ErrorRed,
    onError = BackgroundWhite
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