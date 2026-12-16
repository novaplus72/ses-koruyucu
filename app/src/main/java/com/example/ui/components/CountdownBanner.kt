package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.service.NotificationHelper
import com.example.ui.theme.LocalNeumorphicColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CountdownBanner(
    visible: Boolean,
    remainingSeconds: Int,
    totalSeconds: Int,
    pendingRing: Boolean,
    pendingNotif: Boolean,
    pendingMusic: Boolean,
    pendingAlarm: Boolean,
    onCancelTimer: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (!visible) return

    val neu = LocalNeumorphicColors.current
    val alertAccent = MaterialTheme.colorScheme.tertiary
    val formattedTime = NotificationHelper.formatDurationMmSs(remainingSeconds)
    val progress = if (totalSeconds > 0) {
        (remainingSeconds.toFloat() / totalSeconds.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    val activeStreams = buildList {
        if (pendingRing) add(stringResource(R.string.countdown_streams_ring) to neu.ringAccent)
        if (pendingNotif) add(stringResource(R.string.countdown_streams_notification) to neu.notificationAccent)
        if (pendingAlarm) add(stringResource(R.string.countdown_streams_alarm) to neu.alarmAccent)
        if (pendingMusic) add(stringResource(R.string.countdown_streams_music) to neu.mediaAccent)
    }.ifEmpty {
        listOf(stringResource(R.string.countdown_streams_ring) to neu.ringAccent)
    }

    NeuCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("countdown_banner_card"),
        cornerRadius = 22.dp,
        elevation = 6.dp,
        accentGlow = alertAccent,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(92.dp)
                        .neuPressed(
                            cornerRadius = 46.dp,
                            depth = 4.dp,
                            blurRadius = 8.dp,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(8.dp),
                    ) {
                        val strokePx = 6.dp.toPx()
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val radius = (size.minDimension - strokePx) / 2f

                        val tickCount = 24
                        for (i in 0 until tickCount) {
                            val angleRad = (i * (360.0 / tickCount) - 90.0) * (PI / 180.0)
                            val tickStart = radius - 7.dp.toPx()
                            val tickEnd = radius - 4.dp.toPx()
                            val isMajor = i % 6 == 0
                            drawLine(
                                color = neu.darkShadow.copy(alpha = if (isMajor) 0.55f else 0.25f),
                                start = Offset(
                                    center.x + (tickStart * cos(angleRad)).toFloat(),
                                    center.y + (tickStart * sin(angleRad)).toFloat(),
                                ),
                                end = Offset(
                                    center.x + (tickEnd * cos(angleRad)).toFloat(),
                                    center.y + (tickEnd * sin(angleRad)).toFloat(),
                                ),
                                strokeWidth = if (isMajor) 1.5.dp.toPx() else 1.dp.toPx(),
                                cap = StrokeCap.Round,
                            )
                        }

                        drawArc(
                            color = neu.darkShadow.copy(alpha = 0.26f),
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = strokePx, cap = StrokeCap.Round),
                        )
                        drawArc(
                            brush = Brush.sweepGradient(
                                colors = listOf(
                                    alertAccent.copy(alpha = 0.72f),
                                    alertAccent,
                                    alertAccent,
                                ),
                            ),
                            startAngle = -90f,
                            sweepAngle = 360f * progress,
                            useCenter = false,
                            style = Stroke(width = strokePx, cap = StrokeCap.Round),
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(1.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Timer,
                            contentDescription = null,
                            tint = alertAccent,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = formattedTime,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.testTag("countdown_timer_text"),
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        NeuStatusLed(color = alertAccent, size = 7.dp)
                        Text(
                            text = stringResource(R.string.countdown_active_badge),
                            style = MaterialTheme.typography.labelLarge,
                            color = alertAccent,
                        )
                    }

                    Text(
                        text = stringResource(R.string.countdown_message_format, formattedTime),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        activeStreams.forEach { (label, streamColor) ->
                            Box(
                                modifier = Modifier
                                    .neuPressed(
                                        cornerRadius = 9.dp,
                                        depth = 2.dp,
                                        blurRadius = 4.dp,
                                        surfaceColor = androidx.compose.ui.graphics.lerp(
                                            neu.surfaceRecessed,
                                            streamColor,
                                            0.10f,
                                        ),
                                    )
                                    .padding(horizontal = 8.dp, vertical = 3.dp),
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = streamColor,
                                )
                            }
                        }
                    }
                }
            }

            val cancelInteraction = remember { MutableInteractionSource() }
            val cancelPressed by cancelInteraction.collectIsPressedAsState()
            val cancelBg = androidx.compose.ui.graphics.lerp(neu.surfaceElevated, alertAccent, 0.14f)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .then(
                        if (cancelPressed) {
                            Modifier.neuPressed(
                                cornerRadius = 14.dp,
                                depth = 3.dp,
                                blurRadius = 5.dp,
                                surfaceColor = cancelBg,
                            )
                        } else {
                            Modifier.neuRaised(
                                cornerRadius = 14.dp,
                                elevation = 4.dp,
                                blurRadius = 8.dp,
                                surfaceColor = cancelBg,
                                accentBorder = alertAccent,
                            )
                        },
                    )
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(
                        interactionSource = cancelInteraction,
                        indication = ripple(color = alertAccent),
                        onClick = onCancelTimer,
                    )
                    .testTag("cancel_timer_button"),
                contentAlignment = Alignment.Center,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Cancel,
                        contentDescription = null,
                        tint = alertAccent,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.countdown_cancel_button),
                        style = MaterialTheme.typography.labelLarge,
                        color = alertAccent,
                    )
                }
            }
        }
    }
}
