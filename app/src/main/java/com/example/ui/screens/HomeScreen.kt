package com.example.ui.screens

import android.app.Activity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.DisplaySettings
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.components.AppPackageIcon
import com.example.ui.components.CircularTelemetryMeter
import com.example.ui.components.CyberBoostReactor
import com.example.ui.components.SectionHeader
import com.example.ui.components.TacticalCard
import com.example.ui.components.VitalMetricTile
import com.example.ui.theme.AmberWarm
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.EmeraldOptimal
import com.example.ui.theme.ImperialGold
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.TacticalCyan
import com.example.viewmodel.BoosterUiState

@Composable
fun HomeScreen(
    uiState: BoosterUiState,
    onBoostClick: (Activity?) -> Unit,
    onToggleGamingMode: (Activity?, Boolean) -> Unit,
    onLaunchRok: (Activity?) -> Unit,
    onNavigateToBooster: () -> Unit,
    onNavigateToMonitor: () -> Unit,
    onNavigateToGames: () -> Unit,
    onQuickCleanCache: () -> Unit,
    onOpenBatterySettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val telemetry = uiState.telemetry
    val config = uiState.rokConfig
    val rokGame = uiState.trackedGames.firstOrNull { it.isPrimaryRok }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top Gaming HUD Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "ROK BOOSTER // CYBER HUD",
                                style = MaterialTheme.typography.labelSmall,
                                color = TacticalCyan
                            )
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = ElectricPurple.copy(alpha = 0.22f),
                                border = BorderStroke(1.dp, ElectricPurple.copy(alpha = 0.6f))
                            ) {
                                Text(
                                    text = "BETA",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = ElectricPurple,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                )
                            }
                        }
                        Text(
                            text = telemetry.deviceModel.ifBlank { "Android Gaming Rig" },
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Beta Version • Developer By Monster \uD83D\uDCA9",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val statusColor = when {
                                telemetry.thermalStatusLevel >= 3 || telemetry.batteryTempC >= 43f -> CrimsonAlert
                                telemetry.isPowerSaveMode || telemetry.thermalStatusLevel == 2 -> AmberWarm
                                else -> EmeraldOptimal
                            }
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = statusColor.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, statusColor.copy(alpha = 0.45f))
                            ) {
                                Text(
                                    text = telemetry.performanceStatus,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = statusColor,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = if (uiState.globalStats.gamingModeActive) "MODE ON" else "STANDBY",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (uiState.globalStats.gamingModeActive) TacticalCyan else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Switch(
                            checked = uiState.globalStats.gamingModeActive,
                            onCheckedChange = { onToggleGamingMode(activity, it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = MaterialTheme.colorScheme.background,
                                checkedTrackColor = TacticalCyan
                            ),
                            modifier = Modifier.testTag("gaming_mode_switch")
                        )
                    }
                }
            }

            // Battery Saver Warning
            if (telemetry.isPowerSaveMode) {
                item {
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = AmberWarm.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, AmberWarm.copy(alpha = 0.45f)),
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
                                Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = AmberWarm)
                                Column {
                                    Text(
                                        text = "Battery Saver Active",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = AmberWarm
                                    )
                                    Text(
                                        text = "Throttles CPU & caps display to 60Hz.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            OutlinedButton(
                                onClick = onOpenBatterySettings,
                                modifier = Modifier.testTag("disable_battery_saver_button")
                            ) {
                                Text("Adjust")
                            }
                        }
                    }
                }
            }

            // Centerpiece Large Animated One-Tap BOOST Button
            item {
                TacticalCard(glowAccent = TacticalCyan) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CyberBoostReactor(
                            isBoosting = uiState.isBoosting,
                            isGamingModeActive = uiState.globalStats.gamingModeActive,
                            ramUsagePercent = telemetry.ramUsagePercent,
                            onClick = { onBoostClick(activity) }
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "${config.activePlayMode.title} • ${config.currentTier().title} • ${config.currentTargetHz()}Hz",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Text(
                                text = "Boosts: ${uiState.globalStats.totalBoostCount}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TacticalCyan
                            )
                            Text(
                                text = "Reclaimed: ${uiState.globalStats.totalRamFreedMb} MB",
                                style = MaterialTheme.typography.labelSmall,
                                color = ElectricPurple
                            )
                        }

                        AnimatedVisibility(visible = uiState.lastBoostResult != null) {
                            uiState.lastBoostResult?.let { result ->
                                Surface(
                                    shape = MaterialTheme.shapes.small,
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                                    border = BorderStroke(1.dp, EmeraldOptimal.copy(alpha = 0.35f)),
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
                                                text = "Boost Telemetry Report",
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

            // Circular Performance Meters + Thermal / FPS / Refresh Rate Vitals
            item {
                TacticalCard(glowAccent = NeonBlue) {
                    SectionHeader(
                        title = "Performance Telemetry",
                        subtitle = "Real-time RAM, Thermal, Refresh Rate & FPS",
                        icon = Icons.Rounded.Speed,
                        accentColor = TacticalCyan
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        CircularTelemetryMeter(
                            progress = telemetry.ramUsagePercent / 100f,
                            valueText = "${telemetry.ramUsagePercent}%",
                            label = "RAM Usage",
                            subText = "${telemetry.ramAvailMb}MB free",
                            accentColor = TacticalCyan,
                            secondaryColor = NeonBlue
                        )
                        val primaryTemp = telemetry.cpuTempC ?: telemetry.batteryTempC
                        val tempColor = when {
                            primaryTemp >= 43f -> CrimsonAlert
                            primaryTemp >= 39f -> AmberWarm
                            else -> EmeraldOptimal
                        }
                        CircularTelemetryMeter(
                            progress = ((primaryTemp - 20f) / 35f).coerceIn(0.1f, 1f),
                            valueText = String.format("%.1f°", primaryTemp),
                            label = if (telemetry.cpuTempC != null) "CPU Temp" else "Device Temp",
                            subText = telemetry.thermalStatusLabel,
                            accentColor = tempColor,
                            secondaryColor = ElectricPurple
                        )
                        val fpsRatio = (telemetry.renderFps.toFloat() / telemetry.maxSupportedHz.coerceAtLeast(60)).coerceIn(0f, 1f)
                        CircularTelemetryMeter(
                            progress = fpsRatio,
                            valueText = "${telemetry.renderFps}",
                            label = "Live FPS",
                            subText = "${telemetry.currentDisplayHz}Hz Panel",
                            accentColor = ElectricPurple,
                            secondaryColor = TacticalCyan
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        VitalMetricTile(
                            label = "CPU Temp",
                            value = telemetry.cpuTempC?.let { String.format("%.1f°C", it) } ?: telemetry.thermalStatusLabel,
                            subValue = telemetry.cpuTempC?.let { telemetry.cpuTempSource } ?: "Thermal API (${telemetry.batteryTempC}°C bat)",
                            icon = Icons.Rounded.Thermostat,
                            accentColor = ElectricPurple,
                            modifier = Modifier.weight(1f)
                        )
                        VitalMetricTile(
                            label = "Device Temp",
                            value = String.format("%.1f°C", telemetry.batteryTempC),
                            subValue = "${telemetry.batteryLevel}% • ${if (telemetry.isCharging) "Charging" else "Battery"}",
                            icon = Icons.Rounded.Thermostat,
                            accentColor = if (telemetry.batteryTempC >= 41f) CrimsonAlert else EmeraldOptimal,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        VitalMetricTile(
                            label = "Refresh Rate",
                            value = "${telemetry.currentDisplayHz} Hz",
                            subValue = "Panel Max: ${telemetry.maxSupportedHz} Hz",
                            icon = Icons.Rounded.DisplaySettings,
                            accentColor = TacticalCyan,
                            modifier = Modifier.weight(1f)
                        )
                        VitalMetricTile(
                            label = "FPS Monitor",
                            value = "${telemetry.renderFps} FPS",
                            subValue = if (telemetry.frameTimeMs > 0f) String.format("%.1f ms/frame", telemetry.frameTimeMs) else "Choreographer",
                            icon = Icons.Rounded.Speed,
                            accentColor = NeonBlue,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Special Rise of Kingdoms Quick Launch Banner
            item {
                TacticalCard(borderColor = ImperialGold.copy(alpha = 0.45f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            AppPackageIcon(
                                packageName = rokGame?.packageName ?: "com.lilithgame.roc.gp",
                                isPrimaryRok = true,
                                size = 48.dp
                            )
                            Column {
                                Text(
                                    text = "Rise of Kingdoms",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ImperialGold
                                )
                                Text(
                                    text = "${config.activeBattlePreset.title} • ${config.currentTargetHz()}Hz",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Button(
                            onClick = { onLaunchRok(activity) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ImperialGold,
                                contentColor = MaterialTheme.colorScheme.background
                            ),
                            modifier = Modifier.testTag("boost_launch_rok_button")
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (rokGame?.isInstalled == true) "Launch" else "Boost")
                        }
                    }
                }
            }

            // Quick Access to All Optimization Tools
            item {
                Text(
                    text = "Quick Optimization Tools",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickToolTile(
                        title = "RAM Boost",
                        subtitle = "${telemetry.ramAvailMb} MB free",
                        icon = Icons.Rounded.Memory,
                        accent = TacticalCyan,
                        testTag = "quick_tool_ram",
                        onClick = onNavigateToBooster,
                        modifier = Modifier.weight(1f)
                    )
                    QuickToolTile(
                        title = "Cache Clean",
                        subtitle = "Safe wipe",
                        icon = Icons.Rounded.CleaningServices,
                        accent = EmeraldOptimal,
                        testTag = "quick_tool_cache",
                        onClick = onQuickCleanCache,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickToolTile(
                        title = "Battle Mode",
                        subtitle = config.activeBattlePreset.shortLabel,
                        icon = Icons.Rounded.LocalFireDepartment,
                        accent = ElectricPurple,
                        testTag = "quick_tool_battle",
                        onClick = onNavigateToBooster,
                        modifier = Modifier.weight(1f)
                    )
                    QuickToolTile(
                        title = "Live Monitor",
                        subtitle = "${telemetry.renderFps} FPS • ${telemetry.currentDisplayHz}Hz",
                        icon = Icons.Rounded.Shield,
                        accent = NeonBlue,
                        testTag = "quick_tool_monitor",
                        onClick = onNavigateToMonitor,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onNavigateToGames,
                    border = BorderStroke(1.dp, ElectricPurple.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quick_all_games_button")
                ) {
                    Icon(Icons.Rounded.Bolt, contentDescription = null, tint = ElectricPurple, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Open Gaming Dashboard (${uiState.trackedGames.size} Games)", color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }
    }
}

@Composable
private fun QuickToolTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
        border = BorderStroke(
            1.dp,
            Brush.linearGradient(listOf(accent.copy(alpha = 0.45f), MaterialTheme.colorScheme.outline))
        )
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = accent.copy(alpha = 0.15f),
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(20.dp))
                }
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = accent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
