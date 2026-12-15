package com.example.ui.components

import android.media.AudioManager
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.RingVolume
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.audio.AudioController
import com.example.audio.VolumeSnapshot
import com.example.ui.theme.LocalNeumorphicColors
import kotlin.math.roundToInt

@Composable
fun VolumePanelCard(
    snapshot: VolumeSnapshot,
    monitorMediaEnabled: Boolean,
    onToggleMonitorMedia: (Boolean) -> Unit,
    onSetRingVolume: (Int) -> Unit,
    onSetNotificationVolume: (Int) -> Unit,
    onSetMusicVolume: (Int) -> Unit,
    onSetAlarmVolume: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val neu = LocalNeumorphicColors.current
    val ringerLabel = when (snapshot.ringerMode) {
        AudioManager.RINGER_MODE_SILENT -> stringResource(R.string.ringer_mode_silent)
        AudioManager.RINGER_MODE_VIBRATE -> stringResource(R.string.ringer_mode_vibrate)
        else -> stringResource(R.string.ringer_mode_normal)
    }
    val ringerNormal = snapshot.ringerMode == AudioManager.RINGER_MODE_NORMAL
    val ringerColor by animateColorAsState(
        targetValue = if (ringerNormal) neu.successAccent else MaterialTheme.colorScheme.tertiary,
        animationSpec = tween(250),
        label = "ringer_badge_color",
    )

    NeuCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("volume_panel_card"),
        cornerRadius = 26.dp,
        elevation = 8.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(R.string.volume_section_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                Box(
                    modifier = Modifier
                        .neuPressed(
                            cornerRadius = 12.dp,
                            depth = 3.dp,
                            blurRadius = 6.dp,
                        )
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        NeuStatusLed(
                            color = ringerColor,
                            size = 7.dp,
                            pulsing = !ringerNormal,
                        )
                        Text(
                            text = stringResource(R.string.ringer_mode_label, ringerLabel),
                            style = MaterialTheme.typography.labelSmall,
                            color = ringerColor,
                        )
                    }
                }
            }

            NeuVolumeChannelBay(
                title = stringResource(R.string.ring_volume_label),
                currentVolume = snapshot.ringVolume,
                maxVolume = snapshot.ringMaxVolume,
                percent = snapshot.ringPercent,
                icon = Icons.Rounded.RingVolume,
                testTagPrefix = "ring_volume",
                onVolumeChange = onSetRingVolume,
            )

            NeuVolumeChannelBay(
                title = stringResource(R.string.notification_volume_label),
                currentVolume = snapshot.notificationVolume,
                maxVolume = snapshot.notificationMaxVolume,
                percent = snapshot.notificationPercent,
                icon = Icons.Rounded.NotificationsActive,
                testTagPrefix = "notification_volume",
                onVolumeChange = onSetNotificationVolume,
            )

            NeuVolumeChannelBay(
                title = stringResource(R.string.alarm_volume_label),
                currentVolume = snapshot.alarmVolume,
                maxVolume = snapshot.alarmMaxVolume,
                percent = snapshot.alarmPercent,
                icon = Icons.Rounded.Alarm,
                testTagPrefix = "alarm_volume",
                onVolumeChange = onSetAlarmVolume,
            )

            NeuVolumeChannelBay(
                title = stringResource(R.string.music_volume_label),
                currentVolume = snapshot.musicVolume,
                maxVolume = snapshot.musicMaxVolume,
                percent = snapshot.musicPercent,
                icon = Icons.Rounded.MusicNote,
                testTagPrefix = "music_volume",
                highlightBelowThreshold = monitorMediaEnabled,
                onVolumeChange = onSetMusicVolume,
                headerExtra = {
                    val mediaInteraction = remember { MutableInteractionSource() }
                    val mediaPressed by mediaInteraction.collectIsPressedAsState()
                    val mediaScale by animateFloatAsState(
                        targetValue = if (mediaPressed) 0.92f else 1f,
                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                        label = "media_toggle_scale",
                    )
                    val toggleModifier = if (monitorMediaEnabled || mediaPressed) {
                        Modifier.neuPressed(
                            cornerRadius = 11.dp,
                            depth = 3.dp,
                            blurRadius = 5.dp,
                        )
                    } else {
                        Modifier.neuRaised(
                            cornerRadius = 11.dp,
                            elevation = 3.dp,
                            blurRadius = 6.dp,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .graphicsLayer {
                                scaleX = mediaScale
                                scaleY = mediaScale
                            }
                            .then(toggleModifier)
                            .clip(RoundedCornerShape(11.dp))
                            .clickable(
                                interactionSource = mediaInteraction,
                                indication = ripple(color = MaterialTheme.colorScheme.primary),
                                onClick = { onToggleMonitorMedia(!monitorMediaEnabled) },
                            )
                            .padding(horizontal = 9.dp, vertical = 5.dp)
                            .testTag("monitor_media_toggle"),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            if (monitorMediaEnabled) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(12.dp),
                                )
                            }
                            Text(
                                text = stringResource(R.string.media_monitor_toggle),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (monitorMediaEnabled) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                            )
                        }
                    }
                },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NeuVolumeChannelBay(
    title: String,
    currentVolume: Int,
    maxVolume: Int,
    percent: Int,
    icon: ImageVector,
    testTagPrefix: String,
    highlightBelowThreshold: Boolean = true,
    onVolumeChange: (Int) -> Unit,
    headerExtra: (@Composable () -> Unit)? = null,
) {
    val neu = LocalNeumorphicColors.current
    val isZero = currentVolume <= 0
    val isBelowThreshold = isZero ||
        (highlightBelowThreshold && percent < AudioController.TRIGGER_THRESHOLD_PERCENT)
    val accentColor by animateColorAsState(
        targetValue = if (isBelowThreshold) {
            MaterialTheme.colorScheme.tertiary
        } else {
            MaterialTheme.colorScheme.primary
        },
        animationSpec = tween(durationMillis = 280),
        label = "${testTagPrefix}_accent",
    )

    var isDragging by remember { mutableStateOf(false) }
    var dragValue by remember(currentVolume) {
        mutableFloatStateOf(currentVolume.toFloat())
    }
    val displayedSliderValue = if (isDragging) dragValue else currentVolume.toFloat()
    val rawFraction = (displayedSliderValue / maxVolume.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
    val animatedFraction by animateFloatAsState(
        targetValue = rawFraction,
        animationSpec = if (isDragging) {
            spring(stiffness = Spring.StiffnessHigh)
        } else {
            spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow)
        },
        label = "${testTagPrefix}_fill_fraction",
    )
    val thumbScale by animateFloatAsState(
        targetValue = if (isDragging) 1.18f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "${testTagPrefix}_thumb_scale",
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .neuPressed(
                cornerRadius = 18.dp,
                depth = 4.dp,
                blurRadius = 8.dp,
            )
            .padding(horizontal = 12.dp, vertical = 11.dp)
            .testTag("${testTagPrefix}_card"),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(9.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .neuRaised(
                                cornerRadius = 11.dp,
                                elevation = 3.dp,
                                blurRadius = 6.dp,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        AnimatedContent(
                            targetState = isZero,
                            transitionSpec = {
                                (scaleIn(spring()) + fadeIn()) togetherWith (scaleOut() + fadeOut())
                            },
                            label = "${testTagPrefix}_icon",
                        ) { muted ->
                            Icon(
                                imageVector = if (muted) Icons.AutoMirrored.Rounded.VolumeOff else icon,
                                contentDescription = title,
                                tint = accentColor,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    if (isBelowThreshold) {
                        NeuStatusLed(
                            color = accentColor,
                            size = 7.dp,
                            pulsing = true,
                        )
                    }
                    if (headerExtra != null) {
                        headerExtra()
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = stringResource(R.string.volume_steps_format, currentVolume, maxVolume),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.testTag("${testTagPrefix}_steps_text"),
                    )
                    Box(
                        modifier = Modifier
                            .neuRaised(
                                cornerRadius = 9.dp,
                                elevation = 2.dp,
                                blurRadius = 5.dp,
                                surfaceColor = androidx.compose.ui.graphics.lerp(neu.canvas, accentColor, 0.12f),
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                    ) {
                        Text(
                            text = if (isZero) {
                                stringResource(R.string.volume_zero_badge)
                            } else {
                                stringResource(R.string.volume_percent_format, percent)
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = accentColor,
                            modifier = Modifier.testTag("${testTagPrefix}_percent_text"),
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                NeuCircleIconButton(
                    onClick = { onVolumeChange(0) },
                    enabled = !isZero,
                    size = 48.dp,
                    modifier = Modifier.testTag("${testTagPrefix}_mute_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeOff,
                        contentDescription = stringResource(R.string.volume_set_zero),
                        tint = if (isZero) {
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.size(18.dp),
                    )
                }

                Slider(
                    value = displayedSliderValue,
                    onValueChange = { value ->
                        isDragging = true
                        dragValue = value
                        onVolumeChange(value.roundToInt())
                    },
                    onValueChangeFinished = {
                        isDragging = false
                        onVolumeChange(dragValue.roundToInt())
                    },
                    valueRange = 0f..maxVolume.coerceAtLeast(1).toFloat(),
                    steps = (maxVolume - 1).coerceAtLeast(0),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("${testTagPrefix}_slider"),
                    thumb = {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .graphicsLayer {
                                    scaleX = thumbScale
                                    scaleY = thumbScale
                                }
                                .neuRaised(
                                    cornerRadius = 12.dp,
                                    elevation = 4.dp,
                                    blurRadius = 7.dp,
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(accentColor),
                            )
                        }
                    },
                    track = { _ ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(14.dp)
                                .neuPressed(
                                    cornerRadius = 7.dp,
                                    depth = 3.dp,
                                    blurRadius = 5.dp,
                                )
                                .padding(2.dp),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            Canvas(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .fillMaxHeight(),
                            ) {
                                val trackHeight = size.height
                                val fillWidth = (size.width * animatedFraction)
                                    .coerceAtLeast(if (animatedFraction > 0f) trackHeight else 0f)
                                if (fillWidth > 0f) {
                                    drawLine(
                                        brush = Brush.horizontalGradient(
                                            colors = listOf(accentColor.copy(alpha = 0.72f), accentColor),
                                        ),
                                        start = Offset(trackHeight / 2f, size.height / 2f),
                                        end = Offset(
                                            (fillWidth - trackHeight / 2f).coerceAtLeast(trackHeight / 2f),
                                            size.height / 2f,
                                        ),
                                        strokeWidth = trackHeight,
                                        cap = StrokeCap.Round,
                                    )
                                }
                                // %85 eşik işaretçisi
                                if (highlightBelowThreshold) {
                                    val markerX = size.width * (AudioController.TRIGGER_THRESHOLD_PERCENT / 100f)
                                    drawLine(
                                        color = Color.White.copy(alpha = 0.58f),
                                        start = Offset(markerX, 1.dp.toPx()),
                                        end = Offset(markerX, size.height - 1.dp.toPx()),
                                        strokeWidth = 1.5.dp.toPx(),
                                        cap = StrokeCap.Round,
                                    )
                                }
                            }
                        }
                    },
                )

                NeuCircleIconButton(
                    onClick = { onVolumeChange(maxVolume) },
                    enabled = currentVolume < maxVolume,
                    size = 48.dp,
                    tintGlow = if (currentVolume < maxVolume) MaterialTheme.colorScheme.primary else null,
                    modifier = Modifier.testTag("${testTagPrefix}_max_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = stringResource(R.string.volume_set_max),
                        tint = if (currentVolume < maxVolume) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                        },
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}
