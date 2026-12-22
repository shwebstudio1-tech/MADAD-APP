package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val MadadDarkColorScheme = darkColorScheme(
    primary = BrandPrimary,
    onPrimary = BrandOnPrimary,
    primaryContainer = BrandPrimaryDark,
    secondary = BrandSecondary,
    secondaryContainer = BrandSecondaryContainer,
    background = DarkBackground,
    surface = DarkSurface,
    surfaceVariant = DarkSurfaceVariant,
    outline = DarkOutline,
    onBackground = DarkOnSurface,
    onSurface = DarkOnSurface,
    onSurfaceVariant = DarkOnSurfaceMuted,
    error = BrandError
)

private val MadadLightColorScheme = lightColorScheme(
    primary = BrandPrimary,
    onPrimary = BrandOnPrimary,
    primaryContainer = BrandPrimaryContainer,
    secondary = BrandSecondary,
    secondaryContainer = BrandSecondaryContainer,
    background = LightBackground,
    surface = LightSurface,
    surfaceVariant = LightSurfaceVariant,
    outline = LightOutline,
    onBackground = LightOnSurface,
    onSurface = LightOnSurface,
    onSurfaceVariant = LightOnSurfaceMuted,
    error = BrandError
)

private val EnTypography = madadTypography(isUrdu = false)
private val UrTypography = madadTypography(isUrdu = true)

@Composable
fun MadadTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    isUrdu: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) MadadDarkColorScheme else MadadLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = if (isUrdu) UrTypography else EnTypography,
        content = content
    )
}
