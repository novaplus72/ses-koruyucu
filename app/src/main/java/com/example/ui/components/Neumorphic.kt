package com.example.ui.components

import android.graphics.BlurMaskFilter
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalNeumorphicColors

/**
 * Yumuşak buz-porselen / koyu cam Neumorphic dışa kabartma gölge efekti.
 */
fun Modifier.neuRaised(
    cornerRadius: Dp = 22.dp,
    elevation: Dp = 7.dp,
    blurRadius: Dp = 16.dp,
    surfaceColor: Color? = null,
    accentBorder: Color? = null,
): Modifier = composed {
    val neu = LocalNeumorphicColors.current
    val base = surfaceColor ?: neu.surfaceElevated
    val topGrad = androidx.compose.ui.graphics.lerp(base, neu.lightShadow, 0.25f)
    val bottomGrad = androidx.compose.ui.graphics.lerp(base, neu.canvas, 0.28f)

    this.drawBehind {
        val offsetPx = elevation.toPx()
        val blurPx = blurRadius.toPx().coerceAtLeast(1f)
        val cornerPx = cornerRadius.toPx()

        drawIntoCanvas { canvas ->
            val lightPaint = Paint().apply { isAntiAlias = true }.asFrameworkPaint().apply {
                color = neu.lightShadow.copy(alpha = 0.94f).toArgb()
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
                color = neu.darkShadow.copy(alpha = 0.88f).toArgb()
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
                    accentBorder?.copy(alpha = 0.42f) ?: neu.borderSpecularity,
                    Color.Transparent,
                    accentBorder?.copy(alpha = 0.24f) ?: neu.darkShadow.copy(alpha = 0.16f),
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
 * Yumuşak içe oyulmuş (recessed) Neumorphic oluk/yuva efekti.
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
                    color = neu.darkShadow.copy(alpha = 0.88f).toArgb()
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
                    color = neu.lightShadow.copy(alpha = 0.85f).toArgb()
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
    cornerRadius: Dp = 22.dp,
    elevation: Dp = 7.dp,
    pressed: Boolean = false,
    accentGlow: Color? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val neu = LocalNeumorphicColors.current
    val base = accentGlow?.let {
        androidx.compose.ui.graphics.lerp(neu.surfaceElevated, it, 0.045f)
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
        tintGlow != null -> androidx.compose.ui.graphics.lerp(neu.surfaceElevated, tintGlow, 0.09f)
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
            elevation = 5.dp,
            blurRadius = 11.dp,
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

/**
 * Referans tasarımdaki 3 boyutlu kapsül AÇIK/KAPALI (ON/OFF) anahtarı.
 */
@Composable
fun NeuTactileSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    activeLabel: String,
    inactiveLabel: String,
    modifier: Modifier = Modifier,
) {
    val neu = LocalNeumorphicColors.current
    val interactionSource = remember { MutableInteractionSource() }

    val trackBrush = if (checked) {
        Brush.horizontalGradient(listOf(neu.primaryGradStart, neu.primaryGradEnd))
    } else {
        Brush.horizontalGradient(listOf(neu.surfaceRecessed, neu.surfaceRecessed))
    }

    Box(
        modifier = modifier
            .width(102.dp)
            .height(48.dp)
            .neuRaised(
                cornerRadius = 24.dp,
                elevation = 4.dp,
                blurRadius = 10.dp,
                surfaceColor = if (checked) neu.primaryGradEnd else neu.surfaceElevated,
                accentBorder = if (checked) neu.primaryGradEnd else null,
            )
            .padding(3.dp)
            .clip(RoundedCornerShape(21.dp))
            .background(trackBrush)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = neu.primaryGradEnd),
                role = Role.Switch,
                onClick = { onCheckedChange(!checked) },
            )
            .padding(horizontal = 4.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            if (checked) {
                NeuSwitchGripThumb(
                    accentColor = neu.primaryGradStart,
                    modifier = Modifier
                        .width(44.dp)
                        .fillMaxHeight(),
                )
                Text(
                    text = activeLabel,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(end = 6.dp),
                )
            } else {
                Text(
                    text = inactiveLabel,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(start = 7.dp),
                )
                NeuSwitchGripThumb(
                    accentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                    modifier = Modifier
                        .width(42.dp)
                        .fillMaxHeight(),
                )
            }
        }
    }
}

@Composable
private fun NeuSwitchGripThumb(
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    val neu = LocalNeumorphicColors.current
    Box(
        modifier = modifier
            .neuRaised(
                cornerRadius = 18.dp,
                elevation = 3.dp,
                blurRadius = 6.dp,
                surfaceColor = neu.surfaceElevated,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(width = 14.dp, height = 14.dp)) {
            val lineXs = listOf(size.width * 0.2f, size.width * 0.5f, size.width * 0.8f)
            lineXs.forEach { x ->
                drawLine(
                    color = accentColor.copy(alpha = 0.55f),
                    start = Offset(x, 1.dp.toPx()),
                    end = Offset(x, size.height - 1.dp.toPx()),
                    strokeWidth = 1.6.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }
        }
    }
}

/**
 * Referans UI kitindeki canlı çift renkli gradyan pill aksiyon butonu ("Sign Up" stili).
 */
@Composable
fun NeuGradientActionButton(
    onClick: () -> Unit,
    gradStart: Color,
    gradEnd: Color,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val brush = if (isPressed) {
        Brush.horizontalGradient(listOf(gradStart.copy(alpha = 0.86f), gradEnd.copy(alpha = 0.86f)))
    } else {
        Brush.horizontalGradient(listOf(gradStart, gradEnd))
    }

    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .neuRaised(
                cornerRadius = 24.dp,
                elevation = if (isPressed) 2.dp else 5.dp,
                blurRadius = 12.dp,
                surfaceColor = gradEnd,
                accentBorder = gradEnd,
            )
            .clip(RoundedCornerShape(24.dp))
            .background(brush)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = Color.White),
                onClick = onClick,
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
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
                        colors = listOf(color.copy(alpha = 0.55f), Color.Transparent),
                    ),
                    radius = this.size.minDimension * 1.0f,
                )
            }
            .padding(1.dp)
            .clip(CircleShape)
            .background(color),
    )
}

/**
 * İkon + halka gösterge rozeti (Referans Görsel 1'deki mini halka grafik tarzı).
 */
@Composable
fun NeuMiniRingIcon(
    fraction: Float,
    gradStart: Color,
    gradEnd: Color,
    modifier: Modifier = Modifier,
    size: Dp = 38.dp,
    content: @Composable BoxScope.() -> Unit,
) {
    val neu = LocalNeumorphicColors.current
    Box(
        modifier = modifier
            .size(size)
            .neuRaised(
                cornerRadius = size / 2f,
                elevation = 3.dp,
                blurRadius = 7.dp,
                surfaceColor = neu.surfaceElevated,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(3.5.dp),
        ) {
            val strokePx = 3.dp.toPx()
            drawArc(
                color = neu.surfaceRecessed,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokePx, cap = StrokeCap.Round),
            )
            if (fraction > 0f) {
                drawArc(
                    brush = Brush.sweepGradient(listOf(gradStart, gradEnd, gradStart)),
                    startAngle = -90f,
                    sweepAngle = 360f * fraction.coerceIn(0f, 1f),
                    useCenter = false,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round),
                )
            }
        }
        Spacer(modifier = Modifier.size(0.dp))
        content()
    }
}
