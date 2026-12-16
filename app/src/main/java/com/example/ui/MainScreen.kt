package com.example.ui

import android.media.AudioManager
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.CountdownBanner
import com.example.ui.components.DelaySelectorCard
import com.example.ui.components.NeuCard
import com.example.ui.components.NeuCircleIconButton
import com.example.ui.components.NeuStatusLed
import com.example.ui.components.PermissionsSummaryCard
import com.example.ui.components.SetupGuideBottomSheet
import com.example.ui.components.VolumePanelCard
import com.example.ui.components.neuPressed
import com.example.ui.components.neuRaised
import com.example.ui.theme.LocalNeumorphicColors

@Composable
fun MainScreen(
    uiState: MainUiState,
    onToggleAutoRestore: (Boolean) -> Unit,
    onToggleMonitorMedia: (Boolean) -> Unit,
    onSelectDelay: (Int) -> Unit,
    onSelectThreshold: (Int) -> Unit,
    onCancelTimer: () -> Unit,
    onSetRingVolume: (Int) -> Unit,
    onSetNotificationVolume: (Int) -> Unit,
    onSetMusicVolume: (Int) -> Unit,
    onSetAlarmVolume: (Int) -> Unit,
    onOpenDndSettings: () -> Unit,
    onRequestNotificationPermission: () -> Unit,
    onOpenBatterySettings: () -> Unit,
    onOpenAutoStartSettings: () -> Unit,
    onDismissEventMessage: () -> Unit,
) {
    var showGuideSheet by remember { mutableStateOf(false) }
    val neu = LocalNeumorphicColors.current

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = neu.canvas,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { _ ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    NeuTopHeader(
                        autoRestoreEnabled = uiState.autoRestoreEnabled,
                        onOpenGuide = { showGuideSheet = true },
                    )
                }

                uiState.lastEventMessage?.let { message ->
                    item {
                        val msgAccent = if (uiState.lastEventIsError) {
                            MaterialTheme.colorScheme.tertiary
                        } else {
                            MaterialTheme.colorScheme.primary
                        }
                        NeuCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("event_message_banner"),
                            cornerRadius = 16.dp,
                            elevation = 4.dp,
                            accentGlow = msgAccent,
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 14.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                NeuStatusLed(color = msgAccent, size = 7.dp)
                                Text(
                                    text = message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f),
                                )
                                NeuCircleIconButton(
                                    onClick = onDismissEventMessage,
                                    size = 48.dp,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = stringResource(R.string.dialog_close),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    NeuMasterPowerDeck(
                        enabled = uiState.autoRestoreEnabled,
                        thresholdPercent = uiState.thresholdPercent,
                        ringerMode = uiState.volumeSnapshot.ringerMode,
                        monitorMediaEnabled = uiState.monitorMediaEnabled,
                        onToggle = onToggleAutoRestore,
                    )
                }

                if (uiState.isCountdownActive) {
                    item {
                        CountdownBanner(
                            visible = true,
                            remainingSeconds = uiState.remainingSeconds,
                            totalSeconds = uiState.totalCountdownSeconds,
                            pendingRing = uiState.pendingRingRestore,
                            pendingNotif = uiState.pendingNotifRestore,
                            pendingMusic = uiState.pendingMusicRestore,
                            pendingAlarm = uiState.pendingAlarmRestore,
                            onCancelTimer = onCancelTimer,
                        )
                    }
                }

                item {
                    VolumePanelCard(
                        snapshot = uiState.volumeSnapshot,
                        thresholdPercent = uiState.thresholdPercent,
                        monitorMediaEnabled = uiState.monitorMediaEnabled,
                        onToggleMonitorMedia = onToggleMonitorMedia,
                        onSetRingVolume = onSetRingVolume,
                        onSetNotificationVolume = onSetNotificationVolume,
                        onSetMusicVolume = onSetMusicVolume,
                        onSetAlarmVolume = onSetAlarmVolume,
                    )
                }

                item {
                    DelaySelectorCard(
                        selectedDelaySeconds = uiState.delaySeconds,
                        selectedThresholdPercent = uiState.thresholdPercent,
                        onSelectDelay = onSelectDelay,
                        onSelectThreshold = onSelectThreshold,
                    )
                }

                item {
                    PermissionsSummaryCard(
                        hasDndAccess = uiState.volumeSnapshot.hasNotificationPolicyAccess,
                        hasNotificationPermission = uiState.hasNotificationPermission,
                        isIgnoringBatteryOptimizations = uiState.isIgnoringBatteryOptimizations,
                        onOpenDndSettings = onOpenDndSettings,
                        onRequestNotificationPermission = onRequestNotificationPermission,
                        onOpenBatterySettings = onOpenBatterySettings,
                        onOpenSetupGuide = { showGuideSheet = true },
                        modifier = Modifier.padding(bottom = 10.dp),
                    )
                }
            }
        }
    }

    if (showGuideSheet) {
        SetupGuideBottomSheet(
            onOpenAutoStartSettings = onOpenAutoStartSettings,
            onDismiss = { showGuideSheet = false },
        )
    }
}

@Composable
private fun NeuTopHeader(
    autoRestoreEnabled: Boolean,
    onOpenGuide: () -> Unit,
) {
    val neu = LocalNeumorphicColors.current
    val statusColor = if (autoRestoreEnabled) {
        neu.successAccent
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .neuRaised(
                        cornerRadius = 13.dp,
                        elevation = 5.dp,
                        blurRadius = 9.dp,
                        surfaceColor = androidx.compose.ui.graphics.lerp(
                            neu.surfaceElevated,
                            MaterialTheme.colorScheme.primary,
                            0.08f,
                        ),
                        accentBorder = MaterialTheme.colorScheme.primary,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(21.dp),
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = stringResource(R.string.neu_header_subtitle),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .neuPressed(
                        cornerRadius = 14.dp,
                        depth = 2.dp,
                        blurRadius = 5.dp,
                        surfaceColor = if (autoRestoreEnabled) {
                            androidx.compose.ui.graphics.lerp(neu.surfaceRecessed, neu.successAccent, 0.12f)
                        } else {
                            neu.surfaceRecessed
                        },
                    )
                    .padding(horizontal = 10.dp, vertical = 6.dp)
                    .testTag("monitoring_status_badge"),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    NeuStatusLed(color = statusColor, size = 7.dp)
                    Text(
                        text = if (autoRestoreEnabled) {
                            stringResource(R.string.status_monitoring_active)
                        } else {
                            stringResource(R.string.status_monitoring_paused)
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = statusColor,
                    )
                }
            }

            NeuCircleIconButton(
                onClick = onOpenGuide,
                size = 48.dp,
                tintGlow = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.testTag("setup_guide_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                    contentDescription = stringResource(R.string.setup_guide_title),
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NeuMasterPowerDeck(
    enabled: Boolean,
    thresholdPercent: Int,
    ringerMode: Int,
    monitorMediaEnabled: Boolean,
    onToggle: (Boolean) -> Unit,
) {
    val neu = LocalNeumorphicColors.current
    val primaryColor = MaterialTheme.colorScheme.primary
    val activeGlow = if (enabled) neu.successAccent else null
    val ringerLabel = when (ringerMode) {
        AudioManager.RINGER_MODE_SILENT -> stringResource(R.string.ringer_mode_silent)
        AudioManager.RINGER_MODE_VIBRATE -> stringResource(R.string.ringer_mode_vibrate)
        else -> stringResource(R.string.ringer_mode_normal)
    }
    val channelCount = if (monitorMediaEnabled) 4 else 3

    NeuCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("master_toggle_card"),
        cornerRadius = 22.dp,
        elevation = 6.dp,
        accentGlow = activeGlow,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            val interactionSource = remember { MutableInteractionSource() }
            val isPressed by interactionSource.collectIsPressedAsState()
            val padColor = if (enabled) {
                androidx.compose.ui.graphics.lerp(neu.surfaceElevated, neu.successAccent, 0.14f)
            } else {
                neu.surfaceRecessed
            }
            val iconColor = if (enabled) neu.successAccent else MaterialTheme.colorScheme.onSurfaceVariant

            Box(
                modifier = Modifier
                    .size(72.dp)
                    .neuPressed(
                        cornerRadius = 36.dp,
                        depth = 4.dp,
                        blurRadius = 7.dp,
                    )
                    .padding(6.dp),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .then(
                            if (enabled && !isPressed) {
                                Modifier.neuRaised(
                                    cornerRadius = 29.dp,
                                    elevation = 4.dp,
                                    blurRadius = 7.dp,
                                    surfaceColor = padColor,
                                    accentBorder = neu.successAccent,
                                )
                            } else {
                                Modifier.neuPressed(
                                    cornerRadius = 29.dp,
                                    depth = 3.dp,
                                    blurRadius = 5.dp,
                                    surfaceColor = padColor,
                                )
                            },
                        )
                        .clip(CircleShape)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = ripple(color = neu.successAccent),
                            role = Role.Switch,
                            onClick = { onToggle(!enabled) },
                        )
                        .testTag("auto_restore_switch"),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Icon(
                            imageVector = if (enabled) Icons.Rounded.Shield else Icons.Rounded.PowerSettingsNew,
                            contentDescription = stringResource(R.string.auto_restore_title),
                            tint = iconColor,
                            modifier = Modifier.size(22.dp),
                        )
                        NeuStatusLed(
                            color = if (enabled) {
                                neu.successAccent
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                            },
                            size = 6.dp,
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = stringResource(R.string.auto_restore_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = when {
                        !enabled -> stringResource(R.string.idle_banner_disabled)
                        thresholdPercent == 0 -> stringResource(R.string.idle_banner_active_zero)
                        else -> stringResource(R.string.idle_banner_active, thresholdPercent)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    NeuTelemetryPill(
                        text = if (thresholdPercent == 0) {
                            stringResource(R.string.neu_threshold_zero_pill)
                        } else {
                            stringResource(R.string.neu_threshold_pill, thresholdPercent)
                        },
                        accentColor = neu.thresholdAccent,
                        highlighted = enabled,
                    )
                    NeuTelemetryPill(
                        text = stringResource(R.string.neu_channels_pill, channelCount),
                        accentColor = primaryColor,
                        highlighted = enabled,
                    )
                    NeuTelemetryPill(
                        text = ringerLabel,
                        accentColor = if (ringerMode == AudioManager.RINGER_MODE_NORMAL) {
                            neu.successAccent
                        } else {
                            MaterialTheme.colorScheme.tertiary
                        },
                        highlighted = true,
                    )
                }
            }
        }
    }
}

@Composable
private fun NeuTelemetryPill(
    text: String,
    accentColor: Color,
    highlighted: Boolean,
) {
    val neu = LocalNeumorphicColors.current
    val textColor = if (highlighted) accentColor else MaterialTheme.colorScheme.onSurfaceVariant
    val bg = if (highlighted) {
        androidx.compose.ui.graphics.lerp(neu.surfaceRecessed, accentColor, 0.10f)
    } else {
        neu.surfaceRecessed
    }

    Box(
        modifier = Modifier
            .neuPressed(
                cornerRadius = 9.dp,
                depth = 2.dp,
                blurRadius = 4.dp,
                surfaceColor = bg,
            )
            .padding(horizontal = 8.dp, vertical = 3.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = textColor,
        )
    }
}
