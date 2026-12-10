package com.example.ui.components

import android.media.AudioManager
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.RingVolume
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.audio.VolumeSnapshot
import kotlin.math.roundToInt

@Composable
fun VolumePanelCard(
    snapshot: VolumeSnapshot,
    monitorMediaEnabled: Boolean,
    onToggleMonitorMedia: (Boolean) -> Unit,
    onSetRingVolume: (Int) -> Unit,
    onSetNotificationVolume: (Int) -> Unit,
    onSetMusicVolume: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val ringerLabel = when (snapshot.ringerMode) {
        AudioManager.RINGER_MODE_SILENT -> stringResource(R.string.ringer_mode_silent)
        AudioManager.RINGER_MODE_VIBRATE -> stringResource(R.string.ringer_mode_vibrate)
        else -> stringResource(R.string.ringer_mode_normal)
    }

    val ringerBadgeBg = if (snapshot.ringerMode == AudioManager.RINGER_MODE_NORMAL) {
        MaterialTheme.colorScheme.secondaryContainer
    } else {
        MaterialTheme.colorScheme.tertiaryContainer
    }
    val ringerBadgeFg = if (snapshot.ringerMode == AudioManager.RINGER_MODE_NORMAL) {
        MaterialTheme.colorScheme.onSecondaryContainer
    } else {
        MaterialTheme.colorScheme.onTertiaryContainer
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("volume_panel_card"),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(R.string.volume_section_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = ringerBadgeBg,
                ) {
                    Text(
                        text = stringResource(R.string.ringer_mode_label, ringerLabel),
                        style = MaterialTheme.typography.labelSmall,
                        color = ringerBadgeFg,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }

            VolumeStreamRow(
                title = stringResource(R.string.ring_volume_label),
                currentVolume = snapshot.ringVolume,
                maxVolume = snapshot.ringMaxVolume,
                percent = snapshot.ringPercent,
                icon = Icons.Rounded.RingVolume,
                testTagPrefix = "ring_volume",
                onVolumeChange = onSetRingVolume,
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f))

            VolumeStreamRow(
                title = stringResource(R.string.notification_volume_label),
                currentVolume = snapshot.notificationVolume,
                maxVolume = snapshot.notificationMaxVolume,
                percent = snapshot.notificationPercent,
                icon = Icons.Rounded.NotificationsActive,
                testTagPrefix = "notification_volume",
                onVolumeChange = onSetNotificationVolume,
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f))

            VolumeStreamRow(
                title = stringResource(R.string.music_volume_label),
                currentVolume = snapshot.musicVolume,
                maxVolume = snapshot.musicMaxVolume,
                percent = snapshot.musicPercent,
                icon = Icons.Rounded.MusicNote,
                testTagPrefix = "music_volume",
                onVolumeChange = onSetMusicVolume,
                headerExtra = {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (monitorMediaEnabled) {
                            MaterialTheme.colorScheme.secondaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        },
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onToggleMonitorMedia(!monitorMediaEnabled) }
                            .testTag("monitor_media_toggle"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            if (monitorMediaEnabled) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.size(12.dp),
                                )
                            }
                            Text(
                                text = stringResource(R.string.media_monitor_toggle),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (monitorMediaEnabled) {
                                    MaterialTheme.colorScheme.onSecondaryContainer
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

@Composable
private fun VolumeStreamRow(
    title: String,
    currentVolume: Int,
    maxVolume: Int,
    percent: Int,
    icon: ImageVector,
    testTagPrefix: String,
    onVolumeChange: (Int) -> Unit,
    headerExtra: (@Composable () -> Unit)? = null,
) {
    val isZero = currentVolume <= 0
    val accentColor by animateColorAsState(
        targetValue = if (isZero) {
            MaterialTheme.colorScheme.tertiary
        } else {
            MaterialTheme.colorScheme.primary
        },
        label = "${testTagPrefix}_accent",
    )

    var isDragging by remember { mutableStateOf(false) }
    var dragValue by remember(currentVolume) {
        mutableFloatStateOf(currentVolume.toFloat())
    }
    val displayedSliderValue = if (isDragging) dragValue else currentVolume.toFloat()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("${testTagPrefix}_card"),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(9.dp),
                    color = accentColor.copy(alpha = 0.13f),
                    modifier = Modifier.size(28.dp),
                ) {
                    Icon(
                        imageVector = if (isZero) Icons.AutoMirrored.Rounded.VolumeOff else icon,
                        contentDescription = title,
                        tint = accentColor,
                        modifier = Modifier.padding(5.dp),
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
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
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isZero) {
                        MaterialTheme.colorScheme.tertiaryContainer
                    } else {
                        MaterialTheme.colorScheme.primaryContainer
                    },
                ) {
                    Text(
                        text = if (isZero) {
                            stringResource(R.string.volume_zero_badge)
                        } else {
                            stringResource(R.string.volume_percent_format, percent)
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isZero) {
                            MaterialTheme.colorScheme.onTertiaryContainer
                        } else {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        },
                        modifier = Modifier
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                            .testTag("${testTagPrefix}_percent_text"),
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            FilledTonalIconButton(
                onClick = { onVolumeChange(0) },
                enabled = !isZero,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("${testTagPrefix}_mute_button"),
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.VolumeOff,
                    contentDescription = stringResource(R.string.volume_set_zero),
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
                colors = SliderDefaults.colors(
                    thumbColor = accentColor,
                    activeTrackColor = accentColor,
                    inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant,
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("${testTagPrefix}_slider"),
            )

            FilledTonalIconButton(
                onClick = { onVolumeChange(maxVolume) },
                enabled = currentVolume < maxVolume,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("${testTagPrefix}_max_button"),
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = stringResource(R.string.volume_set_max),
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}
