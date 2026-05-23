package com.example.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = KingdomPrimary,
    secondary = KingdomSecondary,
    tertiary = KingdomAccent,
    background = KingdomBackgroundDark,
    surface = KingdomSurfaceDark,
    onPrimary = KingdomBackgroundDark,
    onSecondary = KingdomBackgroundDark,
    onTertiary = KingdomBackgroundDark,
    onBackground = KingdomOnSurfaceDark,
    onSurface = KingdomOnSurfaceDark
)

private val LightColorScheme = lightColorScheme(
    primary = KingdomPrimary,
    secondary = KingdomSecondary,
    tertiary = KingdomTertiary,
    background = KingdomBackgroundLight,
    surface = KingdomSurfaceLight,
    onPrimary = KingdomOnPrimaryLight,
    onSecondary = KingdomOnPrimaryLight,
    onTertiary = KingdomOnPrimaryLight,
    onBackground = KingdomOnSurfaceLight,
    onSurface = KingdomOnSurfaceLight
)

@Composable
fun ConceptKingdomTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+ (Only use if desired, otherwise default to brand colors)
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

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            window.navigationBarColor = colorScheme.background.toArgb()
            
            val windowInsetsController = WindowCompat.getInsetsController(window, view)
            windowInsetsController.isAppearanceLightStatusBars = !darkTheme
            windowInsetsController.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
