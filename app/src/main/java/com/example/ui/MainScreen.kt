package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.CountdownBanner
import com.example.ui.components.DelaySelectorCard
import com.example.ui.components.PermissionsSummaryCard
import com.example.ui.components.SetupGuideBottomSheet
import com.example.ui.components.VolumePanelCard
import com.example.ui.theme.DarkEmeraldSuccess
import com.example.ui.theme.DarkEmeraldSuccessContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.EmeraldSuccessContainer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    uiState: MainUiState,
    onToggleAutoRestore: (Boolean) -> Unit,
    onToggleMonitorMedia: (Boolean) -> Unit,
    onSelectDelay: (Int) -> Unit,
    onCancelTimer: () -> Unit,
    onSetRingVolume: (Int) -> Unit,
    onSetNotificationVolume: (Int) -> Unit,
    onSetMusicVolume: (Int) -> Unit,
    onOpenDndSettings: () -> Unit,
    onRequestNotificationPermission: () -> Unit,
    onOpenBatterySettings: () -> Unit,
    onOpenAutoStartSettings: () -> Unit,
    onDismissEventMessage: () -> Unit,
) {
    var showGuideSheet by remember { mutableStateOf(false) }

    val isDark = isSystemInDarkTheme()
    val statusBg = if (uiState.autoRestoreEnabled) {
        if (isDark) DarkEmeraldSuccessContainer else EmeraldSuccessContainer
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }
    val statusFg = if (uiState.autoRestoreEnabled) {
        if (isDark) DarkEmeraldSuccess else EmeraldSuccess
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                ),
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(34.dp),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.padding(6.dp),
                            )
                        }
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleLarge,
                        )
                    }
                },
                actions = {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = statusBg,
                        modifier = Modifier.testTag("monitoring_status_badge"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Spacer(
                                modifier = Modifier
                                    .size(7.dp)
                                    .background(statusFg, CircleShape),
                            )
                            Text(
                                text = if (uiState.autoRestoreEnabled) {
                                    stringResource(R.string.status_monitoring_active)
                                } else {
                                    stringResource(R.string.status_monitoring_paused)
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = statusFg,
                            )
                        }
                    }

                    IconButton(
                        onClick = { showGuideSheet = true },
                        modifier = Modifier
                            .padding(end = 4.dp)
                            .size(48.dp)
                            .testTag("setup_guide_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                            contentDescription = stringResource(R.string.setup_guide_title),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    AnimatedVisibility(visible = uiState.lastEventMessage != null) {
                        uiState.lastEventMessage?.let { message ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (uiState.lastEventIsError) {
                                    MaterialTheme.colorScheme.tertiaryContainer
                                } else {
                                    MaterialTheme.colorScheme.secondaryContainer
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("event_message_banner"),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 14.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = message,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (uiState.lastEventIsError) {
                                            MaterialTheme.colorScheme.onTertiaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.onSecondaryContainer
                                        },
                                        modifier = Modifier.weight(1f),
                                    )
                                    IconButton(
                                        onClick = onDismissEventMessage,
                                        modifier = Modifier.size(48.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Kapat",
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Kompakt Ana Kontrol Kartı
                item {
                    MasterToggleCard(
                        enabled = uiState.autoRestoreEnabled,
                        onToggle = onToggleAutoRestore,
                    )
                }

                // Canlı Geri Sayım Kartı (Yalnızca aktifken görünür)
                item {
                    CountdownBanner(
                        visible = uiState.isCountdownActive,
                        remainingSeconds = uiState.remainingSeconds,
                        totalSeconds = uiState.totalCountdownSeconds,
                        pendingRing = uiState.pendingRingRestore,
                        pendingNotif = uiState.pendingNotifRestore,
                        pendingMusic = uiState.pendingMusicRestore,
                        onCancelTimer = onCancelTimer,
                    )
                }

                // Birleşik Zil, Bildirim ve Medya Sesi Kartı
                item {
                    VolumePanelCard(
                        snapshot = uiState.volumeSnapshot,
                        monitorMediaEnabled = uiState.monitorMediaEnabled,
                        onToggleMonitorMedia = onToggleMonitorMedia,
                        onSetRingVolume = onSetRingVolume,
                        onSetNotificationVolume = onSetNotificationVolume,
                        onSetMusicVolume = onSetMusicVolume,
                    )
                }

                // Tek Satır Yatay Gecikme Süresi Seçici
                item {
                    DelaySelectorCard(
                        selectedDelaySeconds = uiState.delaySeconds,
                        onSelectDelay = onSelectDelay,
                    )
                }

                // Birleşik İzinler ve Rehber Kartı
                item {
                    PermissionsSummaryCard(
                        hasDndAccess = uiState.volumeSnapshot.hasNotificationPolicyAccess,
                        hasNotificationPermission = uiState.hasNotificationPermission,
                        isIgnoringBatteryOptimizations = uiState.isIgnoringBatteryOptimizations,
                        onOpenDndSettings = onOpenDndSettings,
                        onRequestNotificationPermission = onRequestNotificationPermission,
                        onOpenBatterySettings = onOpenBatterySettings,
                        onOpenSetupGuide = { showGuideSheet = true },
                        modifier = Modifier.padding(bottom = 12.dp),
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
private fun MasterToggleCard(
    enabled: Boolean,
    onToggle: (Boolean) -> Unit,
) {
    val gradientColors = if (enabled) {
        listOf(
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f),
        )
    } else {
        listOf(
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
            MaterialTheme.colorScheme.surface,
        )
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("master_toggle_card"),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(
            width = 1.dp,
            color = if (enabled) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
            } else {
                MaterialTheme.colorScheme.outlineVariant
            },
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(gradientColors))
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (enabled) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    },
                    modifier = Modifier.size(40.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = null,
                        tint = if (enabled) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.padding(9.dp),
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = stringResource(R.string.auto_restore_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = if (enabled) {
                            stringResource(R.string.idle_banner_active)
                        } else {
                            stringResource(R.string.idle_banner_disabled)
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Switch(
                checked = enabled,
                onCheckedChange = onToggle,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                    checkedTrackColor = MaterialTheme.colorScheme.primary,
                ),
                modifier = Modifier.testTag("auto_restore_switch"),
            )
        }
    }
}
