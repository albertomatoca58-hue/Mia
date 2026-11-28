package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = MiaPurplePrimary,
    onPrimary = MiaOnPurplePrimary,
    primaryContainer = MiaPurpleContainer,
    onPrimaryContainer = MiaOnPurpleContainer,
    secondary = MiaPinkSecondary,
    onSecondary = MiaOnPinkSecondary,
    secondaryContainer = MiaPinkContainer,
    onSecondaryContainer = MiaOnPinkContainer,
    tertiary = MiaOrchidTertiary,
    onTertiary = MiaOnOrchidTertiary,
    tertiaryContainer = MiaOrchidContainer,
    onTertiaryContainer = MiaOnOrchidContainer,
    background = MiaLightBackground,
    onBackground = MiaLightOnBackground,
    surface = MiaLightSurface,
    onSurface = MiaLightOnSurface,
    surfaceVariant = MiaLightSurfaceVariant,
    onSurfaceVariant = MiaLightOnSurfaceVariant,
    outline = MiaLightOutline,
    outlineVariant = MiaLightOutlineVariant,
    error = MiaErrorLight,
    errorContainer = MiaErrorContainerLight,
    onErrorContainer = MiaErrorOnContainerLight
)

private val DarkColorScheme = darkColorScheme(
    primary = MiaDarkPurplePrimary,
    onPrimary = MiaDarkOnPurplePrimary,
    primaryContainer = MiaDarkPurpleContainer,
    onPrimaryContainer = MiaDarkOnPurpleContainer,
    secondary = MiaDarkPinkSecondary,
    onSecondary = MiaDarkOnPinkSecondary,
    secondaryContainer = MiaDarkPinkContainer,
    onSecondaryContainer = MiaDarkOnPinkContainer,
    tertiary = MiaDarkOrchidTertiary,
    onTertiary = MiaDarkOnOrchidTertiary,
    tertiaryContainer = MiaDarkOrchidContainer,
    onTertiaryContainer = MiaDarkOnOrchidContainer,
    background = MiaDarkBackground,
    onBackground = MiaDarkOnBackground,
    surface = MiaDarkSurface,
    onSurface = MiaDarkOnSurface,
    surfaceVariant = MiaDarkSurfaceVariant,
    onSurfaceVariant = MiaDarkOnSurfaceVariant,
    outline = MiaDarkOutline,
    outlineVariant = MiaDarkOutlineVariant,
    error = MiaErrorDark,
    errorContainer = MiaErrorContainerDark,
    onErrorContainer = MiaErrorOnContainerDark
)

val MiaShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun MiaEnglishTheme(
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
        typography = MiaTypography,
        shapes = MiaShapes,
        content = content
    )
}
