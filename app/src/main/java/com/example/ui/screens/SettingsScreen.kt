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
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.ui.components.PermissionStatusRow
import com.example.ui.components.SectionHeader
import com.example.ui.components.TacticalCard
import com.example.ui.components.TransparencyNoticeCard
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.EmeraldOptimal
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.TacticalCyan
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
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "SYSTEM & AUTOMATION",
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricPurple
                    )
                    Text(
                        text = "Settings & Auto Mode",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // 1. Automatic Game Mode Controls
            item {
                TacticalCard(glowAccent = TacticalCyan) {
                    SectionHeader(
                        title = "Automatic Game Mode",
                        subtitle = "Auto-boost when launching games & restore on exit",
                        icon = Icons.Rounded.AutoMode,
                        accentColor = if (config.autoGameModeEnabled) EmeraldOptimal else TacticalCyan,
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
                                    checkedThumbColor = MaterialTheme.colorScheme.background,
                                    checkedTrackColor = EmeraldOptimal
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
                        title = "Apply Profile Brightness",
                        subtitle = "Locks display brightness to profile target",
                        checked = config.lockBrightnessOnBoost,
                        testTag = "toggle_brightness_lock",
                        onCheckedChange = onToggleBrightnessLock
                    )
                    SettingSwitchRow(
                        title = "Restore Settings on Exit",
                        subtitle = "Reverts DND & brightness when exiting the game",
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
                        accentColor = NeonBlue
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    PermissionStatusRow(
                        title = "Usage Access",
                        description = "Detects game launches, playtime & app cache sizes",
                        isGranted = perms.hasUsageAccess,
                        testTag = "grant_usage_access_button",
                        onGrantClick = onGrantUsageAccess
                    )
                    HorizontalDivider(color = ObsidianBorder.copy(alpha = 0.5f))
                    PermissionStatusRow(
                        title = "Do Not Disturb Access",
                        description = "Toggles Priority Gaming Focus & restores on exit",
                        isGranted = perms.hasDndAccess,
                        testTag = "grant_dnd_access_button",
                        onGrantClick = onGrantDndAccess
                    )
                    HorizontalDivider(color = ObsidianBorder.copy(alpha = 0.5f))
                    PermissionStatusRow(
                        title = "Modify System Settings",
                        description = "Optional: applies & restores screen brightness",
                        isGranted = perms.hasWriteSettings,
                        testTag = "grant_write_settings_button",
                        onGrantClick = onGrantWriteSettings
                    )
                }
            }

            // 3. Xiaomi 14 & HyperOS Optimization
            item {
                TacticalCard(glowAccent = ElectricPurple) {
                    SectionHeader(
                        title = if (uiState.telemetry.isXiaomiDevice) {
                            "Xiaomi / HyperOS Tuning"
                        } else {
                            "Xiaomi 14 & HyperOS Guide"
                        },
                        subtitle = uiState.telemetry.miuiOrHyperOsVersion
                            ?: "Snapdragon 8 Gen 3 & LTPO 120Hz tips",
                        icon = Icons.Rounded.PhoneAndroid,
                        accentColor = ElectricPurple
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
                        title = "Gaming Session History",
                        subtitle = "Logged automatically by Auto Game Mode",
                        icon = Icons.Rounded.History,
                        accentColor = TacticalCyan,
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
                            if (idx > 0) HorizontalDivider(color = ObsidianBorder.copy(alpha = 0.5f))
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
                                        color = MaterialTheme.colorScheme.onSurface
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
                                        color = TacticalCyan
                                    )
                                    Text(
                                        text = "Peak ${String.format("%.1f°C", session.peakTempC)} • +${session.ramFreedMb}MB",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ElectricPurple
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

            // 5. About Beta Build & Developer Credit
            item {
                TacticalCard(glowAccent = ElectricPurple) {
                    SectionHeader(
                        title = "Build & Developer",
                        subtitle = "Beta Version (${BuildConfig.VERSION_NAME})",
                        icon = Icons.Rounded.Code,
                        accentColor = ElectricPurple,
                        trailing = {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = ElectricPurple.copy(alpha = 0.2f),
                                border = BorderStroke(1.dp, ElectricPurple.copy(alpha = 0.5f))
                            ) {
                                Text(
                                    text = "BETA",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = ElectricPurple,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Developer By Monster \uD83D\uDCA9",
                        style = MaterialTheme.typography.titleMedium,
                        color = TacticalCyan
                    )
                    Text(
                        text = "RoK Booster • Android 14–16 & Rise of Kingdoms Edition",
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
                color = MaterialTheme.colorScheme.onSurface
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
            modifier = Modifier.testTag(testTag)
        )
    }
}
