package com.example.ui.screens

import android.app.Activity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.BattlePreset
import com.example.ui.components.BoostReactorButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.TacticalCard
import com.example.ui.components.VitalMetricTile
import com.example.ui.theme.AmberWarm
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.EmeraldOptimal
import com.example.ui.theme.ImperialGold
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.TacticalCyan
import com.example.viewmodel.BoosterUiState

@Composable
fun CommandScreen(
    uiState: BoosterUiState,
    onBoostClick: (Activity?) -> Unit,
    onToggleGamingMode: (Activity?, Boolean) -> Unit,
    onActivateBattleMode: (Activity?, BattlePreset) -> Unit,
    onLaunchRok: (Activity?) -> Unit,
    onOpenRokConfig: () -> Unit,
    onOpenBatterySettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val telemetry = uiState.telemetry
    val rokGame = uiState.trackedGames.firstOrNull { it.isPrimaryRok }
    val config = uiState.rokConfig

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Hero Banner with Device Identity + Gaming Mode Toggle
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp)
                        .clip(MaterialTheme.shapes.large)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_rok_hero_1796308946686),
                        contentDescription = "Rise of Kingdoms tactical command banner",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        MaterialTheme.colorScheme.background.copy(alpha = 0.28f),
                                        MaterialTheme.colorScheme.background.copy(alpha = 0.92f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                                border = BorderStroke(1.dp, TacticalCyan.copy(alpha = 0.4f))
                            ) {
                                Text(
                                    text = buildString {
                                        append(telemetry.deviceModel.ifBlank { "Android Device" })
                                        if (telemetry.isXiaomiDevice && telemetry.miuiOrHyperOsVersion != null) {
                                            append(" • ${telemetry.miuiOrHyperOsVersion}")
                                        }
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TacticalCyan,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (uiState.globalStats.gamingModeActive) {
                                    EmeraldOptimal.copy(alpha = 0.22f)
                                } else {
                                    MaterialTheme.colorScheme.surface.copy(alpha = 0.8f)
                                }
                            ) {
                                Text(
                                    text = if (uiState.globalStats.gamingModeActive) "GAMING ON" else "STANDBY",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (uiState.globalStats.gamingModeActive) EmeraldOptimal else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "COMMAND CENTER",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = telemetry.performanceStatus,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (telemetry.isPowerSaveMode || telemetry.thermalStatusLevel >= 3) {
                                        AmberWarm
                                    } else {
                                        EmeraldOptimal
                                    }
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Gaming Mode",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Switch(
                                    checked = uiState.globalStats.gamingModeActive,
                                    onCheckedChange = { onToggleGamingMode(activity, it) },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = MaterialTheme.colorScheme.background,
                                        checkedTrackColor = EmeraldOptimal
                                    ),
                                    modifier = Modifier.testTag("gaming_mode_switch")
                                )
                            }
                        }
                    }
                }
            }

            // Battery Saver Warning if OS is throttling
            if (telemetry.isPowerSaveMode) {
                item {
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = AmberWarm.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, AmberWarm.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.WarningAmber,
                                    contentDescription = "Power saver warning",
                                    tint = AmberWarm
                                )
                                Column {
                                    Text(
                                        text = "Android Battery Saver is Active",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = AmberWarm
                                    )
                                    Text(
                                        text = "Battery Saver throttles CPU & caps refresh rate to 60Hz.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            OutlinedButton(
                                onClick = onOpenBatterySettings,
                                modifier = Modifier.testTag("disable_battery_saver_button")
                            ) {
                                Text("Settings")
                            }
                        }
                    }
                }
            }

            // One-Click Boost Core
            item {
                TacticalCard(
                    borderColor = if (uiState.globalStats.gamingModeActive) {
                        EmeraldOptimal.copy(alpha = 0.45f)
                    } else {
                        TacticalCyan.copy(alpha = 0.35f)
                    }
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        BoostReactorButton(
                            isBoosting = uiState.isBoosting,
                            isGamingModeActive = uiState.globalStats.gamingModeActive,
                            ramUsagePercent = telemetry.ramUsagePercent,
                            onClick = { onBoostClick(activity) }
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Profile: ${config.activePlayMode.title} • ${config.currentTier().title} • ${config.currentTargetHz()}Hz",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Total Boosts: ${uiState.globalStats.totalBoostCount}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TacticalCyan
                            )
                            Text(
                                text = "RAM Reclaimed: ${uiState.globalStats.totalRamFreedMb} MB",
                                style = MaterialTheme.typography.labelSmall,
                                color = ImperialGold
                            )
                        }

                        AnimatedVisibility(visible = uiState.lastBoostResult != null) {
                            uiState.lastBoostResult?.let { result ->
                                Surface(
                                    shape = MaterialTheme.shapes.small,
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 12.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = null,
                                                tint = EmeraldOptimal,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = "Last Optimization Report",
                                                style = MaterialTheme.typography.titleSmall,
                                                color = EmeraldOptimal
                                            )
                                        }
                                        result.summaryLines.forEach { line ->
                                            Text(
                                                text = "• $line",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Primary Target: Rise of Kingdoms
            item {
                TacticalCard(borderColor = ImperialGold.copy(alpha = 0.45f)) {
                    SectionHeader(
                        title = "Rise of Kingdoms",
                        subtitle = if (rokGame?.isInstalled == true) {
                            "Primary Target Installed • Today ${rokGame.todayPlayMinutes}m"
                        } else {
                            "Primary Target Profile Ready (Install RoK to direct-launch)"
                        },
                        icon = Icons.Rounded.Shield,
                        accentColor = ImperialGold
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = ImperialGold.copy(alpha = 0.14f),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = "ACTIVE MODE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ImperialGold
                                )
                                Text(
                                    text = config.activePlayMode.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = TacticalCyan.copy(alpha = 0.12f),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = "BATTLE PRESET",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TacticalCyan
                                )
                                Text(
                                    text = config.activeBattlePreset.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { onLaunchRok(activity) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ImperialGold,
                                contentColor = MaterialTheme.colorScheme.background
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("boost_launch_rok_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (rokGame?.isInstalled == true) "Boost & Launch" else "Apply & Test Boost",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                        OutlinedButton(
                            onClick = onOpenRokConfig,
                            border = BorderStroke(1.dp, ObsidianBorder),
                            modifier = Modifier.testTag("configure_rok_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Tune")
                        }
                    }
                }
            }

            // Quick Battle Mode Triggers
            item {
                TacticalCard {
                    SectionHeader(
                        title = "Quick Battle Mode",
                        subtitle = "1-tap tactical optimization for RoK war events",
                        icon = Icons.Rounded.Bolt,
                        accentColor = ImperialGold
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(BattlePreset.entries) { preset ->
                            val selected = config.activeBattlePreset == preset
                            FilterChip(
                                selected = selected,
                                onClick = { onActivateBattleMode(activity, preset) },
                                label = {
                                    Text(
                                        text = preset.shortLabel,
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ImperialGold.copy(alpha = 0.22f),
                                    selectedLabelColor = ImperialGold
                                ),
                                modifier = Modifier.testTag("quick_battle_${preset.name.lowercase()}")
                            )
                        }
                    }
                }
            }

            // Real-Time Vitals Grid
            item {
                TacticalCard {
                    SectionHeader(
                        title = "Live Hardware Vitals",
                        subtitle = telemetry.androidVersionLabel,
                        icon = Icons.Rounded.Speed,
                        accentColor = TacticalCyan
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        VitalMetricTile(
                            label = "RAM Usage",
                            value = "${telemetry.ramUsagePercent}%",
                            subValue = "${telemetry.ramAvailMb} MB free / ${telemetry.ramTotalMb} MB",
                            icon = Icons.Rounded.Memory,
                            accentColor = if (telemetry.ramUsagePercent > 85) CrimsonAlert else TacticalCyan,
                            modifier = Modifier.weight(1f)
                        )
                        val tempColor = when {
                            telemetry.batteryTempC >= 42f -> CrimsonAlert
                            telemetry.batteryTempC >= 38.5f -> AmberWarm
                            else -> EmeraldOptimal
                        }
                        VitalMetricTile(
                            label = "Battery Temp",
                            value = String.format("%.1f°C", telemetry.batteryTempC),
                            subValue = "${telemetry.thermalStatusLabel} • ${telemetry.batteryLevel}%",
                            icon = Icons.Rounded.Thermostat,
                            accentColor = tempColor,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        VitalMetricTile(
                            label = "Render FPS",
                            value = "${telemetry.renderFps} FPS",
                            subValue = if (telemetry.frameTimeMs > 0f) {
                                String.format("%.1f ms/frame", telemetry.frameTimeMs)
                            } else "Sampling Choreographer",
                            icon = Icons.Rounded.Speed,
                            accentColor = EmeraldOptimal,
                            modifier = Modifier.weight(1f)
                        )
                        VitalMetricTile(
                            label = "Display Rate",
                            value = "${telemetry.currentDisplayHz} Hz",
                            subValue = "Max ${telemetry.maxSupportedHz} Hz supported",
                            icon = Icons.Rounded.Refresh,
                            accentColor = ImperialGold,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        VitalMetricTile(
                            label = "CPU Load",
                            value = telemetry.cpuUsagePercent?.let { "$it%" } ?: "Sys Restricted",
                            subValue = telemetry.cpuSourceLabel,
                            icon = Icons.Rounded.Memory,
                            accentColor = TacticalCyan,
                            modifier = Modifier.weight(1f)
                        )
                        VitalMetricTile(
                            label = "Power Draw",
                            value = if (telemetry.isCharging) "Charging" else "Battery",
                            subValue = telemetry.batteryCurrentMa?.let { "${it} mA" } ?: "${telemetry.batteryLevel}% charge",
                            icon = Icons.Rounded.BatteryChargingFull,
                            accentColor = if (telemetry.isCharging) AmberWarm else EmeraldOptimal,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}
