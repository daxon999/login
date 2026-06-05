package com.dxn.login.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryGreen,
    onPrimary = TextOnGreen,
    secondary = SecondaryGreen,
    onSecondary = TextOnGreen,
    background = BackgroundDark,
    onBackground = TextPrimary,
    surface = SurfaceDark,
    onSurface = TextPrimary,
    error = ErrorRed,
    onError = Color.White,
    surfaceVariant = Color(0xFF252525),
    onSurfaceVariant = TextSecondary,
    outline = Color(0xFF333333)
)

@Composable
fun LoginTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography,
        content = content
    )
}
