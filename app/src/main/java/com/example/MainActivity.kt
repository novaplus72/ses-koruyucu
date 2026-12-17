package com.example

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.MainScreen
import com.example.ui.MainViewModel
import com.example.ui.theme.SesKoruyucuTheme
import com.example.util.OemBackgroundHelper

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        volumeControlStream = android.media.AudioManager.STREAM_RING
        enableEdgeToEdge()

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val isDarkTheme = uiState.darkModeOverride ?: systemDark

            SesKoruyucuTheme(darkTheme = isDarkTheme) {
                val lifecycleOwner = LocalLifecycleOwner.current

                val notificationPermissionLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestPermission(),
                ) { _ ->
                    viewModel.refreshSystemStatus()
                }

                DisposableEffect(lifecycleOwner) {
                    val observer = LifecycleEventObserver { _, event ->
                        if (event == Lifecycle.Event.ON_RESUME) {
                            viewModel.refreshSystemStatus()
                        }
                    }
                    lifecycleOwner.lifecycle.addObserver(observer)
                    onDispose {
                        lifecycleOwner.lifecycle.removeObserver(observer)
                    }
                }

                MainScreen(
                    uiState = uiState,
                    isDarkTheme = isDarkTheme,
                    onToggleTheme = { viewModel.setDarkModeEnabled(!isDarkTheme) },
                    onToggleAutoRestore = viewModel::setAutoRestoreEnabled,
                    onToggleMonitorMedia = viewModel::setMonitorMediaEnabled,
                    onSelectDelay = viewModel::setDelaySeconds,
                    onSelectThreshold = viewModel::setThresholdPercent,
                    onCancelTimer = viewModel::cancelActiveTimer,
                    onSetRingVolume = viewModel::setRingVolume,
                    onSetNotificationVolume = viewModel::setNotificationVolume,
                    onSetMusicVolume = viewModel::setMusicVolume,
                    onSetAlarmVolume = viewModel::setAlarmVolume,
                    onOpenDndSettings = {
                        val intent = Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)
                        startActivity(intent)
                    },
                    onRequestNotificationPermission = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    },
                    onOpenBatterySettings = {
                        val intent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
                        startActivity(intent)
                    },
                    onOpenAutoStartSettings = {
                        OemBackgroundHelper.openAutoStartOrAppBatterySettings(this)
                    },
                    onDismissEventMessage = viewModel::dismissEventMessage,
                )
            }
        }
    }
}
