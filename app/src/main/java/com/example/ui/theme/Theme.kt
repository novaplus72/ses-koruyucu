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
    val primaryGradStart: Color,
    val primaryGradEnd: Color,
    val ringAccent: Color,
    val ringGradEnd: Color,
    val notificationAccent: Color,
    val notificationGradEnd: Color,
    val alarmAccent: Color,
    val alarmGradEnd: Color,
    val mediaAccent: Color,
    val mediaGradEnd: Color,
    val delayAccent: Color,
    val delayGradEnd: Color,
    val thresholdAccent: Color,
    val thresholdGradEnd: Color,
    val successGradStart: Color,
    val successGradEnd: Color,
)

private val LightNeumorphicColors = NeumorphicColors(
    canvas = NeuLightCanvas,
    surfaceElevated = NeuLightSurfaceElevated,
    surfaceRecessed = NeuLightSurfaceRecessed,
    lightShadow = NeuLightHighlight,
    darkShadow = NeuLightShadow,
    borderSpecularity = NeuLightHighlight.copy(alpha = 0.95f),
    successAccent = EmeraldSuccess,
    successContainer = EmeraldSuccessContainer,
    warningAccent = WarningAmber,
    warningContainer = WarningAmberContainer,
    primaryGradStart = PrimaryGradStart,
    primaryGradEnd = PrimaryGradEnd,
    ringAccent = RingGradStart,
    ringGradEnd = RingGradEnd,
    notificationAccent = NotifGradStart,
    notificationGradEnd = NotifGradEnd,
    alarmAccent = AlarmGradStart,
    alarmGradEnd = AlarmGradEnd,
    mediaAccent = MediaGradStart,
    mediaGradEnd = MediaGradEnd,
    delayAccent = DelayGradStart,
    delayGradEnd = DelayGradEnd,
    thresholdAccent = ThresholdGradStart,
    thresholdGradEnd = ThresholdGradEnd,
    successGradStart = SuccessGradStart,
    successGradEnd = SuccessGradEnd,
)

private val DarkNeumorphicColors = NeumorphicColors(
    canvas = NeuDarkCanvas,
    surfaceElevated = NeuDarkSurfaceElevated,
    surfaceRecessed = NeuDarkSurfaceRecessed,
    lightShadow = NeuDarkHighlight,
    darkShadow = NeuDarkShadow,
    borderSpecularity = NeuDarkHighlight.copy(alpha = 0.72f),
    successAccent = DarkEmeraldSuccess,
    successContainer = DarkEmeraldSuccessContainer,
    warningAccent = DarkWarningAmber,
    warningContainer = DarkWarningAmberContainer,
    primaryGradStart = DarkPrimaryGradStart,
    primaryGradEnd = DarkPrimaryGradEnd,
    ringAccent = DarkRingGradStart,
    ringGradEnd = DarkRingGradEnd,
    notificationAccent = DarkNotifGradStart,
    notificationGradEnd = DarkNotifGradEnd,
    alarmAccent = DarkAlarmGradStart,
    alarmGradEnd = DarkAlarmGradEnd,
    mediaAccent = DarkMediaGradStart,
    mediaGradEnd = DarkMediaGradEnd,
    delayAccent = DarkDelayGradStart,
    delayGradEnd = DarkDelayGradEnd,
    thresholdAccent = DarkThresholdGradStart,
    thresholdGradEnd = DarkThresholdGradEnd,
    successGradStart = DarkSuccessGradStart,
    successGradEnd = DarkSuccessGradEnd,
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
    surface = NeuDarkSurfaceElevated,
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
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !darkTheme
            controller.isAppearanceLightNavigationBars = !darkTheme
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
