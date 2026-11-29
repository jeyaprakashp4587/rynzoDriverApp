package com.example.rynzodriver.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = UberWhite,
    onPrimary = UberBlack,
    primaryContainer = UberBlue,
    onPrimaryContainer = UberWhite,
    secondary = UberBlue,
    onSecondary = UberWhite,
    background = UberBlack,
    onBackground = UberWhite,
    surface = UberInk,
    onSurface = UberWhite,
    surfaceVariant = UberDarkGrey,
    onSurfaceVariant = UberLightGrey,
    outline = UberDarkGrey,
    error = UberRed
)

private val LightColorScheme = lightColorScheme(
    primary = UberBlack,
    onPrimary = UberWhite,
    primaryContainer = UberSurface,
    onPrimaryContainer = UberInk,
    secondary = UberBlue,
    onSecondary = UberWhite,
    background = UberGrey,
    onBackground = UberInk,
    surface = UberWhite,
    onSurface = UberInk,
    surfaceVariant = UberSurface,
    onSurfaceVariant = UberDarkGrey,
    outline = UberDivider,
    error = UberRed
)

@Composable
fun RynzoDriverTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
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
