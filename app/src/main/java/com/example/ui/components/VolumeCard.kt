package com.example.ui.components

import android.media.AudioManager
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.audio.VolumeSnapshot
import com.example.ui.theme.LocalNeumorphicColors
import kotlin.math.roundToInt

@Composable
fun VolumePanelCard(
    snapshot: VolumeSnapshot,
    thresholdPercent: Int,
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
    val ringerColor = if (ringerNormal) neu.successAccent else MaterialTheme.colorScheme.tertiary

    NeuCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("volume_panel_card"),
        cornerRadius = 22.dp,
        elevation = 6.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(R.string.volume_section_title),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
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
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        NeuStatusLed(color = ringerColor, size = 6.dp)
                        Text(
                            text = stringResource(R.string.ringer_mode_label, ringerLabel),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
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
                thresholdPercent = thresholdPercent,
                channelAccent = neu.ringAccent,
                icon = Icons.Rounded.RingVolume,
                testTagPrefix = "ring_volume",
                onVolumeChange = onSetRingVolume,
            )

            NeuVolumeChannelBay(
                title = stringResource(R.string.notification_volume_label),
                currentVolume = snapshot.notificationVolume,
                maxVolume = snapshot.notificationMaxVolume,
                percent = snapshot.notificationPercent,
                thresholdPercent = thresholdPercent,
                channelAccent = neu.notificationAccent,
                icon = Icons.Rounded.NotificationsActive,
                testTagPrefix = "notification_volume",
                onVolumeChange = onSetNotificationVolume,
            )

            NeuVolumeChannelBay(
                title = stringResource(R.string.alarm_volume_label),
                currentVolume = snapshot.alarmVolume,
                maxVolume = snapshot.alarmMaxVolume,
                percent = snapshot.alarmPercent,
                thresholdPercent = thresholdPercent,
                channelAccent = neu.alarmAccent,
                icon = Icons.Rounded.Alarm,
                testTagPrefix = "alarm_volume",
                onVolumeChange = onSetAlarmVolume,
            )

            NeuVolumeChannelBay(
                title = stringResource(R.string.music_volume_label),
                currentVolume = snapshot.musicVolume,
                maxVolume = snapshot.musicMaxVolume,
                percent = snapshot.musicPercent,
                thresholdPercent = thresholdPercent,
                channelAccent = neu.mediaAccent,
                icon = Icons.Rounded.MusicNote,
                testTagPrefix = "music_volume",
                highlightBelowThreshold = monitorMediaEnabled,
                onVolumeChange = onSetMusicVolume,
                headerExtra = {
                    val mediaInteraction = remember { MutableInteractionSource() }
                    val mediaPressed by mediaInteraction.collectIsPressedAsState()
                    val toggleModifier = if (monitorMediaEnabled || mediaPressed) {
                        Modifier.neuPressed(
                            cornerRadius = 10.dp,
                            depth = 2.dp,
                            blurRadius = 4.dp,
                            surfaceColor = if (monitorMediaEnabled) {
                                androidx.compose.ui.graphics.lerp(neu.surfaceRecessed, neu.mediaAccent, 0.14f)
                            } else {
                                neu.surfaceRecessed
                            },
                        )
                    } else {
                        Modifier.neuRaised(
                            cornerRadius = 10.dp,
                            elevation = 3.dp,
                            blurRadius = 5.dp,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .then(toggleModifier)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(
                                interactionSource = mediaInteraction,
                                indication = ripple(color = neu.mediaAccent),
                                onClick = { onToggleMonitorMedia(!monitorMediaEnabled) },
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                            .testTag("monitor_media_toggle"),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            if (monitorMediaEnabled) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = neu.mediaAccent,
                                    modifier = Modifier.size(12.dp),
                                )
                            }
                            Text(
                                text = stringResource(R.string.media_monitor_toggle),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = if (monitorMediaEnabled) {
                                    neu.mediaAccent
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
    thresholdPercent: Int,
    channelAccent: Color,
    icon: ImageVector,
    testTagPrefix: String,
    highlightBelowThreshold: Boolean = true,
    onVolumeChange: (Int) -> Unit,
    headerExtra: (@Composable () -> Unit)? = null,
) {
    val neu = LocalNeumorphicColors.current
    val isZero = currentVolume <= 0
    val isBelowThreshold = isZero ||
        (highlightBelowThreshold && thresholdPercent > 0 && percent < thresholdPercent)
    val accentColor = if (isBelowThreshold) {
        MaterialTheme.colorScheme.tertiary
    } else {
        channelAccent
    }

    var isDragging by remember { mutableStateOf(false) }
    var dragValue by remember(currentVolume) {
        mutableFloatStateOf(currentVolume.toFloat())
    }
    val displayedSliderValue = if (isDragging) dragValue else currentVolume.toFloat()
    val fraction = (displayedSliderValue / maxVolume.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .neuPressed(
                cornerRadius = 15.dp,
                depth = 3.dp,
                blurRadius = 6.dp,
                surfaceColor = androidx.compose.ui.graphics.lerp(neu.surfaceRecessed, channelAccent, 0.04f),
            )
            .padding(horizontal = 10.dp, vertical = 8.dp)
            .testTag("${testTagPrefix}_card"),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .neuRaised(
                                cornerRadius = 9.dp,
                                elevation = 3.dp,
                                blurRadius = 5.dp,
                                surfaceColor = androidx.compose.ui.graphics.lerp(
                                    neu.surfaceElevated,
                                    accentColor,
                                    0.12f,
                                ),
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (isZero) Icons.AutoMirrored.Rounded.VolumeOff else icon,
                            contentDescription = title,
                            tint = accentColor,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    if (isBelowThreshold) {
                        NeuStatusLed(color = accentColor, size = 6.dp)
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
                                cornerRadius = 8.dp,
                                elevation = 2.dp,
                                blurRadius = 4.dp,
                                surfaceColor = androidx.compose.ui.graphics.lerp(
                                    neu.surfaceElevated,
                                    accentColor,
                                    0.14f,
                                ),
                            )
                            .padding(horizontal = 7.dp, vertical = 3.dp),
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
                horizontalArrangement = Arrangement.spacedBy(8.dp),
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
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.size(17.dp),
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
                                .size(22.dp)
                                .neuRaised(
                                    cornerRadius = 11.dp,
                                    elevation = 4.dp,
                                    blurRadius = 6.dp,
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(accentColor),
                            )
                        }
                    },
                    track = { _ ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(12.dp)
                                .neuPressed(
                                    cornerRadius = 6.dp,
                                    depth = 2.dp,
                                    blurRadius = 4.dp,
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
                                val fillWidth = (size.width * fraction)
                                    .coerceAtLeast(if (fraction > 0f) trackHeight else 0f)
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
                                if (highlightBelowThreshold && thresholdPercent > 0) {
                                    val markerX = size.width * (thresholdPercent / 100f)
                                    drawLine(
                                        color = neu.surfaceElevated.copy(alpha = 0.85f),
                                        start = Offset(markerX, 0.5.dp.toPx()),
                                        end = Offset(markerX, size.height - 0.5.dp.toPx()),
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
                    tintGlow = if (currentVolume < maxVolume) channelAccent else null,
                    modifier = Modifier.testTag("${testTagPrefix}_max_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = stringResource(R.string.volume_set_max),
                        tint = if (currentVolume < maxVolume) {
                            channelAccent
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
                        },
                        modifier = Modifier.size(17.dp),
                    )
                }
            }
        }
    }
}
