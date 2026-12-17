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
import androidx.compose.material3.minimumInteractiveComponentSize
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

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("volume_panel_card"),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Referans Görsel 1'deki bölüm başlığı + zil modu rozeti
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = stringResource(R.string.volume_section_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .neuRaised(
                        cornerRadius = 12.dp,
                        elevation = 3.dp,
                        blurRadius = 7.dp,
                        surfaceColor = androidx.compose.ui.graphics.lerp(
                            neu.surfaceElevated,
                            ringerColor,
                            0.08f,
                        ),
                        accentBorder = ringerColor,
                    )
                    .padding(horizontal = 10.dp, vertical = 5.dp),
            ) {
                NeuStatusLed(color = ringerColor, size = 7.dp)
                Text(
                    text = stringResource(R.string.ringer_mode_label, ringerLabel),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = ringerColor,
                )
            }
        }

        SculptedVolumePod(
            title = stringResource(R.string.ring_volume_label),
            currentVolume = snapshot.ringVolume,
            maxVolume = snapshot.ringMaxVolume,
            percent = snapshot.ringPercent,
            thresholdPercent = thresholdPercent,
            gradStart = neu.ringAccent,
            gradEnd = neu.ringGradEnd,
            icon = Icons.Rounded.RingVolume,
            testTagPrefix = "ring_volume",
            onVolumeChange = onSetRingVolume,
        )

        SculptedVolumePod(
            title = stringResource(R.string.notification_volume_label),
            currentVolume = snapshot.notificationVolume,
            maxVolume = snapshot.notificationMaxVolume,
            percent = snapshot.notificationPercent,
            thresholdPercent = thresholdPercent,
            gradStart = neu.notificationAccent,
            gradEnd = neu.notificationGradEnd,
            icon = Icons.Rounded.NotificationsActive,
            testTagPrefix = "notification_volume",
            onVolumeChange = onSetNotificationVolume,
        )

        SculptedVolumePod(
            title = stringResource(R.string.alarm_volume_label),
            currentVolume = snapshot.alarmVolume,
            maxVolume = snapshot.alarmMaxVolume,
            percent = snapshot.alarmPercent,
            thresholdPercent = thresholdPercent,
            gradStart = neu.alarmAccent,
            gradEnd = neu.alarmGradEnd,
            icon = Icons.Rounded.Alarm,
            testTagPrefix = "alarm_volume",
            onVolumeChange = onSetAlarmVolume,
        )

        SculptedVolumePod(
            title = stringResource(R.string.music_volume_label),
            currentVolume = snapshot.musicVolume,
            maxVolume = snapshot.musicMaxVolume,
            percent = snapshot.musicPercent,
            thresholdPercent = thresholdPercent,
            gradStart = neu.mediaAccent,
            gradEnd = neu.mediaGradEnd,
            icon = Icons.Rounded.MusicNote,
            testTagPrefix = "music_volume",
            highlightBelowThreshold = monitorMediaEnabled,
            onVolumeChange = onSetMusicVolume,
            headerExtra = {
                val mediaInteraction = remember { MutableInteractionSource() }
                val mediaPressed by mediaInteraction.collectIsPressedAsState()
                val toggleModifier = when {
                    monitorMediaEnabled -> Modifier
                        .neuRaised(
                            cornerRadius = 10.dp,
                            elevation = 2.dp,
                            blurRadius = 6.dp,
                            surfaceColor = neu.mediaGradEnd,
                            accentBorder = neu.mediaGradEnd,
                        )
                        .clip(RoundedCornerShape(10.dp))
                        .background(Brush.horizontalGradient(listOf(neu.mediaAccent, neu.mediaGradEnd)))

                    mediaPressed -> Modifier
                        .neuPressed(cornerRadius = 10.dp, depth = 2.dp, blurRadius = 4.dp)
                        .clip(RoundedCornerShape(10.dp))

                    else -> Modifier
                        .neuPressed(cornerRadius = 10.dp, depth = 2.dp, blurRadius = 4.dp)
                        .clip(RoundedCornerShape(10.dp))
                }
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .then(toggleModifier)
                        .clickable(
                            interactionSource = mediaInteraction,
                            indication = ripple(color = if (monitorMediaEnabled) Color.White else neu.mediaAccent),
                            onClick = { onToggleMonitorMedia(!monitorMediaEnabled) },
                        )
                        .padding(horizontal = 9.dp, vertical = 4.dp)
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
                                tint = Color.White,
                                modifier = Modifier.size(12.dp),
                            )
                        }
                        Text(
                            text = stringResource(R.string.media_monitor_toggle),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (monitorMediaEnabled) {
                                Color.White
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SculptedVolumePod(
    title: String,
    currentVolume: Int,
    maxVolume: Int,
    percent: Int,
    thresholdPercent: Int,
    gradStart: Color,
    gradEnd: Color,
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
    val activeStart = if (isBelowThreshold) MaterialTheme.colorScheme.tertiary else gradStart
    val activeEnd = if (isBelowThreshold) neu.thresholdGradEnd else gradEnd

    var isDragging by remember { mutableStateOf(false) }
    var dragValue by remember(currentVolume) {
        mutableFloatStateOf(currentVolume.toFloat())
    }
    val displayedSliderValue = if (isDragging) dragValue else currentVolume.toFloat()
    val fraction = (displayedSliderValue / maxVolume.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)

    NeuCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("${testTagPrefix}_card"),
        cornerRadius = 21.dp,
        elevation = 6.dp,
        accentGlow = if (isBelowThreshold) activeStart else gradStart.copy(alpha = 0.45f),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 10.dp, end = 14.dp, top = 10.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // Sol: Referans Görsel 1 tarzı dairesel ilerleme halkalı ikon (dokununca sessiz/aç)
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(
                        onClickLabel = stringResource(R.string.volume_set_zero),
                        onClick = {
                            if (isZero) onVolumeChange(maxVolume) else onVolumeChange(0)
                        },
                    )
                    .testTag("${testTagPrefix}_mute_button"),
                contentAlignment = Alignment.Center,
            ) {
                NeuMiniRingIcon(
                    fraction = fraction,
                    gradStart = activeStart,
                    gradEnd = activeEnd,
                    size = 44.dp,
                ) {
                    Icon(
                        imageVector = if (isZero) Icons.AutoMirrored.Rounded.VolumeOff else icon,
                        contentDescription = stringResource(R.string.volume_set_zero),
                        tint = activeStart,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            // Sağ: Başlık + Adım + Büyük Yüzde (71% stili) + Gradyan Slider
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(1.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        if (isBelowThreshold) {
                            NeuStatusLed(color = activeStart, size = 6.dp)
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
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.testTag("${testTagPrefix}_steps_text"),
                        )
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(
                                    enabled = currentVolume < maxVolume,
                                    onClickLabel = stringResource(R.string.volume_set_max),
                                    onClick = { onVolumeChange(maxVolume) },
                                )
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                                .testTag("${testTagPrefix}_max_button"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = if (isZero) {
                                    stringResource(R.string.volume_zero_badge)
                                } else {
                                    stringResource(R.string.volume_percent_format, percent)
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = activeStart,
                                modifier = Modifier.testTag("${testTagPrefix}_percent_text"),
                            )
                        }
                    }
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
                        .fillMaxWidth()
                        .height(32.dp)
                        .testTag("${testTagPrefix}_slider"),
                    thumb = {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .neuRaised(
                                    cornerRadius = 12.dp,
                                    elevation = 4.dp,
                                    blurRadius = 7.dp,
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(listOf(activeStart, activeEnd))),
                            )
                        }
                    },
                    track = { _ ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(13.dp)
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
                                val fillWidth = (size.width * fraction)
                                    .coerceAtLeast(if (fraction > 0f) trackHeight else 0f)
                                if (fillWidth > 0f) {
                                    drawLine(
                                        brush = Brush.horizontalGradient(
                                            colors = listOf(activeStart, activeEnd),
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
                                        color = neu.surfaceElevated.copy(alpha = 0.92f),
                                        start = Offset(markerX, 0.5.dp.toPx()),
                                        end = Offset(markerX, size.height - 0.5.dp.toPx()),
                                        strokeWidth = 1.6.dp.toPx(),
                                        cap = StrokeCap.Round,
                                    )
                                }
                            }
                        }
                    },
                )
            }
        }
    }
}
