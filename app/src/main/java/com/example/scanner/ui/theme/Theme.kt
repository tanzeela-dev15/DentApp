package com.example.scanner.ui.theme

import android.app.Activity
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

// Dark Theme
private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF90CAF9),         // Light blue accent
    onPrimary = Color.Black,
    background = Color(0xFF0D1B2A),      // Dark splash background
    surface = Color(0xFF0D1B2A),
    onBackground = Color.White,
    secondary = Color(0xFF37474F),
    onSurface = Color.White,
    tertiary = Color(0xFF90A4AE)
)
val LightColorScheme = lightColorScheme(
    primary = Color(0xFF003366),       // Dark Blue (used in button background)
    onPrimary = Color.White,           // White text on primary buttons
    background = Color.White,          // Whole screen background
    onBackground = Color.Black,        // Title text color
    surface = Color.White,             // Card or scaffold surface
    onSurface = Color.Black,           // General text color
    secondary = Color(0xFFCCCCCC),     // Not used now, optional gray
    tertiary = Color(0xFF204866)       // Subtitle text (used in the line below title)
)





@Composable
fun ScannerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = true,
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