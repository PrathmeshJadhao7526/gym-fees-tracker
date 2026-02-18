package com.example.somethingapp.ui.theme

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
    primary = GymGreen60,
    onPrimary = Color.Black,
    primaryContainer = GymGreen20,
    onPrimaryContainer = GymGreen80,
    secondary = AmberAccent40,
    onSecondary = Color.Black,
    secondaryContainer = AmberAccent20,
    onSecondaryContainer = AmberAccent80,
    tertiary = AccentBlue,
    background = DarkSurface,
    surface = DarkSurfaceVariant,
    surfaceVariant = DarkCard,
    onBackground = OnDarkText,
    onSurface = OnDarkText,
    onSurfaceVariant = OnDarkTextSecondary,
    error = OverdueRed,
    onError = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = GymGreen40,
    onPrimary = Color.White,
    primaryContainer = GymGreen80,
    onPrimaryContainer = GymGreen20,
    secondary = AmberAccent40,
    onSecondary = Color.Black,
    secondaryContainer = AmberAccent80,
    onSecondaryContainer = AmberAccent20,
    tertiary = AccentBlue,
    background = LightBackground,
    surface = LightCard,
    surfaceVariant = LightSurface,
    onBackground = OnLightText,
    onSurface = OnLightText,
    onSurfaceVariant = OnLightTextSecondary,
    error = OverdueRed,
    onError = Color.White
)

@Composable
fun GymFeesTrackerTheme(
    darkModePreference: String = "system",
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val darkTheme = when (darkModePreference) {
        "dark" -> true
        "light" -> false
        else -> isSystemInDarkTheme()
    }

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