package com.example.ui.components

import android.os.Build
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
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

    val summaryFg = if (missingCount == 0) neu.successAccent else neu.warningAccent

    NeuCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("permissions_summary_card"),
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
                Text(
                    text = stringResource(R.string.permissions_section_title),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier
                        .neuPressed(
                            cornerRadius = 11.dp,
                            depth = 2.dp,
                            blurRadius = 4.dp,
                            surfaceColor = androidx.compose.ui.graphics.lerp(
                                neu.surfaceRecessed,
                                summaryFg,
                                0.12f,
                            ),
                        )
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                ) {
                    NeuStatusLed(color = summaryFg, size = 6.dp)
                    Text(
                        text = if (missingCount == 0) {
                            stringResource(R.string.permissions_all_ready)
                        } else {
                            stringResource(R.string.permissions_missing_count, missingCount)
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = summaryFg,
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))

            PermissionCleanRow(
                icon = Icons.Rounded.DoNotDisturbOn,
                title = stringResource(R.string.perm_dnd_title),
                description = stringResource(R.string.perm_dnd_desc),
                isGranted = hasDndAccess,
                isRecommendedOnly = false,
                gradStart = neu.ringAccent,
                gradEnd = neu.ringGradEnd,
                actionLabel = stringResource(R.string.perm_dnd_action),
                onActionClick = onOpenDndSettings,
                testTag = "permission_dnd_card",
            )

            if (needsNotifCheck) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                PermissionCleanRow(
                    icon = Icons.Rounded.Notifications,
                    title = stringResource(R.string.perm_notif_title),
                    description = stringResource(R.string.perm_notif_desc),
                    isGranted = hasNotificationPermission,
                    isRecommendedOnly = false,
                    gradStart = neu.notificationAccent,
                    gradEnd = neu.notificationGradEnd,
                    actionLabel = stringResource(R.string.perm_notif_action),
                    onActionClick = onRequestNotificationPermission,
                    testTag = "permission_notification_card",
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))

            PermissionCleanRow(
                icon = Icons.Rounded.BatteryChargingFull,
                title = stringResource(R.string.perm_battery_title),
                description = if (isIgnoringBatteryOptimizations) {
                    stringResource(R.string.perm_battery_granted_desc)
                } else {
                    stringResource(R.string.perm_battery_desc)
                },
                isGranted = isIgnoringBatteryOptimizations,
                isRecommendedOnly = true,
                gradStart = neu.mediaAccent,
                gradEnd = neu.mediaGradEnd,
                actionLabel = stringResource(R.string.perm_battery_action),
                onActionClick = onOpenBatterySettings,
                testTag = "permission_battery_card",
            )

            val guideInteraction = remember { MutableInteractionSource() }
            val guidePressed by guideInteraction.collectIsPressedAsState()
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .then(
                        if (guidePressed) {
                            Modifier.neuPressed(cornerRadius = 14.dp, depth = 3.dp, blurRadius = 5.dp)
                        } else {
                            Modifier.neuRaised(
                                cornerRadius = 14.dp,
                                elevation = 4.dp,
                                blurRadius = 9.dp,
                                accentBorder = neu.primaryGradStart,
                            )
                        },
                    )
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(
                        interactionSource = guideInteraction,
                        indication = ripple(color = neu.primaryGradStart),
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
                            tint = neu.primaryGradStart,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = stringResource(R.string.setup_guide_title),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = neu.primaryGradStart,
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = neu.primaryGradStart,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun PermissionCleanRow(
    icon: ImageVector,
    title: String,
    description: String,
    isGranted: Boolean,
    isRecommendedOnly: Boolean,
    gradStart: Color,
    gradEnd: Color,
    actionLabel: String,
    onActionClick: () -> Unit,
    testTag: String,
) {
    val neu = LocalNeumorphicColors.current
    val statusStart: Color = when {
        isGranted -> neu.successGradStart
        isRecommendedOnly -> neu.thresholdAccent
        else -> MaterialTheme.colorScheme.tertiary
    }
    val statusEnd: Color = when {
        isGranted -> neu.successGradEnd
        isRecommendedOnly -> neu.thresholdGradEnd
        else -> neu.alarmGradEnd
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .neuRaised(
                    cornerRadius = 11.dp,
                    elevation = 3.dp,
                    blurRadius = 6.dp,
                    surfaceColor = if (isGranted) statusEnd else gradEnd,
                    accentBorder = if (isGranted) statusEnd else gradEnd,
                )
                .clip(RoundedCornerShape(11.dp))
                .background(
                    Brush.linearGradient(
                        if (isGranted) listOf(statusStart, statusEnd) else listOf(gradStart, gradEnd),
                    ),
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(17.dp),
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
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .neuPressed(
                        cornerRadius = 9.dp,
                        depth = 2.dp,
                        blurRadius = 4.dp,
                        surfaceColor = androidx.compose.ui.graphics.lerp(
                            neu.surfaceRecessed,
                            statusStart,
                            0.12f,
                        ),
                    )
                    .padding(horizontal = 9.dp, vertical = 4.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = statusStart,
                    modifier = Modifier.size(13.dp),
                )
                Text(
                    text = stringResource(R.string.permission_granted),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = statusStart,
                )
            }
        } else {
            val actionInteraction = remember { MutableInteractionSource() }
            Box(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .neuRaised(
                        cornerRadius = 13.dp,
                        elevation = 3.dp,
                        blurRadius = 7.dp,
                        surfaceColor = statusEnd,
                        accentBorder = statusEnd,
                    )
                    .clip(RoundedCornerShape(13.dp))
                    .background(Brush.horizontalGradient(listOf(statusStart, statusEnd)))
                    .clickable(
                        interactionSource = actionInteraction,
                        indication = ripple(color = Color.White),
                        onClick = onActionClick,
                    )
                    .padding(horizontal = 12.dp)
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
                        tint = Color.White,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = actionLabel,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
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

            NeuGradientActionButton(
                onClick = onOpenAutoStartSettings,
                gradStart = neu.primaryGradStart,
                gradEnd = neu.primaryGradEnd,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("oem_autostart_settings_button"),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.BatteryChargingFull,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.perm_autostart_action),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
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
