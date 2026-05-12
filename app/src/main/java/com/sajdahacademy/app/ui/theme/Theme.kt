package com.sajdahacademy.app.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/* Brand-locked Material 3 schemes — cornflower blue primary, slate
   neutrals. No Material You dynamic colour: the logo defines a fixed
   identity (the blue is THE colour) and dynamic theming would dilute
   it. Green/red from the logo triad are reserved for accent surfaces
   (status chips, category tags) and aren't wired into the scheme. */

private val LightColors = lightColorScheme(
    primary = BrandBlue500,
    onPrimary = Color.White,
    primaryContainer = BrandBlue100,
    onPrimaryContainer = BrandBlue950,
    secondary = BrandBlue600,
    onSecondary = Color.White,
    secondaryContainer = BrandBlue50,
    onSecondaryContainer = BrandBlue900,
    tertiary = BrandGreen,
    onTertiary = Color.White,
    background = Slate50,
    onBackground = Slate900,
    surface = Color.White,
    onSurface = Slate900,
    surfaceVariant = Slate100,
    onSurfaceVariant = Slate600,
    outline = Slate200,
    outlineVariant = Slate200,
    error = StateAbsent,
    onError = Color.White,
)

private val DarkColors = darkColorScheme(
    primary = BrandBlue300,
    onPrimary = BrandBlue950,
    primaryContainer = BrandBlue800,
    onPrimaryContainer = BrandBlue100,
    secondary = BrandBlue200,
    onSecondary = BrandBlue950,
    secondaryContainer = BrandBlue700,
    onSecondaryContainer = BrandBlue50,
    tertiary = Color(0xFF6BD18F),          // green lightened for dark surfaces
    onTertiary = Color(0xFF06280F),
    background = BrandBlue950,
    onBackground = Slate100,
    surface = Color(0xFF1A2742),           // brand-blue-950 lifted for cards
    onSurface = Slate100,
    surfaceVariant = BrandBlue900,
    onSurfaceVariant = BrandBlue200,
    outline = Color(0xFF2C3E63),
    outlineVariant = Color(0xFF2C3E63),
    error = Color(0xFFFCA5A5),
    onError = Color(0xFF450A0A),
)

@Composable
fun SajdahTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colors = if (darkTheme) DarkColors else LightColors
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = Color.Transparent.toArgb()
            window.navigationBarColor = Color.Transparent.toArgb()
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }
    MaterialTheme(
        colorScheme = colors,
        typography = SajdahTypography,
        content = content,
    )
}
