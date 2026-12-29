package com.example.bikesupport.ui.theme

import android.os.Build
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = BikeBluePrimaryDark,
    onPrimary = BikeBlueOnPrimaryDark,
    primaryContainer = BikeBlueContainerDark,
    onPrimaryContainer = BikeBlueOnContainerDark,
    secondary = BikeOrangeSecondaryDark,
    onSecondary = BikeOrangeOnSecondaryDark,
    secondaryContainer = BikeOrangeContainerDark,
    onSecondaryContainer = BikeOrangeOnContainerDark,
    tertiary = BikeTealTertiary,
    onTertiary = BikeTealOnTertiary,
    background = BikeBackgroundDark,
    surface = BikeSurfaceDark,
    surfaceVariant = BikeSurfaceVariantDark,
    onBackground = BikeOnSurfaceDark,
    onSurface = BikeOnSurfaceDark,
    onSurfaceVariant = BikeOnSurfaceVariantDark,
    outline = BikeSurfaceVariantDark,
    outlineVariant = BikeSurfaceVariantDark,
    error = StatusError,
    onError = Color.White,
    errorContainer = StatusErrorContainer,
    onErrorContainer = StatusError
)

private val LightColorScheme = lightColorScheme(
    primary = BikeBluePrimary,
    onPrimary = BikeBlueOnPrimary,
    primaryContainer = BikeBlueSoft,
    onPrimaryContainer = BikeBlueOnContainer,
    secondary = BikeOrangeSecondary,
    onSecondary = BikeOrangeOnSecondary,
    secondaryContainer = BikeOrangeContainer,
    onSecondaryContainer = BikeOrangeOnContainer,
    tertiary = BikeTealTertiary,
    onTertiary = BikeTealOnTertiary,
    background = BikeBackgroundLight,
    surface = BikeSurfaceLight,
    surfaceVariant = BikeSurfaceVariantLight,
    onBackground = BikeOnSurfaceLight,
    onSurface = BikeOnSurfaceLight,
    onSurfaceVariant = BikeOnSurfaceVariantLight,
    outline = BikeOutlineLight,
    outlineVariant = BikeBorderLight,
    error = StatusError,
    onError = Color.White,
    errorContainer = StatusErrorContainer,
    onErrorContainer = StatusError
)

@Composable
fun BikeSupportTheme(
    darkTheme: Boolean = false,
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