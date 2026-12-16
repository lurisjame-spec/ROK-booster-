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
import androidx.compose.material.icons.rounded.Thermostat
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
import com.example.ui.components.GlassChipPill
import com.example.ui.components.PermissionStatusRow
import com.example.ui.components.SectionHeader
import com.example.ui.components.TacticalCard
import com.example.ui.components.TransparencyNoticeCard
import com.example.ui.theme.AmberWarm
import com.example.ui.theme.CobaltBright
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.EmeraldOptimal
import com.example.ui.theme.GlassBorderSoft
import com.example.ui.theme.GlassDivider
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.VioletPulse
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
    onSelectThermalThreshold: (Float) -> Unit,
    onGrantUsageAccess: () -> Unit,
    onGrantDndAccess: () -> Unit,
    onGrantWriteSettings: () -> Unit,
    onOpenOemGameSuite: () -> Unit,
    onOpenDisplaySettings: () -> Unit,
    onClearHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    val config = uiState.rokConfig
    val perms = uiState.permissions
    val oem = uiState.oemGuide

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
                .widthIn(max = 700.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column {
                    Text("SYSTEM & AUTOMATION", style = MaterialTheme.typography.labelSmall, color = CobaltBright)
                    Text("Settings", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                }
            }

            // 1. Automatic Game Mode & Boost Actions
            item {
                TacticalCard(glowAccent = ElectricBlue) {
                    SectionHeader(
                        title = "Automatic Game Mode",
                        subtitle = "Auto-boost when launching games & restore on exit",
                        icon = Icons.Rounded.AutoMode,
                        accentColor = if (config.autoGameModeEnabled) EmeraldOptimal else CobaltBright,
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
                                colors = SwitchDefaults.colors(checkedThumbColor = ObsidianBg, checkedTrackColor = ElectricBlue),
                                modifier = Modifier.testTag("auto_game_mode_switch")
                            )
                        }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    SettingSwitchRow(
                        title = "Do Not Disturb on Boost",
                        subtitle = "Silences distracting banners & alerts during gameplay",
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
                        subtitle = "Sets display brightness to active Power Profile target",
                        checked = config.lockBrightnessOnBoost,
                        testTag = "toggle_brightness_lock",
                        onCheckedChange = onToggleBrightnessLock
                    )
                    SettingSwitchRow(
                        title = "Extend Screen Timeout (30m)",
                        subtitle = "Prevents screen dim/sleep during long sessions",
                        checked = config.keepScreenAwakeOnBoost,
                        testTag = "toggle_keep_screen_awake",
                        onCheckedChange = onToggleKeepScreenAwake
                    )
                    SettingSwitchRow(
                        title = "Lock Screen Rotation",
                        subtitle = "Freezes orientation while Gaming Mode is active",
                        checked = config.lockRotationOnBoost,
                        testTag = "toggle_lock_rotation",
                        onCheckedChange = onToggleLockRotation
                    )
                    SettingSwitchRow(
                        title = "Restore Settings on Exit",
                        subtitle = "Reverts DND, Wi-Fi lock, timeout & brightness on game exit",
                        checked = config.restoreOnExit,
                        testTag = "toggle_restore_exit",
                        onCheckedChange = onToggleRestoreOnExit
                    )
                }
            }

            // 2. Thermal Alert Threshold
            item {
                TacticalCard(glowAccent = AmberWarm) {
                    SectionHeader(
                        title = "Thermal Warning Threshold",
                        subtitle = "Alerts in Auto Game Mode when battery hits ${config.thermalWarningThresholdC.toInt()}°C",
                        icon = Icons.Rounded.Thermostat,
                        accentColor = AmberWarm
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(40f, 41f, 42f, 44f).forEach { threshold ->
                            GlassChipPill(
                                text = "${threshold.toInt()}°C",
                                selected = config.thermalWarningThresholdC == threshold,
                                accentColor = AmberWarm,
                                onClick = { onSelectThermalThreshold(threshold) }
                            )
                        }
                    }
                }
            }

            // 3. Permissions Readiness
            item {
                TacticalCard {
                    SectionHeader(
                        title = "Android Permissions",
                        subtitle = "No Root required — least-privilege access",
                        icon = Icons.Rounded.Security,
                        accentColor = CyberCyan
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

            // 4. Multi-OEM Compatibility Guide (Xiaomi, Samsung, OnePlus, OPPO, vivo, realme, Pixel)
            item {
                TacticalCard(glowAccent = ElectricPurple) {
                    SectionHeader(
                        title = "${oem.manufacturerName} • ${oem.osSkin}",
                        subtitle = "Device-specific non-root optimization tips",
                        icon = Icons.Rounded.PhoneAndroid,
                        accentColor = VioletPulse
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    oem.tips.forEach { tip ->
                        Text(
                            text = "• $tip",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 2.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onOpenOemGameSuite,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(0.8.dp, VioletPulse.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("open_oem_game_suite_button")
                        ) {
                            Icon(Icons.Rounded.Settings, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(oem.gameSuiteName, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = onOpenDisplaySettings,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(0.8.dp, GlassBorderSoft),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("open_display_settings_button")
                        ) {
                            Text("Display Hz", maxLines = 1)
                        }
                    }
                }
            }

            // 5. Recent Sessions & Non-Root Disclosure
            item {
                TacticalCard {
                    SectionHeader(
                        title = "Session Chronicle",
                        subtitle = "${uiState.recentSessions.size} logged sessions",
                        icon = Icons.Rounded.History,
                        accentColor = CobaltBright,
                        trailing = {
                            if (uiState.recentSessions.isNotEmpty()) {
                                TextButton(onClick = onClearHistory) { Text("Clear") }
                            }
                        }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    if (uiState.recentSessions.isEmpty()) {
                        Text(
                            text = "No sessions recorded yet. Enable Automatic Game Mode or use the Session Timer in Tools.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        val formatter = remember { SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()) }
                        uiState.recentSessions.take(4).forEachIndexed { idx, session ->
                            if (idx > 0) HorizontalDivider(color = GlassDivider)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 7.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(session.gameName, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                    Text(
                                        text = "${session.profileLabel} • ${formatter.format(Date(session.startedAtMs))}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = "${session.durationMinutes}m • ${String.format("%.1f°C", session.peakTempC)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = CobaltBright
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    TransparencyNoticeCard(
                        title = "Root & Play Policy Transparency",
                        body = "CPU/GPU overclocking, kernel governors, and silent DNS/cache modification of other apps require Root or OEM system signatures. RoK Booster executes only real, safe Android 10–16 optimizations."
                    )
                }
            }

            // 6. Developer Signature Plaque
            item {
                TacticalCard(glowAccent = ElectricBlue) {
                    SectionHeader(
                        title = "Build Signature",
                        subtitle = "Beta Version (${BuildConfig.VERSION_NAME})",
                        icon = Icons.Rounded.Code,
                        accentColor = CobaltBright,
                        trailing = {
                            GlassBadge(text = "BETA", accentColor = CyberCyan)
                        }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Developer By Monster \uD83D\uDCA9",
                        style = MaterialTheme.typography.titleMedium,
                        color = CobaltBright
                    )
                    Text(
                        text = "RoK Booster • All-in-One Gaming Control Center",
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
            Text(title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = ObsidianBg, checkedTrackColor = ElectricBlue),
            modifier = Modifier.testTag(testTag)
        )
    }
}
