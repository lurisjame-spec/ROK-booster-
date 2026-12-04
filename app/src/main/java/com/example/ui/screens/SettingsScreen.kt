package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoMode
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.ui.components.GlassBadge
import com.example.ui.components.PermissionStatusRow
import com.example.ui.components.SectionHeader
import com.example.ui.components.TacticalCard
import com.example.ui.components.TransparencyNoticeCard
import com.example.ui.theme.BurnishedBronze
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.EmeraldOptimal
import com.example.ui.theme.GlassBorderSoft
import com.example.ui.theme.GlassDivider
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PlatinumIvory
import com.example.viewmodel.BoosterUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SettingsScreen(
    uiState: BoosterUiState,
    onToggleAutoGameMode: (Boolean) -> Unit,
    onToggleDndOnBoost: (Boolean) -> Unit,
    onToggleBrightnessLock: (Boolean) -> Unit,
    onToggleWifiLowLatency: (Boolean) -> Unit,
    onToggleKeepScreenAwake: (Boolean) -> Unit,
    onToggleLockRotation: (Boolean) -> Unit,
    onToggleRestoreOnExit: (Boolean) -> Unit,
    onGrantUsageAccess: () -> Unit,
    onGrantDndAccess: () -> Unit,
    onGrantWriteSettings: () -> Unit,
    onOpenXiaomiGameTurbo: () -> Unit,
    onOpenDisplaySettings: () -> Unit,
    onClearHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    val config = uiState.rokConfig
    val perms = uiState.permissions

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted ->
            if (granted) onToggleAutoGameMode(true)
        }
    )

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "CONCIERGE & SYSTEM",
                        style = MaterialTheme.typography.labelSmall,
                        color = ChampagneGold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Settings",
                        style = MaterialTheme.typography.headlineMedium,
                        color = PlatinumIvory
                    )
                }
            }

            // 1. Automatic Game Mode Controls
            item {
                TacticalCard(glowAccent = ChampagneGold) {
                    SectionHeader(
                        title = "Automatic Game Mode",
                        subtitle = "Auto-boost when launching games & restore on exit",
                        icon = Icons.Rounded.AutoMode,
                        accentColor = if (config.autoGameModeEnabled) EmeraldOptimal else ChampagneGold,
                        trailing = {
                            Switch(
                                checked = config.autoGameModeEnabled,
                                onCheckedChange = { enable ->
                                    if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !perms.hasPostNotifications) {
                                        notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    } else {
                                        onToggleAutoGameMode(enable)
                                    }
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = ObsidianBg,
                                    checkedTrackColor = ChampagneGold
                                ),
                                modifier = Modifier.testTag("auto_game_mode_switch")
                            )
                        }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    SettingSwitchRow(
                        title = "Do Not Disturb on Boost",
                        subtitle = "Silence distracting alerts during KvK & matches",
                        checked = config.enableDndOnBoost,
                        testTag = "toggle_dnd_boost",
                        onCheckedChange = onToggleDndOnBoost
                    )
                    SettingSwitchRow(
                        title = "Wi-Fi Low-Latency Lock",
                        subtitle = "Holds Android WIFI_MODE_FULL_LOW_LATENCY during boost",
                        checked = config.wifiLowLatencyOnBoost,
                        testTag = "toggle_wifi_low_latency",
                        onCheckedChange = onToggleWifiLowLatency
                    )
                    SettingSwitchRow(
                        title = "Apply Profile Brightness",
                        subtitle = "Locks display brightness to profile target",
                        checked = config.lockBrightnessOnBoost,
                        testTag = "toggle_brightness_lock",
                        onCheckedChange = onToggleBrightnessLock
                    )
                    SettingSwitchRow(
                        title = "Extend Screen Timeout (30m)",
                        subtitle = "Prevents display sleep during long KvK rallies",
                        checked = config.keepScreenAwakeOnBoost,
                        testTag = "toggle_keep_screen_awake",
                        onCheckedChange = onToggleKeepScreenAwake
                    )
                    SettingSwitchRow(
                        title = "Lock Screen Rotation",
                        subtitle = "Freezes orientation while Gaming Mode is engaged",
                        checked = config.lockRotationOnBoost,
                        testTag = "toggle_lock_rotation",
                        onCheckedChange = onToggleLockRotation
                    )
                    SettingSwitchRow(
                        title = "Restore Settings on Exit",
                        subtitle = "Reverts DND, Wi-Fi lock, timeout & brightness on exit",
                        checked = config.restoreOnExit,
                        testTag = "toggle_restore_exit",
                        onCheckedChange = onToggleRestoreOnExit
                    )
                }
            }

            // 2. Permissions Readiness
            item {
                TacticalCard {
                    SectionHeader(
                        title = "Android Permissions",
                        subtitle = "No Root required — least-privilege access",
                        icon = Icons.Rounded.Security,
                        accentColor = PlatinumIvory
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    PermissionStatusRow(
                        title = "Usage Access",
                        description = "Detects game launches, playtime & app cache sizes",
                        isGranted = perms.hasUsageAccess,
                        testTag = "grant_usage_access_button",
                        onGrantClick = onGrantUsageAccess
                    )
                    HorizontalDivider(color = GlassDivider)
                    PermissionStatusRow(
                        title = "Do Not Disturb Access",
                        description = "Toggles Priority Gaming Focus & restores on exit",
                        isGranted = perms.hasDndAccess,
                        testTag = "grant_dnd_access_button",
                        onGrantClick = onGrantDndAccess
                    )
                    HorizontalDivider(color = GlassDivider)
                    PermissionStatusRow(
                        title = "Modify System Settings",
                        description = "Optional: applies & restores brightness, 30m timeout & rotation",
                        isGranted = perms.hasWriteSettings,
                        testTag = "grant_write_settings_button",
                        onGrantClick = onGrantWriteSettings
                    )
                }
            }

            // 3. Xiaomi 14 & HyperOS Optimization
            item {
                TacticalCard(glowAccent = BurnishedBronze) {
                    SectionHeader(
                        title = if (uiState.telemetry.isXiaomiDevice) {
                            "Xiaomi / HyperOS Tuning"
                        } else {
                            "Xiaomi 14 & HyperOS Guide"
                        },
                        subtitle = uiState.telemetry.miuiOrHyperOsVersion
                            ?: "Snapdragon 8 Gen 3 & LTPO 120Hz tips",
                        icon = Icons.Rounded.PhoneAndroid,
                        accentColor = BurnishedBronze
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "• HyperOS Battery: Set RoK & RoK Booster to 'No restrictions' in App Battery Saver so Auto Game Mode stays active.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "• Xiaomi 14 120Hz: Set Display > Refresh Rate > Custom > 120Hz and enable RoK inside Game Turbo.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onOpenXiaomiGameTurbo,
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(0.8.dp, GlassBorderSoft),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("open_xiaomi_game_turbo_button")
                        ) {
                            Icon(Icons.Rounded.Settings, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Game Turbo")
                        }
                        OutlinedButton(
                            onClick = onOpenDisplaySettings,
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(0.8.dp, GlassBorderSoft),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("open_display_settings_button")
                        ) {
                            Text("Display Hz")
                        }
                    }
                }
            }

            // 4. Boosted Session History & Non-Root Transparency
            item {
                TacticalCard {
                    SectionHeader(
                        title = "Session Chronicle",
                        subtitle = "Logged automatically by Auto Game Mode",
                        icon = Icons.Rounded.History,
                        accentColor = ChampagneGold,
                        trailing = {
                            if (uiState.recentSessions.isNotEmpty()) {
                                TextButton(onClick = onClearHistory) { Text("Clear") }
                            }
                        }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    if (uiState.recentSessions.isEmpty()) {
                        Text(
                            text = "No sessions recorded yet. Enable Automatic Game Mode and launch a tracked game to record duration, RAM reclaimed, and peak temperature.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        val formatter = remember { SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()) }
                        uiState.recentSessions.take(8).forEachIndexed { idx, session ->
                            if (idx > 0) HorizontalDivider(color = GlassDivider)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = session.gameName,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = PlatinumIvory
                                    )
                                    Text(
                                        text = "${session.profileLabel} • ${formatter.format(Date(session.startedAtMs))}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "${session.durationMinutes} min",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = ChampagneGold
                                    )
                                    Text(
                                        text = "Peak ${String.format("%.1f°C", session.peakTempC)} • +${session.ramFreedMb}MB",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = BurnishedBronze
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    TransparencyNoticeCard(
                        title = "Root & Android Security Disclosure",
                        body = "CPU/GPU overclocking, kernel voltage control, and overwriting other apps' private cache folders require Root or OEM system privileges. RoK Booster executes only real, safe Android 14–16 optimizations."
                    )
                }
            }

            // 5. Atelier Build & Developer Signature Plaque
            item {
                TacticalCard(glowAccent = ChampagneGold) {
                    SectionHeader(
                        title = "Atelier Signature",
                        subtitle = "Beta Version (${BuildConfig.VERSION_NAME})",
                        icon = Icons.Rounded.Code,
                        accentColor = ChampagneGold,
                        trailing = {
                            GlassBadge(text = "BETA", accentColor = ChampagneGold)
                        }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Developer By Monster \uD83D\uDCA9",
                        style = MaterialTheme.typography.titleMedium,
                        color = ChampagneGold
                    )
                    Text(
                        text = "RoK Booster • Noir Atelier & Rise of Kingdoms Edition",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = PlatinumIvory
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = ObsidianBg,
                checkedTrackColor = ChampagneGold
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}
