package com.example.ui.components

import android.graphics.BlurMaskFilter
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalNeumorphicColors

/**
 * Beyaz porselen Neumorphic dışa kabartma gölge efekti (animasyonsuz, keskin ve net).
 */
fun Modifier.neuRaised(
    cornerRadius: Dp = 20.dp,
    elevation: Dp = 6.dp,
    blurRadius: Dp = 12.dp,
    surfaceColor: Color? = null,
    accentBorder: Color? = null,
): Modifier = composed {
    val neu = LocalNeumorphicColors.current
    val base = surfaceColor ?: neu.surfaceElevated
    val topGrad = base
    val bottomGrad = androidx.compose.ui.graphics.lerp(base, neu.canvas, 0.24f)

    this.drawBehind {
        val offsetPx = elevation.toPx()
        val blurPx = blurRadius.toPx().coerceAtLeast(1f)
        val cornerPx = cornerRadius.toPx()

        drawIntoCanvas { canvas ->
            val lightPaint = Paint().apply { isAntiAlias = true }.asFrameworkPaint().apply {
                color = neu.lightShadow.copy(alpha = 0.92f).toArgb()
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

        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    accentBorder?.copy(alpha = 0.38f) ?: neu.borderSpecularity,
                    Color.Transparent,
                    accentBorder?.copy(alpha = 0.22f) ?: neu.darkShadow.copy(alpha = 0.18f),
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
    cornerRadius: Dp = 16.dp,
    depth: Dp = 4.dp,
    blurRadius: Dp = 8.dp,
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
                    strokeWidth = offsetPx * 1.75f
                    maskFilter = BlurMaskFilter(blurPx, BlurMaskFilter.Blur.NORMAL)
                }
                canvas.nativeCanvas.drawRoundRect(
                    -offsetPx * 0.4f,
                    -offsetPx * 0.4f,
                    size.width + offsetPx * 1.55f,
                    size.height + offsetPx * 1.55f,
                    cornerPx,
                    cornerPx,
                    darkPaint,
                )

                val lightPaint = Paint().apply { isAntiAlias = true }.asFrameworkPaint().apply {
                    color = neu.lightShadow.copy(alpha = 0.86f).toArgb()
                    style = android.graphics.Paint.Style.STROKE
                    strokeWidth = offsetPx * 1.55f
                    maskFilter = BlurMaskFilter(blurPx, BlurMaskFilter.Blur.NORMAL)
                }
                canvas.nativeCanvas.drawRoundRect(
                    -offsetPx * 1.55f,
                    -offsetPx * 1.55f,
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
    cornerRadius: Dp = 20.dp,
    elevation: Dp = 6.dp,
    pressed: Boolean = false,
    accentGlow: Color? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val neu = LocalNeumorphicColors.current
    val base = accentGlow?.let {
        androidx.compose.ui.graphics.lerp(neu.surfaceElevated, it, 0.035f)
    } ?: neu.surfaceElevated

    val containerModifier = if (pressed) {
        modifier.neuPressed(
            cornerRadius = cornerRadius,
            depth = 4.dp,
            surfaceColor = neu.surfaceRecessed,
        )
    } else {
        modifier.neuRaised(
            cornerRadius = cornerRadius,
            elevation = elevation,
            surfaceColor = base,
            accentBorder = accentGlow,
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

    val bgColor = when {
        !enabled -> neu.surfaceRecessed.copy(alpha = 0.85f)
        tintGlow != null -> androidx.compose.ui.graphics.lerp(neu.surfaceElevated, tintGlow, 0.08f)
        else -> neu.surfaceElevated
    }

    val depthModifier = if (effectivePressed) {
        Modifier.neuPressed(
            cornerRadius = size / 2f,
            depth = 3.dp,
            blurRadius = 6.dp,
            surfaceColor = if (!enabled) neu.surfaceRecessed.copy(alpha = 0.7f) else neu.surfaceRecessed,
        )
    } else {
        Modifier.neuRaised(
            cornerRadius = size / 2f,
            elevation = 4.dp,
            blurRadius = 8.dp,
            surfaceColor = bgColor,
            accentBorder = tintGlow,
        )
    }

    Box(
        modifier = modifier
            .size(size)
            .then(depthModifier)
            .clip(CircleShape)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = ripple(bounded = true, color = tintGlow ?: MaterialTheme.colorScheme.primary),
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
    size: Dp = 8.dp,
) {
    Box(
        modifier = modifier
            .size(size)
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(color.copy(alpha = 0.5f), Color.Transparent),
                    ),
                    radius = this.size.minDimension * 0.95f,
                )
            }
            .padding(1.dp)
            .clip(CircleShape)
            .background(color),
    )
}
