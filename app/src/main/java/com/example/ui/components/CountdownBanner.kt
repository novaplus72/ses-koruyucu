package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.service.NotificationHelper
import com.example.ui.theme.LocalNeumorphicColors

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
    val alertStart = neu.alarmAccent
    val alertEnd = neu.thresholdAccent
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
        cornerRadius = 24.dp,
        elevation = 7.dp,
        accentGlow = alertStart,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Referans Görsel 2'deki çift halkalı merkez kabartmalı kadran (75% stili)
                Box(
                    modifier = Modifier.size(96.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val outerStroke = 6.dp.toPx()
                        val innerStroke = 3.5.dp.toPx()

                        drawArc(
                            color = neu.surfaceRecessed,
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = outerStroke, cap = StrokeCap.Round),
                        )
                        drawArc(
                            brush = Brush.sweepGradient(listOf(alertStart, alertEnd, alertStart)),
                            startAngle = -90f,
                            sweepAngle = 360f * progress,
                            useCenter = false,
                            style = Stroke(width = outerStroke, cap = StrokeCap.Round),
                        )

                        val inset = 9.dp.toPx()
                        drawArc(
                            color = neu.darkShadow.copy(alpha = 0.25f),
                            startAngle = 140f,
                            sweepAngle = 220f,
                            topLeft = androidx.compose.ui.geometry.Offset(inset, inset),
                            size = androidx.compose.ui.geometry.Size(
                                size.width - inset * 2f,
                                size.height - inset * 2f,
                            ),
                            useCenter = false,
                            style = Stroke(width = innerStroke, cap = StrokeCap.Round),
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .neuRaised(
                                cornerRadius = 32.dp,
                                elevation = 4.dp,
                                blurRadius = 9.dp,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(1.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Timer,
                                contentDescription = null,
                                tint = alertStart,
                                modifier = Modifier.size(13.dp),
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
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        NeuStatusLed(color = alertStart, size = 7.dp)
                        Text(
                            text = stringResource(R.string.countdown_active_badge),
                            style = MaterialTheme.typography.labelLarge,
                            color = alertStart,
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
                                            0.12f,
                                        ),
                                    )
                                    .padding(horizontal = 8.dp, vertical = 3.dp),
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = streamColor,
                                )
                            }
                        }
                    }
                }
            }

            NeuGradientActionButton(
                onClick = onCancelTimer,
                gradStart = alertStart,
                gradEnd = alertEnd,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("cancel_timer_button"),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Cancel,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.countdown_cancel_button),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                }
            }
        }
    }
}
