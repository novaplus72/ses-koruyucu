package com.example.ui.components

import android.graphics.BlurMaskFilter
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalNeumorphicColors
import kotlinx.coroutines.delay

/**
 * Yumuşak Neumorphic dışa kabartma (extruded) gölge efekti.
 * Üst-sol parlak ışık ve alt-sağ derin gölge + hafif yüzey eğimi ile 3B yumuşak donanım hissi verir.
 */
fun Modifier.neuRaised(
    cornerRadius: Dp = 22.dp,
    elevation: Dp = 7.dp,
    blurRadius: Dp = 14.dp,
    surfaceColor: Color? = null,
): Modifier = composed {
    val neu = LocalNeumorphicColors.current
    val base = surfaceColor ?: neu.canvas
    val topGrad = androidx.compose.ui.graphics.lerp(base, neu.surfaceElevated, 0.72f)
    val bottomGrad = base

    this.drawBehind {
        val offsetPx = elevation.toPx()
        val blurPx = blurRadius.toPx().coerceAtLeast(1f)
        val cornerPx = cornerRadius.toPx()

        drawIntoCanvas { canvas ->
            val lightPaint = Paint().apply { isAntiAlias = true }.asFrameworkPaint().apply {
                color = neu.lightShadow.copy(alpha = 0.85f).toArgb()
                maskFilter = BlurMaskFilter(blurPx, BlurMaskFilter.Blur.NORMAL)
            }
            canvas.nativeCanvas.drawRoundRect(
                -offsetPx,
                -offsetPx,
                size.width - offsetPx,
                size.height - offsetPx,
                cornerPx,
                cornerPx,
                lightPaint,
            )

            val darkPaint = Paint().apply { isAntiAlias = true }.asFrameworkPaint().apply {
                color = neu.darkShadow.copy(alpha = 0.85f).toArgb()
                maskFilter = BlurMaskFilter(blurPx, BlurMaskFilter.Blur.NORMAL)
            }
            canvas.nativeCanvas.drawRoundRect(
                offsetPx,
                offsetPx,
                size.width + offsetPx,
                size.height + offsetPx,
                cornerPx,
                cornerPx,
                darkPaint,
            )
        }

        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(topGrad, bottomGrad),
                start = Offset.Zero,
                end = Offset(size.width, size.height),
            ),
            cornerRadius = CornerRadius(cornerPx, cornerPx),
        )

        // Üst-sol ince parlak kenar yansıması
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    neu.borderSpecularity,
                    Color.Transparent,
                    neu.darkShadow.copy(alpha = 0.16f),
                ),
                start = Offset.Zero,
                end = Offset(size.width, size.height),
            ),
            cornerRadius = CornerRadius(cornerPx, cornerPx),
            style = Stroke(width = 1.dp.toPx()),
        )
    }
}

/**
 * Yumuşak Neumorphic içe oyulmuş (recessed / inset) gölge efekti.
 */
fun Modifier.neuPressed(
    cornerRadius: Dp = 18.dp,
    depth: Dp = 5.dp,
    blurRadius: Dp = 10.dp,
    surfaceColor: Color? = null,
): Modifier = composed {
    val neu = LocalNeumorphicColors.current
    val base = surfaceColor ?: neu.surfaceRecessed
    val shape = RoundedCornerShape(cornerRadius)

    this
        .clip(shape)
        .background(base)
        .drawWithContent {
            drawContent()
            val offsetPx = depth.toPx()
            val blurPx = blurRadius.toPx().coerceAtLeast(1f)
            val cornerPx = cornerRadius.toPx()

            drawIntoCanvas { canvas ->
                val clipPath = Path().apply {
                    addOutline(shape.createOutline(size, layoutDirection, this@drawWithContent))
                }
                canvas.save()
                canvas.clipPath(clipPath)

                val darkPaint = Paint().apply { isAntiAlias = true }.asFrameworkPaint().apply {
                    color = neu.darkShadow.copy(alpha = 0.85f).toArgb()
                    style = android.graphics.Paint.Style.STROKE
                    strokeWidth = offsetPx * 1.8f
                    maskFilter = BlurMaskFilter(blurPx, BlurMaskFilter.Blur.NORMAL)
                }
                canvas.nativeCanvas.drawRoundRect(
                    -offsetPx * 0.4f,
                    -offsetPx * 0.4f,
                    size.width + offsetPx * 1.6f,
                    size.height + offsetPx * 1.6f,
                    cornerPx,
                    cornerPx,
                    darkPaint,
                )

                val lightPaint = Paint().apply { isAntiAlias = true }.asFrameworkPaint().apply {
                    color = neu.lightShadow.copy(alpha = 0.78f).toArgb()
                    style = android.graphics.Paint.Style.STROKE
                    strokeWidth = offsetPx * 1.6f
                    maskFilter = BlurMaskFilter(blurPx, BlurMaskFilter.Blur.NORMAL)
                }
                canvas.nativeCanvas.drawRoundRect(
                    -offsetPx * 1.6f,
                    -offsetPx * 1.6f,
                    size.width + offsetPx * 0.4f,
                    size.height + offsetPx * 0.4f,
                    cornerPx,
                    cornerPx,
                    lightPaint,
                )
                canvas.restore()
            }
        }
}

@Composable
fun NeuCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    elevation: Dp = 7.dp,
    pressed: Boolean = false,
    accentGlow: Color? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val neu = LocalNeumorphicColors.current
    val targetBase by animateColorAsState(
        targetValue = accentGlow?.let {
            androidx.compose.ui.graphics.lerp(neu.canvas, it, 0.08f)
        } ?: neu.canvas,
        animationSpec = tween(durationMillis = 320),
        label = "neu_card_base",
    )

    val targetElevation by animateDpAsState(
        targetValue = if (pressed) 2.dp else elevation,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "neu_card_elev",
    )

    val containerModifier = if (pressed) {
        modifier.neuPressed(
            cornerRadius = cornerRadius,
            depth = 4.dp,
            surfaceColor = targetBase,
        )
    } else {
        modifier.neuRaised(
            cornerRadius = cornerRadius,
            elevation = targetElevation,
            surfaceColor = targetBase,
        )
    }

    Box(
        modifier = containerModifier,
        content = content,
    )
}

@Composable
fun NeuCircleIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    enabled: Boolean = true,
    pressed: Boolean = false,
    tintGlow: Color? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val neu = LocalNeumorphicColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val effectivePressed = pressed || isPressed || !enabled

    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.92f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "neu_circle_scale",
    )

    val bgColor by animateColorAsState(
        targetValue = when {
            !enabled -> neu.canvas.copy(alpha = 0.65f)
            tintGlow != null -> androidx.compose.ui.graphics.lerp(neu.canvas, tintGlow, 0.14f)
            else -> neu.canvas
        },
        animationSpec = tween(durationMillis = 220),
        label = "neu_circle_bg",
    )

    val depthModifier = if (effectivePressed) {
        Modifier.neuPressed(
            cornerRadius = size / 2f,
            depth = 3.dp,
            blurRadius = 6.dp,
            surfaceColor = bgColor,
        )
    } else {
        Modifier.neuRaised(
            cornerRadius = size / 2f,
            elevation = 4.dp,
            blurRadius = 8.dp,
            surfaceColor = bgColor,
        )
    }

    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .then(depthModifier)
            .clip(CircleShape)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = ripple(bounded = true, color = MaterialTheme.colorScheme.primary),
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
        content = content,
    )
}

@Composable
fun NeuStatusLed(
    color: Color,
    modifier: Modifier = Modifier,
    size: Dp = 9.dp,
    pulsing: Boolean = false,
) {
    val pulseProgress = if (pulsing) {
        val transition = rememberInfiniteTransition(label = "led_pulse")
        val value by transition.animateFloat(
            initialValue = 0.35f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "led_glow",
        )
        value
    } else {
        0.65f
    }

    Box(
        modifier = modifier
            .size(size)
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(color.copy(alpha = 0.75f * pulseProgress), Color.Transparent),
                    ),
                    radius = this.size.minDimension * (0.85f + 0.35f * pulseProgress),
                )
            }
            .padding(1.5.dp)
            .clip(CircleShape)
            .background(color),
    )
}

@Composable
fun NeuStaggeredEntrance(
    index: Int,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(index * 45L)
        visible = true
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing)) +
            slideInVertically(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessLow,
                ),
                initialOffsetY = { it / 5 },
            ),
        modifier = modifier,
    ) {
        content()
    }
}
