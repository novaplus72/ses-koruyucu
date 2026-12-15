package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

@Immutable
data class NeumorphicColors(
    val canvas: Color,
    val surfaceElevated: Color,
    val surfaceRecessed: Color,
    val lightShadow: Color,
    val darkShadow: Color,
    val borderSpecularity: Color,
    val successAccent: Color,
    val successContainer: Color,
    val warningAccent: Color,
    val warningContainer: Color,
)

private val LightNeumorphicColors = NeumorphicColors(
    canvas = NeuLightCanvas,
    surfaceElevated = NeuLightSurfaceElevated,
    surfaceRecessed = NeuLightSurfaceRecessed,
    lightShadow = NeuLightHighlight,
    darkShadow = NeuLightShadow,
    borderSpecularity = NeuLightHighlight.copy(alpha = 0.72f),
    successAccent = EmeraldSuccess,
    successContainer = EmeraldSuccessContainer,
    warningAccent = WarningAmber,
    warningContainer = WarningAmberContainer,
)

private val DarkNeumorphicColors = NeumorphicColors(
    canvas = NeuDarkCanvas,
    surfaceElevated = NeuDarkSurfaceElevated,
    surfaceRecessed = NeuDarkSurfaceRecessed,
    lightShadow = NeuDarkHighlight,
    darkShadow = NeuDarkShadow,
    borderSpecularity = NeuDarkHighlight.copy(alpha = 0.65f),
    successAccent = DarkEmeraldSuccess,
    successContainer = DarkEmeraldSuccessContainer,
    warningAccent = DarkWarningAmber,
    warningContainer = DarkWarningAmberContainer,
)

val LocalNeumorphicColors = staticCompositionLocalOf { LightNeumorphicColors }

private val DarkColorScheme = darkColorScheme(
    primary = DarkTealPrimary,
    onPrimary = OnDarkTealPrimary,
    primaryContainer = DarkTealPrimaryContainer,
    onPrimaryContainer = OnDarkTealPrimaryContainer,
    secondary = DarkSlateSecondary,
    onSecondary = OnDarkSlateSecondary,
    secondaryContainer = DarkSlateSecondaryContainer,
    onSecondaryContainer = OnDarkSlateSecondaryContainer,
    tertiary = DarkAmberTertiary,
    onTertiary = OnDarkAmberTertiary,
    tertiaryContainer = DarkAmberTertiaryContainer,
    onTertiaryContainer = OnDarkAmberTertiaryContainer,
    background = NeuDarkCanvas,
    onBackground = DarkOnSurface,
    surface = NeuDarkCanvas,
    onSurface = DarkOnSurface,
    surfaceVariant = NeuDarkSurfaceRecessed,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    outlineVariant = DarkOutline,
)

private val LightColorScheme = lightColorScheme(
    primary = TealPrimary,
    onPrimary = OnTealPrimary,
    primaryContainer = TealPrimaryContainer,
    onPrimaryContainer = OnTealPrimaryContainer,
    secondary = SlateSecondary,
    onSecondary = OnSlateSecondary,
    secondaryContainer = SlateSecondaryContainer,
    onSecondaryContainer = OnSlateSecondaryContainer,
    tertiary = AmberTertiary,
    onTertiary = OnAmberTertiary,
    tertiaryContainer = AmberTertiaryContainer,
    onTertiaryContainer = OnAmberTertiaryContainer,
    background = NeuLightCanvas,
    onBackground = LightOnSurface,
    surface = NeuLightCanvas,
    onSurface = LightOnSurface,
    surfaceVariant = NeuLightSurfaceRecessed,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline,
    outlineVariant = LightOutline,
)

@Composable
fun SesKoruyucuTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val neuColors = if (darkTheme) DarkNeumorphicColors else LightNeumorphicColors
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    CompositionLocalProvider(LocalNeumorphicColors provides neuColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content,
        )
    }
}
