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
    val ringAccent: Color,
    val notificationAccent: Color,
    val alarmAccent: Color,
    val mediaAccent: Color,
    val delayAccent: Color,
    val thresholdAccent: Color,
)

private val LightNeumorphicColors = NeumorphicColors(
    canvas = NeuLightCanvas,
    surfaceElevated = NeuLightSurfaceElevated,
    surfaceRecessed = NeuLightSurfaceRecessed,
    lightShadow = NeuLightHighlight,
    darkShadow = NeuLightShadow,
    borderSpecularity = NeuLightHighlight.copy(alpha = 0.92f),
    successAccent = EmeraldSuccess,
    successContainer = EmeraldSuccessContainer,
    warningAccent = WarningAmber,
    warningContainer = WarningAmberContainer,
    ringAccent = RingIndigo,
    notificationAccent = NotifCyan,
    alarmAccent = AlarmRose,
    mediaAccent = MediaViolet,
    delayAccent = DelayBlue,
    thresholdAccent = ThresholdAmber,
)

private val DarkNeumorphicColors = NeumorphicColors(
    canvas = NeuDarkCanvas,
    surfaceElevated = NeuDarkSurfaceElevated,
    surfaceRecessed = NeuDarkSurfaceRecessed,
    lightShadow = NeuDarkHighlight,
    darkShadow = NeuDarkShadow,
    borderSpecularity = NeuDarkHighlight.copy(alpha = 0.68f),
    successAccent = DarkEmeraldSuccess,
    successContainer = DarkEmeraldSuccessContainer,
    warningAccent = DarkWarningAmber,
    warningContainer = DarkWarningAmberContainer,
    ringAccent = DarkRingIndigo,
    notificationAccent = DarkNotifCyan,
    alarmAccent = DarkAlarmRose,
    mediaAccent = DarkMediaViolet,
    delayAccent = DarkDelayBlue,
    thresholdAccent = DarkThresholdAmber,
)

val LocalNeumorphicColors = staticCompositionLocalOf { LightNeumorphicColors }

private val DarkColorScheme = darkColorScheme(
    primary = DarkIndigoPrimary,
    onPrimary = OnDarkIndigoPrimary,
    primaryContainer = DarkIndigoPrimaryContainer,
    onPrimaryContainer = OnDarkIndigoPrimaryContainer,
    secondary = DarkOceanSecondary,
    onSecondary = OnDarkOceanSecondary,
    secondaryContainer = DarkOceanSecondaryContainer,
    onSecondaryContainer = OnDarkOceanSecondaryContainer,
    tertiary = DarkCoralTertiary,
    onTertiary = OnDarkCoralTertiary,
    tertiaryContainer = DarkCoralTertiaryContainer,
    onTertiaryContainer = OnDarkCoralTertiaryContainer,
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
    primary = IndigoPrimary,
    onPrimary = OnIndigoPrimary,
    primaryContainer = IndigoPrimaryContainer,
    onPrimaryContainer = OnIndigoPrimaryContainer,
    secondary = OceanSecondary,
    onSecondary = OnOceanSecondary,
    secondaryContainer = OceanSecondaryContainer,
    onSecondaryContainer = OnOceanSecondaryContainer,
    tertiary = CoralTertiary,
    onTertiary = OnCoralTertiary,
    tertiaryContainer = CoralTertiaryContainer,
    onTertiaryContainer = OnCoralTertiaryContainer,
    background = NeuLightCanvas,
    onBackground = LightOnSurface,
    surface = NeuLightSurfaceElevated,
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
