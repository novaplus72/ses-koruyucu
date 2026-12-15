package com.example.ui

import android.media.AudioManager
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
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
import com.example.ui.components.NeuStaggeredEntrance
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
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                // Neumorphic Donanım Başlığı
                item {
                    NeuStaggeredEntrance(index = 0) {
                        NeuTopHeader(
                            autoRestoreEnabled = uiState.autoRestoreEnabled,
                            onOpenGuide = { showGuideSheet = true },
                        )
                    }
                }

                // Olay Mesajı Bandı
                item {
                    AnimatedVisibility(
                        visible = uiState.lastEventMessage != null,
                        enter = fadeIn(tween(240)) + expandVertically(spring()),
                        exit = fadeOut(tween(180)) + shrinkVertically(spring()),
                    ) {
                        uiState.lastEventMessage?.let { message ->
                            val msgAccent = if (uiState.lastEventIsError) {
                                MaterialTheme.colorScheme.tertiary
                            } else {
                                MaterialTheme.colorScheme.primary
                            }
                            NeuCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("event_message_banner"),
                                cornerRadius = 18.dp,
                                elevation = 5.dp,
                                accentGlow = msgAccent,
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    NeuStatusLed(color = msgAccent, pulsing = true)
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
                }

                // 3B Neumorphic Güç Kalkanı Konsolu (Hero)
                item {
                    NeuStaggeredEntrance(index = 1) {
                        NeuMasterPowerDeck(
                            enabled = uiState.autoRestoreEnabled,
                            ringerMode = uiState.volumeSnapshot.ringerMode,
                            monitorMediaEnabled = uiState.monitorMediaEnabled,
                            onToggle = onToggleAutoRestore,
                        )
                    }
                }

                // Canlı Geri Sayım Kronometresi (Aktifken görünür)
                item {
                    CountdownBanner(
                        visible = uiState.isCountdownActive,
                        remainingSeconds = uiState.remainingSeconds,
                        totalSeconds = uiState.totalCountdownSeconds,
                        pendingRing = uiState.pendingRingRestore,
                        pendingNotif = uiState.pendingNotifRestore,
                        pendingMusic = uiState.pendingMusicRestore,
                        pendingAlarm = uiState.pendingAlarmRestore,
                        onCancelTimer = onCancelTimer,
                    )
                }

                // Neumorphic 4 Kanallı Ses Mikseri
                item {
                    NeuStaggeredEntrance(index = 2) {
                        VolumePanelCard(
                            snapshot = uiState.volumeSnapshot,
                            monitorMediaEnabled = uiState.monitorMediaEnabled,
                            onToggleMonitorMedia = onToggleMonitorMedia,
                            onSetRingVolume = onSetRingVolume,
                            onSetNotificationVolume = onSetNotificationVolume,
                            onSetMusicVolume = onSetMusicVolume,
                            onSetAlarmVolume = onSetAlarmVolume,
                        )
                    }
                }

                // Neumorphic Basmalı Süre Seçici
                item {
                    NeuStaggeredEntrance(index = 3) {
                        DelaySelectorCard(
                            selectedDelaySeconds = uiState.delaySeconds,
                            onSelectDelay = onSelectDelay,
                        )
                    }
                }

                // Neumorphic İzinler ve Rehber Konsolu
                item {
                    NeuStaggeredEntrance(index = 4) {
                        PermissionsSummaryCard(
                            hasDndAccess = uiState.volumeSnapshot.hasNotificationPolicyAccess,
                            hasNotificationPermission = uiState.hasNotificationPermission,
                            isIgnoringBatteryOptimizations = uiState.isIgnoringBatteryOptimizations,
                            onOpenDndSettings = onOpenDndSettings,
                            onRequestNotificationPermission = onRequestNotificationPermission,
                            onOpenBatterySettings = onOpenBatterySettings,
                            onOpenSetupGuide = { showGuideSheet = true },
                            modifier = Modifier.padding(bottom = 14.dp),
                        )
                    }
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
    val statusColor by animateColorAsState(
        targetValue = if (autoRestoreEnabled) neu.successAccent else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = tween(durationMillis = 300),
        label = "header_status_color",
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .neuRaised(
                        cornerRadius = 15.dp,
                        elevation = 5.dp,
                        blurRadius = 10.dp,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(23.dp),
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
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
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .neuPressed(
                        cornerRadius = 16.dp,
                        depth = 3.dp,
                        blurRadius = 6.dp,
                    )
                    .padding(horizontal = 12.dp, vertical = 7.dp)
                    .testTag("monitoring_status_badge"),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    NeuStatusLed(
                        color = statusColor,
                        pulsing = autoRestoreEnabled,
                    )
                    AnimatedContent(
                        targetState = autoRestoreEnabled,
                        transitionSpec = {
                            (fadeIn(tween(200)) + slideInVertically { it / 2 }) togetherWith
                                (fadeOut(tween(150)) + slideOutVertically { -it / 2 })
                        },
                        label = "header_status_text",
                    ) { active ->
                        Text(
                            text = if (active) {
                                stringResource(R.string.status_monitoring_active)
                            } else {
                                stringResource(R.string.status_monitoring_paused)
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = statusColor,
                        )
                    }
                }
            }

            NeuCircleIconButton(
                onClick = onOpenGuide,
                size = 48.dp,
                modifier = Modifier.testTag("setup_guide_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                    contentDescription = stringResource(R.string.setup_guide_title),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(21.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NeuMasterPowerDeck(
    enabled: Boolean,
    ringerMode: Int,
    monitorMediaEnabled: Boolean,
    onToggle: (Boolean) -> Unit,
) {
    val neu = LocalNeumorphicColors.current
    val primaryColor = MaterialTheme.colorScheme.primary
    val activeGlow = if (enabled) primaryColor else null
    val ringerLabel = when (ringerMode) {
        AudioManager.RINGER_MODE_SILENT -> stringResource(R.string.ringer_mode_silent)
        AudioManager.RINGER_MODE_VIBRATE -> stringResource(R.string.ringer_mode_vibrate)
        else -> stringResource(R.string.ringer_mode_normal)
    }
    val channelCount = if (monitorMediaEnabled) 4 else 3

    val infiniteTransition = rememberInfiniteTransition(label = "power_halo")
    val haloRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "halo_rotation",
    )
    val acousticPulse by infiniteTransition.animateFloat(
        initialValue = 0.78f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "acoustic_pulse",
    )

    NeuCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("master_toggle_card"),
        cornerRadius = 28.dp,
        elevation = 8.dp,
        accentGlow = activeGlow,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            val interactionSource = remember { MutableInteractionSource() }
            val isPressed by interactionSource.collectIsPressedAsState()
            val dialScale by animateFloatAsState(
                targetValue = if (isPressed) 0.92f else 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium,
                ),
                label = "power_dial_scale",
            )
            val padColor by animateColorAsState(
                targetValue = if (enabled) {
                    androidx.compose.ui.graphics.lerp(neu.canvas, primaryColor, 0.14f)
                } else {
                    neu.surfaceRecessed
                },
                animationSpec = tween(durationMillis = 300),
                label = "power_pad_color",
            )
            val iconColor by animateColorAsState(
                targetValue = if (enabled) primaryColor else MaterialTheme.colorScheme.onSurfaceVariant,
                animationSpec = tween(durationMillis = 250),
                label = "power_icon_color",
            )

            Box(
                modifier = Modifier
                    .size(96.dp)
                    .neuPressed(
                        cornerRadius = 48.dp,
                        depth = 5.dp,
                        blurRadius = 10.dp,
                    )
                    .padding(7.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (enabled) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        // Yumuşak nefes alan dış akustik halka
                        drawCircle(
                            color = primaryColor.copy(alpha = 0.16f),
                            radius = (size.minDimension / 2f) * acousticPulse.coerceAtMost(1.0f),
                            style = Stroke(width = 6.dp.toPx()),
                        )
                        // Dönen ışıltılı tarama halkası
                        rotate(degrees = haloRotation) {
                            drawCircle(
                                brush = Brush.sweepGradient(
                                    colors = listOf(
                                        primaryColor.copy(alpha = 0.15f),
                                        primaryColor,
                                        neu.successAccent,
                                        primaryColor.copy(alpha = 0.15f),
                                    ),
                                ),
                                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .graphicsLayer {
                            scaleX = dialScale
                            scaleY = dialScale
                        }
                        .then(
                            if (enabled && !isPressed) {
                                Modifier.neuRaised(
                                    cornerRadius = 34.dp,
                                    elevation = 5.dp,
                                    blurRadius = 9.dp,
                                    surfaceColor = padColor,
                                )
                            } else {
                                Modifier.neuPressed(
                                    cornerRadius = 34.dp,
                                    depth = 3.dp,
                                    blurRadius = 6.dp,
                                    surfaceColor = padColor,
                                )
                            },
                        )
                        .clip(CircleShape)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = ripple(color = primaryColor),
                            role = Role.Switch,
                            onClick = { onToggle(!enabled) },
                        )
                        .testTag("auto_restore_switch"),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        AnimatedContent(
                            targetState = enabled,
                            transitionSpec = {
                                (scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)) + fadeIn()) togetherWith
                                    (scaleOut() + fadeOut())
                            },
                            label = "power_icon_anim",
                        ) { active ->
                            Icon(
                                imageVector = if (active) Icons.Rounded.Shield else Icons.Rounded.PowerSettingsNew,
                                contentDescription = stringResource(R.string.auto_restore_title),
                                tint = iconColor,
                                modifier = Modifier.size(26.dp),
                            )
                        }
                        NeuStatusLed(
                            color = if (enabled) {
                                neu.successAccent
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                            },
                            size = 7.dp,
                            pulsing = enabled,
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = stringResource(R.string.auto_restore_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                AnimatedContent(
                    targetState = enabled,
                    transitionSpec = {
                        fadeIn(tween(220)) togetherWith fadeOut(tween(180))
                    },
                    label = "power_desc_anim",
                ) { active ->
                    Text(
                        text = if (active) {
                            stringResource(R.string.idle_banner_active)
                        } else {
                            stringResource(R.string.idle_banner_disabled)
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    NeuTelemetryPill(
                        text = stringResource(R.string.neu_threshold_pill),
                        highlighted = enabled,
                    )
                    NeuTelemetryPill(
                        text = stringResource(R.string.neu_channels_pill, channelCount),
                        highlighted = enabled,
                    )
                    NeuTelemetryPill(
                        text = ringerLabel,
                        highlighted = ringerMode == AudioManager.RINGER_MODE_NORMAL,
                    )
                }
            }
        }
    }
}

@Composable
private fun NeuTelemetryPill(
    text: String,
    highlighted: Boolean,
) {
    val textColor by animateColorAsState(
        targetValue = if (highlighted) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = tween(durationMillis = 250),
        label = "telemetry_pill_color",
    )

    Box(
        modifier = Modifier
            .neuPressed(
                cornerRadius = 10.dp,
                depth = 2.dp,
                blurRadius = 4.dp,
            )
            .padding(horizontal = 9.dp, vertical = 4.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = textColor,
        )
    }
}
