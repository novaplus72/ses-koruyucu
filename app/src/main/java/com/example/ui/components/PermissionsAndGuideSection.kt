package com.example.ui.components

import android.os.Build
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.LocalNeumorphicColors

@Composable
fun PermissionsSummaryCard(
    hasDndAccess: Boolean,
    hasNotificationPermission: Boolean,
    isIgnoringBatteryOptimizations: Boolean,
    onOpenDndSettings: () -> Unit,
    onRequestNotificationPermission: () -> Unit,
    onOpenBatterySettings: () -> Unit,
    onOpenSetupGuide: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val neu = LocalNeumorphicColors.current
    val needsNotifCheck = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
    val missingCount = listOf(
        !hasDndAccess,
        needsNotifCheck && !hasNotificationPermission,
        !isIgnoringBatteryOptimizations,
    ).count { it }

    var expanded by remember(missingCount) { mutableStateOf(missingCount > 0) }
    val summaryFg = if (missingCount == 0) neu.successAccent else neu.warningAccent

    NeuCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("permissions_summary_card"),
        cornerRadius = 22.dp,
        elevation = 6.dp,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            val toggleInteraction = remember { MutableInteractionSource() }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .clickable(
                        interactionSource = toggleInteraction,
                        indication = ripple(color = MaterialTheme.colorScheme.primary),
                        onClick = { expanded = !expanded },
                    )
                    .padding(horizontal = 14.dp, vertical = 10.dp)
                    .testTag("permissions_expand_toggle"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(R.string.permissions_section_title),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .neuPressed(
                                cornerRadius = 10.dp,
                                depth = 2.dp,
                                blurRadius = 4.dp,
                            )
                            .padding(horizontal = 9.dp, vertical = 4.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            NeuStatusLed(color = summaryFg, size = 6.dp)
                            Text(
                                text = if (missingCount == 0) {
                                    stringResource(R.string.permissions_all_ready)
                                } else {
                                    stringResource(R.string.permissions_missing_count, missingCount)
                                },
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = summaryFg,
                            )
                        }
                    }
                    Icon(
                        imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 14.dp, bottom = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    PermissionCompactRow(
                        icon = Icons.Rounded.DoNotDisturbOn,
                        title = stringResource(R.string.perm_dnd_title),
                        description = stringResource(R.string.perm_dnd_desc),
                        isGranted = hasDndAccess,
                        isRecommendedOnly = false,
                        accentColor = neu.ringAccent,
                        actionLabel = stringResource(R.string.perm_dnd_action),
                        onActionClick = onOpenDndSettings,
                        testTag = "permission_dnd_card",
                    )

                    if (needsNotifCheck) {
                        PermissionCompactRow(
                            icon = Icons.Rounded.Notifications,
                            title = stringResource(R.string.perm_notif_title),
                            description = stringResource(R.string.perm_notif_desc),
                            isGranted = hasNotificationPermission,
                            isRecommendedOnly = false,
                            accentColor = neu.notificationAccent,
                            actionLabel = stringResource(R.string.perm_notif_action),
                            onActionClick = onRequestNotificationPermission,
                            testTag = "permission_notification_card",
                        )
                    }

                    PermissionCompactRow(
                        icon = Icons.Rounded.BatteryChargingFull,
                        title = stringResource(R.string.perm_battery_title),
                        description = if (isIgnoringBatteryOptimizations) {
                            stringResource(R.string.perm_battery_granted_desc)
                        } else {
                            stringResource(R.string.perm_battery_desc)
                        },
                        isGranted = isIgnoringBatteryOptimizations,
                        isRecommendedOnly = true,
                        accentColor = neu.mediaAccent,
                        actionLabel = stringResource(R.string.perm_battery_action),
                        onActionClick = onOpenBatterySettings,
                        testTag = "permission_battery_card",
                    )
                }
            }

            val guideInteraction = remember { MutableInteractionSource() }
            val guidePressed by guideInteraction.collectIsPressedAsState()
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 14.dp, bottom = 12.dp)
                    .heightIn(min = 48.dp)
                    .then(
                        if (guidePressed) {
                            Modifier.neuPressed(cornerRadius = 13.dp, depth = 3.dp, blurRadius = 5.dp)
                        } else {
                            Modifier.neuRaised(
                                cornerRadius = 13.dp,
                                elevation = 4.dp,
                                blurRadius = 7.dp,
                                accentBorder = MaterialTheme.colorScheme.primary,
                            )
                        },
                    )
                    .clip(RoundedCornerShape(13.dp))
                    .clickable(
                        interactionSource = guideInteraction,
                        indication = ripple(color = MaterialTheme.colorScheme.primary),
                        onClick = onOpenSetupGuide,
                    )
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .testTag("setup_guide_row_button"),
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
                            imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = stringResource(R.string.setup_guide_title),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun PermissionCompactRow(
    icon: ImageVector,
    title: String,
    description: String,
    isGranted: Boolean,
    isRecommendedOnly: Boolean,
    accentColor: Color,
    actionLabel: String,
    onActionClick: () -> Unit,
    testTag: String,
) {
    val neu = LocalNeumorphicColors.current
    val statusFg: Color = when {
        isGranted -> neu.successAccent
        isRecommendedOnly -> neu.warningAccent
        else -> MaterialTheme.colorScheme.tertiary
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .neuPressed(
                cornerRadius = 14.dp,
                depth = 3.dp,
                blurRadius = 5.dp,
            )
            .padding(10.dp)
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .neuRaised(
                        cornerRadius = 9.dp,
                        elevation = 2.dp,
                        blurRadius = 5.dp,
                        surfaceColor = androidx.compose.ui.graphics.lerp(
                            neu.surfaceElevated,
                            if (isGranted) statusFg else accentColor,
                            0.12f,
                        ),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isGranted) statusFg else accentColor,
                    modifier = Modifier.size(16.dp),
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(1.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            if (isGranted) {
                Box(
                    modifier = Modifier
                        .neuRaised(
                            cornerRadius = 9.dp,
                            elevation = 2.dp,
                            blurRadius = 4.dp,
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = statusFg,
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = stringResource(R.string.permission_granted),
                            style = MaterialTheme.typography.labelSmall,
                            color = statusFg,
                        )
                    }
                }
            } else {
                val actionInteraction = remember { MutableInteractionSource() }
                val actionPressed by actionInteraction.collectIsPressedAsState()
                val actionBg = androidx.compose.ui.graphics.lerp(neu.surfaceElevated, statusFg, 0.12f)

                Box(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .then(
                            if (actionPressed) {
                                Modifier.neuPressed(
                                    cornerRadius = 12.dp,
                                    depth = 3.dp,
                                    blurRadius = 5.dp,
                                    surfaceColor = actionBg,
                                )
                            } else {
                                Modifier.neuRaised(
                                    cornerRadius = 12.dp,
                                    elevation = 3.dp,
                                    blurRadius = 6.dp,
                                    surfaceColor = actionBg,
                                    accentBorder = statusFg,
                                )
                            },
                        )
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(
                            interactionSource = actionInteraction,
                            indication = ripple(color = statusFg),
                            onClick = onActionClick,
                        )
                        .padding(horizontal = 11.dp)
                        .testTag("${testTag}_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = statusFg,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = actionLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = statusFg,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SetupGuideBottomSheet(
    onOpenAutoStartSettings: () -> Unit,
    onDismiss: () -> Unit,
) {
    val neu = LocalNeumorphicColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = neu.surfaceElevated,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(start = 18.dp, end = 18.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.setup_guide_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            GuideStepItem(
                title = stringResource(R.string.setup_step_1_title),
                body = stringResource(R.string.setup_step_1_desc),
            )
            GuideStepItem(
                title = stringResource(R.string.setup_step_2_title),
                body = stringResource(R.string.setup_step_2_desc),
            )
            GuideStepItem(
                title = stringResource(R.string.setup_step_3_title),
                body = stringResource(R.string.setup_step_3_desc),
            )

            val autoStartInteraction = remember { MutableInteractionSource() }
            val autoStartPressed by autoStartInteraction.collectIsPressedAsState()
            val autoStartBg = androidx.compose.ui.graphics.lerp(
                neu.surfaceElevated,
                MaterialTheme.colorScheme.primary,
                0.10f,
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .then(
                        if (autoStartPressed) {
                            Modifier.neuPressed(
                                cornerRadius = 14.dp,
                                depth = 3.dp,
                                blurRadius = 5.dp,
                                surfaceColor = autoStartBg,
                            )
                        } else {
                            Modifier.neuRaised(
                                cornerRadius = 14.dp,
                                elevation = 4.dp,
                                blurRadius = 8.dp,
                                surfaceColor = autoStartBg,
                                accentBorder = MaterialTheme.colorScheme.primary,
                            )
                        },
                    )
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(
                        interactionSource = autoStartInteraction,
                        indication = ripple(color = MaterialTheme.colorScheme.primary),
                        onClick = onOpenAutoStartSettings,
                    )
                    .padding(horizontal = 14.dp, vertical = 10.dp)
                    .testTag("oem_autostart_settings_button"),
                contentAlignment = Alignment.Center,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.BatteryChargingFull,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.perm_autostart_action),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }

            GuideStepItem(
                title = stringResource(R.string.setup_step_4_title),
                body = stringResource(R.string.setup_step_4_desc),
            )
        }
    }
}

@Composable
private fun GuideStepItem(
    title: String,
    body: String,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .neuPressed(
                cornerRadius = 14.dp,
                depth = 3.dp,
                blurRadius = 5.dp,
            )
            .padding(12.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
