package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.ui.graphics.graphicsLayer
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
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(260)) + expandVertically(spring(dampingRatio = Spring.DampingRatioLowBouncy)),
        exit = fadeOut(tween(180)) + shrinkVertically(spring()),
        modifier = modifier,
    ) {
        val neu = LocalNeumorphicColors.current
        val alertAccent = MaterialTheme.colorScheme.tertiary
        val formattedTime = NotificationHelper.formatDurationMmSs(remainingSeconds)
        val rawFraction = if (totalSeconds > 0) {
            (remainingSeconds.toFloat() / totalSeconds.toFloat()).coerceIn(0f, 1f)
        } else {
            0f
        }
        val animatedProgress by animateFloatAsState(
            targetValue = rawFraction,
            animationSpec = tween(durationMillis = 450, easing = FastOutSlowInEasing),
            label = "countdown_progress",
        )

        val infiniteTransition = rememberInfiniteTransition(label = "countdown_heartbeat")
        val timerPulse by infiniteTransition.animateFloat(
            initialValue = 0.94f,
            targetValue = 1.15f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 850, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "timer_icon_pulse",
        )

        val activeLabels = buildList {
            if (pendingRing) add(stringResource(R.string.countdown_streams_ring))
            if (pendingNotif) add(stringResource(R.string.countdown_streams_notification))
            if (pendingAlarm) add(stringResource(R.string.countdown_streams_alarm))
            if (pendingMusic) add(stringResource(R.string.countdown_streams_music))
        }.ifEmpty {
            listOf(stringResource(R.string.countdown_streams_ring))
        }

        NeuCard(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("countdown_banner_card"),
            cornerRadius = 26.dp,
            elevation = 8.dp,
            accentGlow = alertAccent,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    // İçe oyulmuş dairesel Neumorphic kronometre yuvası
                    Box(
                        modifier = Modifier
                            .size(110.dp)
                            .neuPressed(
                                cornerRadius = 55.dp,
                                depth = 6.dp,
                                blurRadius = 12.dp,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Canvas(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(10.dp),
                        ) {
                            val strokePx = 7.dp.toPx()
                            val center = Offset(size.width / 2f, size.height / 2f)
                            val radius = (size.minDimension - strokePx) / 2f

                            // 24 ince kronometre kadran çizgisi
                            val tickCount = 24
                            for (i in 0 until tickCount) {
                                val angleRad = (i * (360.0 / tickCount) - 90.0) * (PI / 180.0)
                                val tickStart = radius - 8.dp.toPx()
                                val tickEnd = radius - 5.dp.toPx()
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
                                    strokeWidth = if (isMajor) 1.8.dp.toPx() else 1.dp.toPx(),
                                    cap = StrokeCap.Round,
                                )
                            }

                            // Kanal izi
                            drawArc(
                                color = neu.darkShadow.copy(alpha = 0.28f),
                                startAngle = -90f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = Stroke(width = strokePx, cap = StrokeCap.Round),
                            )
                            // Işıltılı geri sayım yayı
                            drawArc(
                                brush = Brush.sweepGradient(
                                    colors = listOf(
                                        alertAccent.copy(alpha = 0.72f),
                                        alertAccent,
                                        alertAccent,
                                    ),
                                ),
                                startAngle = -90f,
                                sweepAngle = 360f * animatedProgress,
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
                                modifier = Modifier
                                    .size(15.dp)
                                    .graphicsLayer {
                                        scaleX = timerPulse
                                        scaleY = timerPulse
                                    },
                            )
                            AnimatedContent(
                                targetState = formattedTime,
                                transitionSpec = {
                                    (fadeIn(tween(180)) + slideInVertically { it / 3 }) togetherWith
                                        (fadeOut(tween(120)) + slideOutVertically { -it / 3 })
                                },
                                label = "countdown_digits",
                            ) { timeText ->
                                Text(
                                    text = timeText,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.testTag("countdown_timer_text"),
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            NeuStatusLed(color = alertAccent, pulsing = true)
                            Text(
                                text = stringResource(R.string.countdown_active_badge),
                                style = MaterialTheme.typography.labelLarge,
                                color = alertAccent,
                            )
                        }

                        Text(
                            text = stringResource(R.string.countdown_message_format, formattedTime),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            activeLabels.forEach { label ->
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
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = alertAccent,
                                    )
                                }
                            }
                        }
                    }
                }

                // Kabartmalı Neumorphic İptal Butonu (Basma Fiziği ile)
                val cancelInteraction = remember { MutableInteractionSource() }
                val cancelPressed by cancelInteraction.collectIsPressedAsState()
                val cancelScale by animateFloatAsState(
                    targetValue = if (cancelPressed) 0.96f else 1f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                    label = "cancel_btn_scale",
                )
                val cancelBg = androidx.compose.ui.graphics.lerp(neu.canvas, alertAccent, 0.16f)

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .graphicsLayer {
                            scaleX = cancelScale
                            scaleY = cancelScale
                        }
                        .then(
                            if (cancelPressed) {
                                Modifier.neuPressed(
                                    cornerRadius = 16.dp,
                                    depth = 3.dp,
                                    blurRadius = 6.dp,
                                    surfaceColor = cancelBg,
                                )
                            } else {
                                Modifier.neuRaised(
                                    cornerRadius = 16.dp,
                                    elevation = 5.dp,
                                    blurRadius = 10.dp,
                                    surfaceColor = cancelBg,
                                )
                            },
                        )
                        .clip(RoundedCornerShape(16.dp))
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
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Cancel,
                            contentDescription = null,
                            tint = alertAccent,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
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
}
