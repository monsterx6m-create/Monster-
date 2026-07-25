package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = ShieldCyanAccent,
    onPrimary = Color.Black,
    primaryContainer = ShieldBluePrimary,
    onPrimaryContainer = Color.White,
    secondary = ShieldBluePrimary,
    onSecondary = Color.White,
    tertiary = SafeGreen,
    background = ShieldNavyDark,
    onBackground = Color.White,
    surface = ShieldNavyCard,
    onSurface = Color.White,
    surfaceVariant = Color(0xFF334155),
    onSurfaceVariant = Color(0xFFCBD5E1),
    error = DangerousRed,
    onError = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = ShieldBluePrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFEFF6FF), // Blue 50
    onPrimaryContainer = ShieldBluePrimary,
    secondary = ShieldNavyDark,
    onSecondary = Color.White,
    tertiary = SafeGreen,
    background = ShieldLightBg,
    onBackground = Color(0xFF0F172A),
    surface = ShieldSurfaceLight,
    onSurface = Color(0xFF0F172A),
    surfaceVariant = ShieldSlateSubtle,
    onSurfaceVariant = Color(0xFF64748B),
    outline = ShieldBorderLight,
    error = DangerousRed,
    onError = Color.White
)

@Composable
fun AIScamShieldTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Keep cohesive cybersecurity branding by default
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

