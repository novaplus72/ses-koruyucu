package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.LocalNeumorphicColors

private data class DelayPreset(
    val seconds: Int,
    val label: String,
)

private val DELAY_PRESETS = listOf(
    DelayPreset(30, "30 sn"),
    DelayPreset(60, "1 dk"),
    DelayPreset(180, "3 dk"),
    DelayPreset(300, "5 dk"),
    DelayPreset(600, "10 dk"),
    DelayPreset(900, "15 dk"),
)

@Composable
fun DelaySelectorCard(
    selectedDelaySeconds: Int,
    onSelectDelay: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showCustomDialog by remember { mutableStateOf(false) }
    val isPreset = DELAY_PRESETS.any { it.seconds == selectedDelaySeconds }

    NeuCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("delay_selector_card"),
        cornerRadius = 24.dp,
        elevation = 7.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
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
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = stringResource(R.string.delay_section_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }

                Box(
                    modifier = Modifier
                        .neuPressed(
                            cornerRadius = 11.dp,
                            depth = 3.dp,
                            blurRadius = 6.dp,
                        )
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                ) {
                    Text(
                        text = stringResource(
                            R.string.delay_current_format,
                            formatReadableTurkishDuration(selectedDelaySeconds),
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.testTag("selected_delay_text"),
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DELAY_PRESETS.forEach { preset ->
                    NeuDelayChip(
                        label = preset.label,
                        selected = selectedDelaySeconds == preset.seconds,
                        onClick = { onSelectDelay(preset.seconds) },
                        modifier = Modifier.testTag("delay_chip_${preset.seconds}"),
                    )
                }

                NeuDelayChip(
                    label = if (!isPreset) {
                        formatReadableTurkishDuration(selectedDelaySeconds)
                    } else {
                        stringResource(R.string.delay_custom_button)
                    },
                    selected = !isPreset,
                    leadingIcon = Icons.Rounded.Edit,
                    onClick = { showCustomDialog = true },
                    modifier = Modifier.testTag("delay_chip_custom"),
                )
            }
        }
    }

    if (showCustomDialog) {
        CustomDelayDialog(
            initialSeconds = selectedDelaySeconds,
            onDismiss = { showCustomDialog = false },
            onConfirm = { newSeconds ->
                onSelectDelay(newSeconds)
                showCustomDialog = false
            },
        )
    }
}

@Composable
private fun NeuDelayChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: androidx.compose.ui.graphics.vector.ImageVector? = null,
) {
    val neu = LocalNeumorphicColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.93f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "delay_chip_scale",
    )
    val labelColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.onSurface
        },
        animationSpec = tween(220),
        label = "delay_chip_color",
    )

    val chipModifier = if (selected || isPressed) {
        Modifier.neuPressed(
            cornerRadius = 14.dp,
            depth = 3.dp,
            blurRadius = 6.dp,
            surfaceColor = if (selected) {
                androidx.compose.ui.graphics.lerp(
                    neu.surfaceRecessed,
                    MaterialTheme.colorScheme.primary,
                    0.10f,
                )
            } else {
                neu.surfaceRecessed
            },
        )
    } else {
        Modifier.neuRaised(
            cornerRadius = 14.dp,
            elevation = 4.dp,
            blurRadius = 7.dp,
        )
    }

    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .then(chipModifier)
            .clip(RoundedCornerShape(14.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = MaterialTheme.colorScheme.primary),
                onClick = onClick,
            )
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            AnimatedVisibility(
                visible = selected,
                enter = scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)) + fadeIn(),
                exit = scaleOut() + fadeOut(),
            ) {
                NeuStatusLed(color = MaterialTheme.colorScheme.primary, size = 7.dp)
            }
            if (!selected && leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(15.dp),
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = labelColor,
            )
        }
    }
}

@Composable
private fun CustomDelayDialog(
    initialSeconds: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit,
) {
    val neu = LocalNeumorphicColors.current
    var minutesText by remember { mutableStateOf((initialSeconds / 60).toString()) }
    var secondsText by remember { mutableStateOf((initialSeconds % 60).toString()) }

    val minutes = minutesText.toIntOrNull()?.coerceIn(0, 60) ?: 0
    val seconds = secondsText.toIntOrNull()?.coerceIn(0, 59) ?: 0
    val totalSeconds = (minutes * 60 + seconds).coerceIn(10, 3600)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = neu.canvas,
        title = {
            Text(
                text = stringResource(R.string.delay_custom_dialog_title),
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                OutlinedTextField(
                    value = minutesText,
                    onValueChange = { input ->
                        if (input.length <= 2 && input.all { it.isDigit() }) {
                            minutesText = input
                        }
                    },
                    label = { Text(stringResource(R.string.delay_custom_minutes_label)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("custom_delay_minutes_input"),
                )
                OutlinedTextField(
                    value = secondsText,
                    onValueChange = { input ->
                        if (input.length <= 2 && input.all { it.isDigit() }) {
                            secondsText = input
                        }
                    },
                    label = { Text(stringResource(R.string.delay_custom_seconds_label)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("custom_delay_seconds_input"),
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(totalSeconds) },
                modifier = Modifier.testTag("custom_delay_confirm_button"),
            ) {
                Text(stringResource(R.string.dialog_apply))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.dialog_cancel))
            }
        },
    )
}

fun formatReadableTurkishDuration(totalSeconds: Int): String {
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return when {
        minutes > 0 && seconds > 0 -> "$minutes dk $seconds sn"
        minutes > 0 -> "$minutes dakika"
        else -> "$seconds saniye"
    }
}
