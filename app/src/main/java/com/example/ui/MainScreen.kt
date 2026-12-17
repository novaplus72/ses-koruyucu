package com.example.ui

import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.CountdownBanner
import com.example.ui.components.DelaySelectorCard
import com.example.ui.components.MainTab
import com.example.ui.components.NeuBottomNavBar
import com.example.ui.components.NeuCard
import com.example.ui.components.NeuCircleIconButton
import com.example.ui.components.NeuSideNavigationRail
import com.example.ui.components.NeuStatusLed
import com.example.ui.components.NeuTactileSwitch
import com.example.ui.components.PermissionsSummaryCard
import com.example.ui.components.SetupGuideBottomSheet
import com.example.ui.components.VolumePanelCard
import com.example.ui.components.formatReadableTurkishDuration
import com.example.ui.components.neuPressed
import com.example.ui.components.neuRaised
import com.example.ui.theme.LocalNeumorphicColors

@Composable
fun MainScreen(
    uiState: MainUiState,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onToggleAutoRestore: (Boolean) -> Unit,
    onToggleMonitorMedia: (Boolean) -> Unit,
    onSelectDelay: (Int) -> Unit,
    onSelectThreshold: (Int) -> Unit,
    onCancelTimer: () -> Unit,
    onSetRingVolume: (Int) -> Unit,
    onSetNotificationVolume: (Int) -> Unit,
    onSetMusicVolume: (Int) -> Unit,
    onSetAlarmVolume: (Int) -> Unit,
    onOpenDndSettings: () -> Unit,
    onRequestNotificationPermission: () -> Unit,
    onOpenBatterySettings: () -> Unit,
    onOpenAutoStartSettings: () -> Unit,
    onDismissEventMessage: () -> Unit,
) {
    var selectedTab by rememberSaveable { mutableStateOf(MainTab.CONTROL) }
    var showGuideSheet by remember { mutableStateOf(false) }
    val neu = LocalNeumorphicColors.current

    val needsNotifCheck = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
    val missingPermissionsCount = listOf(
        !uiState.volumeSnapshot.hasNotificationPolicyAccess,
        needsNotifCheck && !uiState.hasNotificationPermission,
        !uiState.isIgnoringBatteryOptimizations,
    ).count { it }

    BackHandler(enabled = selectedTab != MainTab.CONTROL) {
        selectedTab = MainTab.CONTROL
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = neu.canvas,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { _ ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
            contentAlignment = Alignment.TopCenter,
        ) {
            val isExpandedScreen = maxWidth >= 840.dp

            if (isExpandedScreen) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    NeuSideNavigationRail(
                        selectedTab = selectedTab,
                        missingPermissionsCount = missingPermissionsCount,
                        onSelectTab = { selectedTab = it },
                    )
                    MainScreenTabContent(
                        selectedTab = selectedTab,
                        uiState = uiState,
                        isDarkTheme = isDarkTheme,
                        missingPermissionsCount = missingPermissionsCount,
                        onToggleTheme = onToggleTheme,
                        onNavigateToSettings = { selectedTab = MainTab.SETTINGS },
                        onOpenGuide = { showGuideSheet = true },
                        onToggleAutoRestore = onToggleAutoRestore,
                        onToggleMonitorMedia = onToggleMonitorMedia,
                        onSelectDelay = onSelectDelay,
                        onSelectThreshold = onSelectThreshold,
                        onCancelTimer = onCancelTimer,
                        onSetRingVolume = onSetRingVolume,
                        onSetNotificationVolume = onSetNotificationVolume,
                        onSetMusicVolume = onSetMusicVolume,
                        onSetAlarmVolume = onSetAlarmVolume,
                        onOpenDndSettings = onOpenDndSettings,
                        onRequestNotificationPermission = onRequestNotificationPermission,
                        onOpenBatterySettings = onOpenBatterySettings,
                        onDismissEventMessage = onDismissEventMessage,
                        modifier = Modifier.weight(1f),
                    )
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    MainScreenTabContent(
                        selectedTab = selectedTab,
                        uiState = uiState,
                        isDarkTheme = isDarkTheme,
                        missingPermissionsCount = missingPermissionsCount,
                        onToggleTheme = onToggleTheme,
                        onNavigateToSettings = { selectedTab = MainTab.SETTINGS },
                        onOpenGuide = { showGuideSheet = true },
                        onToggleAutoRestore = onToggleAutoRestore,
                        onToggleMonitorMedia = onToggleMonitorMedia,
                        onSelectDelay = onSelectDelay,
                        onSelectThreshold = onSelectThreshold,
                        onCancelTimer = onCancelTimer,
                        onSetRingVolume = onSetRingVolume,
                        onSetNotificationVolume = onSetNotificationVolume,
                        onSetMusicVolume = onSetMusicVolume,
                        onSetAlarmVolume = onSetAlarmVolume,
                        onOpenDndSettings = onOpenDndSettings,
                        onRequestNotificationPermission = onRequestNotificationPermission,
                        onOpenBatterySettings = onOpenBatterySettings,
                        onDismissEventMessage = onDismissEventMessage,
                        modifier = Modifier
                            .weight(1f)
                            .widthIn(max = 680.dp)
                            .fillMaxWidth(),
                    )

                    NeuBottomNavBar(
                        selectedTab = selectedTab,
                        missingPermissionsCount = missingPermissionsCount,
                        onSelectTab = { selectedTab = it },
                        modifier = Modifier
                            .widthIn(max = 680.dp)
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 10.dp),
                    )
                }
            }
        }
    }

    if (showGuideSheet) {
        SetupGuideBottomSheet(
            onOpenAutoStartSettings = onOpenAutoStartSettings,
            onDismiss = { showGuideSheet = false },
        )
    }
}

@Composable
private fun MainScreenTabContent(
    selectedTab: MainTab,
    uiState: MainUiState,
    isDarkTheme: Boolean,
    missingPermissionsCount: Int,
    onToggleTheme: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onOpenGuide: () -> Unit,
    onToggleAutoRestore: (Boolean) -> Unit,
    onToggleMonitorMedia: (Boolean) -> Unit,
    onSelectDelay: (Int) -> Unit,
    onSelectThreshold: (Int) -> Unit,
    onCancelTimer: () -> Unit,
    onSetRingVolume: (Int) -> Unit,
    onSetNotificationVolume: (Int) -> Unit,
    onSetMusicVolume: (Int) -> Unit,
    onSetAlarmVolume: (Int) -> Unit,
    onOpenDndSettings: () -> Unit,
    onRequestNotificationPermission: () -> Unit,
    onOpenBatterySettings: () -> Unit,
    onDismissEventMessage: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxHeight(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            NeuTopHeader(
                isDarkTheme = isDarkTheme,
                onToggleTheme = onToggleTheme,
            )
        }

        uiState.lastEventMessage?.let { message ->
            item {
                val msgAccent = if (uiState.lastEventIsError) {
                    MaterialTheme.colorScheme.tertiary
                } else {
                    MaterialTheme.colorScheme.primary
                }
                NeuCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("event_message_banner"),
                    cornerRadius = 18.dp,
                    elevation = 5.dp,
                    accentGlow = msgAccent,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 14.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        NeuStatusLed(color = msgAccent, size = 7.dp)
                        Text(
                            text = message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                        NeuCircleIconButton(
                            onClick = onDismissEventMessage,
                            size = 48.dp,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.dialog_close),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
        }

        when (selectedTab) {
            MainTab.CONTROL -> {
                item {
                    NeuMasterPowerBar(
                        enabled = uiState.autoRestoreEnabled,
                        thresholdPercent = uiState.thresholdPercent,
                        delaySeconds = uiState.delaySeconds,
                        onToggle = onToggleAutoRestore,
                        onRuleClick = onNavigateToSettings,
                    )
                }

                if (uiState.isCountdownActive) {
                    item {
                        CountdownBanner(
                            visible = true,
                            remainingSeconds = uiState.remainingSeconds,
                            totalSeconds = uiState.totalCountdownSeconds,
                            pendingRing = uiState.pendingRingRestore,
                            pendingNotif = uiState.pendingNotifRestore,
                            pendingMusic = uiState.pendingMusicRestore,
                            pendingAlarm = uiState.pendingAlarmRestore,
                            onCancelTimer = onCancelTimer,
                        )
                    }
                }

                if (missingPermissionsCount > 0) {
                    item {
                        MissingPermissionsStrip(
                            missingCount = missingPermissionsCount,
                            onClick = onNavigateToSettings,
                        )
                    }
                }

                item {
                    VolumePanelCard(
                        snapshot = uiState.volumeSnapshot,
                        thresholdPercent = uiState.thresholdPercent,
                        monitorMediaEnabled = uiState.monitorMediaEnabled,
                        onToggleMonitorMedia = onToggleMonitorMedia,
                        onSetRingVolume = onSetRingVolume,
                        onSetNotificationVolume = onSetNotificationVolume,
                        onSetMusicVolume = onSetMusicVolume,
                        onSetAlarmVolume = onSetAlarmVolume,
                        modifier = Modifier.padding(bottom = 6.dp),
                    )
                }
            }

            MainTab.SETTINGS -> {
                item {
                    DelaySelectorCard(
                        selectedDelaySeconds = uiState.delaySeconds,
                        selectedThresholdPercent = uiState.thresholdPercent,
                        onSelectDelay = onSelectDelay,
                        onSelectThreshold = onSelectThreshold,
                    )
                }

                item {
                    PermissionsSummaryCard(
                        hasDndAccess = uiState.volumeSnapshot.hasNotificationPolicyAccess,
                        hasNotificationPermission = uiState.hasNotificationPermission,
                        isIgnoringBatteryOptimizations = uiState.isIgnoringBatteryOptimizations,
                        onOpenDndSettings = onOpenDndSettings,
                        onRequestNotificationPermission = onRequestNotificationPermission,
                        onOpenBatterySettings = onOpenBatterySettings,
                        onOpenSetupGuide = onOpenGuide,
                        modifier = Modifier.padding(bottom = 6.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun NeuTopHeader(
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
) {
    val neu = LocalNeumorphicColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .neuRaised(
                        cornerRadius = 13.dp,
                        elevation = 5.dp,
                        blurRadius = 10.dp,
                        surfaceColor = neu.primaryGradEnd,
                        accentBorder = neu.primaryGradEnd,
                    )
                    .clip(RoundedCornerShape(13.dp))
                    .background(Brush.linearGradient(listOf(neu.primaryGradStart, neu.primaryGradEnd))),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(21.dp),
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = stringResource(R.string.neu_header_subtitle),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        val themeAccent = if (isDarkTheme) neu.thresholdAccent else neu.primaryGradStart
        NeuCircleIconButton(
            onClick = onToggleTheme,
            size = 48.dp,
            tintGlow = themeAccent,
            modifier = Modifier.testTag("theme_toggle_button"),
        ) {
            Icon(
                imageVector = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                contentDescription = stringResource(
                    if (isDarkTheme) R.string.theme_switch_to_light else R.string.theme_switch_to_dark,
                ),
                tint = themeAccent,
                modifier = Modifier.size(21.dp),
            )
        }
    }
}

@Composable
private fun NeuMasterPowerBar(
    enabled: Boolean,
    thresholdPercent: Int,
    delaySeconds: Int,
    onToggle: (Boolean) -> Unit,
    onRuleClick: () -> Unit,
) {
    val neu = LocalNeumorphicColors.current
    val activeGlow = if (enabled) neu.primaryGradStart else null
    val readableDelay = formatReadableTurkishDuration(delaySeconds)

    NeuCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("master_toggle_card"),
        cornerRadius = 24.dp,
        elevation = 7.dp,
        accentGlow = activeGlow,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    NeuStatusLed(
                        color = if (enabled) {
                            neu.successAccent
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                        },
                        size = 7.dp,
                    )
                    Text(
                        text = stringResource(R.string.auto_restore_title),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                Text(
                    text = when {
                        !enabled -> stringResource(R.string.idle_banner_disabled)
                        thresholdPercent == 0 -> stringResource(R.string.idle_banner_active_zero, readableDelay)
                        else -> stringResource(R.string.idle_banner_active, thresholdPercent, readableDelay)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onRuleClick)
                        .padding(vertical = 2.dp)
                        .testTag("rule_summary_shortcut"),
                    contentAlignment = Alignment.CenterStart,
                ) {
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
                            text = if (thresholdPercent == 0) {
                                stringResource(R.string.neu_rule_summary_zero_pill, readableDelay)
                            } else {
                                stringResource(R.string.neu_rule_summary_pill, thresholdPercent, readableDelay)
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = neu.thresholdAccent,
                        )
                    }
                }
            }

            NeuTactileSwitch(
                checked = enabled,
                onCheckedChange = onToggle,
                activeLabel = stringResource(R.string.switch_state_on),
                inactiveLabel = stringResource(R.string.switch_state_off),
                modifier = Modifier.testTag("auto_restore_switch"),
            )
        }
    }
}

@Composable
private fun MissingPermissionsStrip(
    missingCount: Int,
    onClick: () -> Unit,
) {
    val neu = LocalNeumorphicColors.current
    val warning = neu.warningAccent
    NeuCard(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("missing_permissions_strip"),
        cornerRadius = 18.dp,
        elevation = 5.dp,
        accentGlow = warning,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.WarningAmber,
                contentDescription = null,
                tint = warning,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = stringResource(R.string.settings_missing_perms_banner, missingCount),
                style = MaterialTheme.typography.labelLarge,
                color = warning,
                modifier = Modifier.weight(1f),
            )
        }
    }
}
