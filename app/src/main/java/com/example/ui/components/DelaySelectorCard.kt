package com.example.ui.components

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.SettingsRepository
import com.example.ui.theme.LocalNeumorphicColors
import kotlin.math.roundToInt

private data class DelayPreset(
    val seconds: Int,
    val label: String,
)

private data class ThresholdPreset(
    val percent: Int,
    val label: String?,
)

private val DELAY_PRESETS = listOf(
    DelayPreset(30, "30 sn"),
    DelayPreset(60, "1 dk"),
    DelayPreset(180, "3 dk"),
    DelayPreset(300, "5 dk"),
    DelayPreset(600, "10 dk"),
    DelayPreset(900, "15 dk"),
)

private val THRESHOLD_PRESETS = listOf(
    ThresholdPreset(0, null),
    ThresholdPreset(50, "%50"),
    ThresholdPreset(70, "%70"),
    ThresholdPreset(85, "%85"),
)

@Composable
fun DelaySelectorCard(
    selectedDelaySeconds: Int,
    selectedThresholdPercent: Int,
    onSelectDelay: (Int) -> Unit,
    onSelectThreshold: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val neu = LocalNeumorphicColors.current
    var showCustomDelayDialog by remember { mutableStateOf(false) }
    var showCustomThresholdDialog by remember { mutableStateOf(false) }

    val isDelayPreset = DELAY_PRESETS.any { it.seconds == selectedDelaySeconds }
    val isThresholdPreset = THRESHOLD_PRESETS.any { it.percent == selectedThresholdPercent }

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
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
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
                    Icon(
                        imageVector = Icons.Rounded.GraphicEq,
                        contentDescription = null,
                        tint = neu.thresholdAccent,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = stringResource(R.string.threshold_section_title),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }

                Box(
                    modifier = Modifier
                        .neuPressed(
                            cornerRadius = 10.dp,
                            depth = 2.dp,
                            blurRadius = 4.dp,
                            surfaceColor = androidx.compose.ui.graphics.lerp(
                                neu.surfaceRecessed,
                                neu.thresholdAccent,
                                0.12f,
                            ),
                        )
                        .padding(horizontal = 9.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = if (selectedThresholdPercent == 0) {
                            stringResource(R.string.threshold_current_zero)
                        } else {
                            stringResource(R.string.threshold_current_percent, selectedThresholdPercent)
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = neu.thresholdAccent,
                        modifier = Modifier.testTag("selected_threshold_text"),
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                THRESHOLD_PRESETS.forEach { preset ->
                    val label = preset.label ?: stringResource(R.string.threshold_zero_preset)
                    NeuGradientRuleChip(
                        label = label,
                        selected = selectedThresholdPercent == preset.percent,
                        gradStart = neu.thresholdAccent,
                        gradEnd = neu.thresholdGradEnd,
                        onClick = { onSelectThreshold(preset.percent) },
                        modifier = Modifier.testTag("threshold_chip_${preset.percent}"),
                    )
                }

                NeuGradientRuleChip(
                    label = if (!isThresholdPreset) {
                        "%$selectedThresholdPercent"
                    } else {
                        stringResource(R.string.delay_custom_button)
                    },
                    selected = !isThresholdPreset,
                    gradStart = neu.thresholdAccent,
                    gradEnd = neu.thresholdGradEnd,
                    leadingIcon = Icons.Rounded.Edit,
                    onClick = { showCustomThresholdDialog = true },
                    modifier = Modifier.testTag("threshold_chip_custom"),
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = neu.delayAccent,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = stringResource(R.string.delay_section_title),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }

                Box(
                    modifier = Modifier
                        .neuPressed(
                            cornerRadius = 10.dp,
                            depth = 2.dp,
                            blurRadius = 4.dp,
                            surfaceColor = androidx.compose.ui.graphics.lerp(
                                neu.surfaceRecessed,
                                neu.delayAccent,
                                0.12f,
                            ),
                        )
                        .padding(horizontal = 9.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = stringResource(
                            R.string.delay_current_format,
                            formatReadableTurkishDuration(selectedDelaySeconds),
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = neu.delayAccent,
                        modifier = Modifier.testTag("selected_delay_text"),
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DELAY_PRESETS.forEach { preset ->
                    NeuGradientRuleChip(
                        label = preset.label,
                        selected = selectedDelaySeconds == preset.seconds,
                        gradStart = neu.delayAccent,
                        gradEnd = neu.delayGradEnd,
                        onClick = { onSelectDelay(preset.seconds) },
                        modifier = Modifier.testTag("delay_chip_${preset.seconds}"),
                    )
                }

                NeuGradientRuleChip(
                    label = if (!isDelayPreset) {
                        formatReadableTurkishDuration(selectedDelaySeconds)
                    } else {
                        stringResource(R.string.delay_custom_button)
                    },
                    selected = !isDelayPreset,
                    gradStart = neu.delayAccent,
                    gradEnd = neu.delayGradEnd,
                    leadingIcon = Icons.Rounded.Edit,
                    onClick = { showCustomDelayDialog = true },
                    modifier = Modifier.testTag("delay_chip_custom"),
                )
            }
        }
    }

    if (showCustomDelayDialog) {
        CustomDelayDialog(
            initialSeconds = selectedDelaySeconds,
            onDismiss = { showCustomDelayDialog = false },
            onConfirm = { newSeconds ->
                onSelectDelay(newSeconds)
                showCustomDelayDialog = false
            },
        )
    }

    if (showCustomThresholdDialog) {
        CustomThresholdDialog(
            initialPercent = selectedThresholdPercent,
            accentColor = neu.thresholdAccent,
            onDismiss = { showCustomThresholdDialog = false },
            onConfirm = { newPercent ->
                onSelectThreshold(newPercent)
                showCustomThresholdDialog = false
            },
        )
    }
}

@Composable
private fun NeuGradientRuleChip(
    label: String,
    selected: Boolean,
    gradStart: Color,
    gradEnd: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val labelColor = if (selected) Color.White else MaterialTheme.colorScheme.onSurface

    val chipModifier = when {
        selected -> Modifier
            .neuRaised(
                cornerRadius = 14.dp,
                elevation = 3.dp,
                blurRadius = 8.dp,
                surfaceColor = gradEnd,
                accentBorder = gradEnd,
            )
            .clip(RoundedCornerShape(14.dp))
            .background(Brush.horizontalGradient(listOf(gradStart, gradEnd)))

        isPressed -> Modifier
            .neuPressed(cornerRadius = 14.dp, depth = 2.dp, blurRadius = 5.dp)
            .clip(RoundedCornerShape(14.dp))

        else -> Modifier
            .neuRaised(cornerRadius = 14.dp, elevation = 3.dp, blurRadius = 7.dp)
            .clip(RoundedCornerShape(14.dp))
    }

    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .then(chipModifier)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = if (selected) Color.White else gradStart),
                onClick = onClick,
            )
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            if (!selected && leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(14.dp),
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                color = labelColor,
            )
        }
    }
}

@Composable
private fun CustomThresholdDialog(
    initialPercent: Int,
    accentColor: Color,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit,
) {
    val neu = LocalNeumorphicColors.current
    var sliderValue by remember {
        mutableFloatStateOf(
            initialPercent.coerceIn(
                SettingsRepository.MIN_THRESHOLD_PERCENT,
                SettingsRepository.MAX_THRESHOLD_PERCENT,
            ).toFloat(),
        )
    }
    val selectedInt = (sliderValue.roundToInt() / 5 * 5).coerceIn(
        SettingsRepository.MIN_THRESHOLD_PERCENT,
        SettingsRepository.MAX_THRESHOLD_PERCENT,
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = neu.surfaceElevated,
        title = {
            Text(
                text = stringResource(R.string.threshold_custom_dialog_title),
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = stringResource(R.string.threshold_custom_dialog_desc),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = if (selectedInt == 0) {
                        stringResource(R.string.threshold_current_zero)
                    } else {
                        stringResource(R.string.threshold_current_percent, selectedInt)
                    },
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = accentColor,
                )
                Slider(
                    value = sliderValue,
                    onValueChange = { sliderValue = it },
                    valueRange = SettingsRepository.MIN_THRESHOLD_PERCENT.toFloat()..
                        SettingsRepository.MAX_THRESHOLD_PERCENT.toFloat(),
                    steps = 18,
                    colors = SliderDefaults.colors(
                        thumbColor = accentColor,
                        activeTrackColor = accentColor,
                    ),
                    modifier = Modifier.testTag("custom_threshold_slider"),
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(selectedInt) },
                modifier = Modifier.testTag("custom_threshold_confirm_button"),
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
        containerColor = neu.surfaceElevated,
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
