package com.example.ui.screens

import android.app.Activity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.DisplaySettings
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.components.AppPackageIcon
import com.example.ui.components.CircularTelemetryMeter
import com.example.ui.components.CyberBoostReactor
import com.example.ui.components.GlassBadge
import com.example.ui.components.TacticalCard
import com.example.ui.theme.AmberWarm
import com.example.ui.theme.BurnishedBronze
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.EmeraldOptimal
import com.example.ui.theme.GlassBorderSoft
import com.example.ui.theme.GlassDivider
import com.example.ui.theme.GlassSurfaceBottom
import com.example.ui.theme.GlassSurfaceTint
import com.example.ui.theme.ImperialGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PlatinumIvory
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

    val statusColor = when {
        telemetry.thermalStatusLevel >= 3 || telemetry.batteryTempC >= 43f -> CrimsonAlert
        telemetry.isPowerSaveMode || telemetry.thermalStatusLevel == 2 -> AmberWarm
        else -> EmeraldOptimal
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Editorial Luxury Masthead
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "ROK ATELIER • BETA",
                            style = MaterialTheme.typography.labelSmall,
                            color = ChampagneGold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "RoK Booster",
                            style = MaterialTheme.typography.headlineMedium,
                            color = PlatinumIvory
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${telemetry.deviceModel.ifBlank { "Flagship Rig" }} • Developer By Monster \uD83D\uDCA9",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        GlassBadge(
                            text = if (uiState.globalStats.gamingModeActive) "ENGAGED" else "STANDBY",
                            accentColor = if (uiState.globalStats.gamingModeActive) EmeraldOptimal else ChampagneGold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Switch(
                            checked = uiState.globalStats.gamingModeActive,
                            onCheckedChange = { onToggleGamingMode(activity, it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = ObsidianBg,
                                checkedTrackColor = ChampagneGold
                            ),
                            modifier = Modifier.testTag("gaming_mode_switch")
                        )
                    }
                }
            }

            // Battery Saver Notice (only when active)
            if (telemetry.isPowerSaveMode) {
                item {
                    TacticalCard(borderColor = AmberWarm.copy(alpha = 0.55f), contentPadding = PaddingValues(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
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
                                        text = "Power Saver Active",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = AmberWarm
                                    )
                                    Text(
                                        text = "Throttles clocks & 60Hz display.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            OutlinedButton(
                                onClick = onOpenBatterySettings,
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(0.9.dp, AmberWarm.copy(alpha = 0.6f)),
                                modifier = Modifier.testTag("disable_battery_saver_button")
                            ) {
                                Text("Adjust", color = AmberWarm)
                            }
                        }
                    }
                }
            }

            // 2. Centerpiece Haute Horology Boost Chronograph
            item {
                TacticalCard(glowAccent = ChampagneGold) {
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
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "${config.activePlayMode.title} • ${config.currentTier().title} • ${config.currentTargetHz()}Hz",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        val readinessScore = telemetry.calculateReadinessScore()
                        val readinessAccent = when {
                            readinessScore >= 80 -> EmeraldOptimal
                            readinessScore >= 55 -> ChampagneGold
                            else -> AmberWarm
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            GlassBadge(
                                text = "Readiness $readinessScore%",
                                accentColor = readinessAccent
                            )
                            GlassBadge(
                                text = telemetry.networkPingMs?.let { ping ->
                                    if (telemetry.wifiLowLatencyActive) "${ping}ms • Low-Latency" else "${ping}ms Ping"
                                } ?: telemetry.networkTypeLabel,
                                accentColor = if (telemetry.wifiLowLatencyActive) EmeraldOptimal else PlatinumIvory
                            )
                            GlassBadge(
                                text = "${uiState.globalStats.totalBoostCount} Boosts",
                                accentColor = ChampagneGold
                            )
                        }

                        telemetry.readinessAdvice()?.let { advice ->
                            Spacer(modifier = Modifier.height(10.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = AmberWarm.copy(alpha = 0.08f),
                                border = BorderStroke(0.8.dp, AmberWarm.copy(alpha = 0.36f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.WarningAmber,
                                        contentDescription = null,
                                        tint = AmberWarm,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = advice,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = PlatinumIvory
                                    )
                                }
                            }
                        }

                        AnimatedVisibility(visible = uiState.lastBoostResult != null) {
                            uiState.lastBoostResult?.let { result ->
                                Surface(
                                    shape = MaterialTheme.shapes.small,
                                    color = GlassSurfaceBottom.copy(alpha = 0.06f),
                                    border = BorderStroke(0.8.dp, EmeraldOptimal.copy(alpha = 0.38f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 14.dp)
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
                                                text = "Calibration Complete",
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

            // 3. Precision 3-Subdial Telemetry Instrument
            item {
                TacticalCard(glowAccent = BurnishedBronze) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        CircularTelemetryMeter(
                            progress = telemetry.ramUsagePercent / 100f,
                            valueText = "${telemetry.ramUsagePercent}%",
                            label = "Memory",
                            subText = "${telemetry.ramAvailMb}MB free",
                            accentColor = ChampagneGold,
                            secondaryColor = PlatinumIvory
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
                            label = if (telemetry.cpuTempC != null) "CPU" else "Thermal",
                            subText = telemetry.thermalStatusLabel,
                            accentColor = tempColor,
                            secondaryColor = ChampagneGold
                        )
                        val fpsRatio = (telemetry.renderFps.toFloat() / telemetry.maxSupportedHz.coerceAtLeast(60)).coerceIn(0f, 1f)
                        CircularTelemetryMeter(
                            progress = fpsRatio,
                            valueText = "${telemetry.renderFps}",
                            label = "Frame Rate",
                            subText = "${telemetry.currentDisplayHz}Hz",
                            accentColor = PlatinumIvory,
                            secondaryColor = ChampagneGold
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = GlassDivider)
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LuxurySpecLabel(
                            icon = Icons.Rounded.DisplaySettings,
                            label = "${telemetry.currentDisplayHz}Hz / ${telemetry.maxSupportedHz}Hz",
                            tint = ChampagneGold
                        )
                        LuxurySpecLabel(
                            icon = Icons.Rounded.Wifi,
                            label = telemetry.networkPingMs?.let { "${telemetry.networkTypeLabel} • ${it}ms" }
                                ?: telemetry.networkTypeLabel,
                            tint = if (telemetry.wifiLowLatencyActive) EmeraldOptimal else PlatinumIvory
                        )
                        LuxurySpecLabel(
                            icon = Icons.Rounded.Thermostat,
                            label = String.format("%.1f°C • %d%%", telemetry.batteryTempC, telemetry.batteryLevel),
                            tint = statusColor
                        )
                    }
                }
            }

            // 4. Sovereign Rise of Kingdoms Concierge Card
            item {
                TacticalCard(borderColor = ImperialGold.copy(alpha = 0.55f), contentPadding = PaddingValues(16.dp)) {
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
                                size = 46.dp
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
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = { onLaunchRok(activity) },
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ImperialGold,
                                contentColor = ObsidianBg
                            ),
                            modifier = Modifier.testTag("boost_launch_rok_button")
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (rokGame?.isInstalled == true) "Launch" else "Engage")
                        }
                    }
                }
            }

            // 5. Minimalist Architectural Quick Dock
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AtelierActionPad(
                            title = "Memory",
                            subtitle = "${telemetry.ramAvailMb} MB free",
                            icon = Icons.Rounded.Memory,
                            accent = ChampagneGold,
                            testTag = "quick_tool_ram",
                            onClick = onNavigateToBooster,
                            modifier = Modifier.weight(1f)
                        )
                        AtelierActionPad(
                            title = "Purge Cache",
                            subtitle = "Safe wipe",
                            icon = Icons.Rounded.CleaningServices,
                            accent = EmeraldOptimal,
                            testTag = "quick_tool_cache",
                            onClick = onQuickCleanCache,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AtelierActionPad(
                            title = "Battle Mode",
                            subtitle = config.activeBattlePreset.shortLabel,
                            icon = Icons.Rounded.LocalFireDepartment,
                            accent = BurnishedBronze,
                            testTag = "quick_tool_battle",
                            onClick = onNavigateToBooster,
                            modifier = Modifier.weight(1f)
                        )
                        AtelierActionPad(
                            title = "Telemetry",
                            subtitle = "${telemetry.renderFps} FPS",
                            icon = Icons.Rounded.Speed,
                            accent = PlatinumIvory,
                            testTag = "quick_tool_monitor",
                            onClick = onNavigateToMonitor,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Surface(
                        onClick = onNavigateToGames,
                        shape = RoundedCornerShape(50),
                        color = GlassSurfaceTint,
                        border = BorderStroke(0.9.dp, ChampagneGold.copy(alpha = 0.42f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("quick_all_games_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 13.dp, horizontal = 18.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Private Game Vault (${uiState.trackedGames.size})",
                                style = MaterialTheme.typography.titleSmall,
                                color = PlatinumIvory
                            )
                            Icon(
                                imageVector = Icons.Rounded.ArrowForward,
                                contentDescription = "Open game vault",
                                tint = ChampagneGold,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LuxurySpecLabel(
    icon: ImageVector,
    label: String,
    tint: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(14.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}

@Composable
private fun AtelierActionPad(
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
        color = GlassSurfaceTint,
        border = BorderStroke(
            0.85.dp,
            Brush.linearGradient(listOf(accent.copy(alpha = 0.40f), GlassBorderSoft))
        )
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = accent.copy(alpha = 0.12f),
                border = BorderStroke(0.7.dp, accent.copy(alpha = 0.35f)),
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(18.dp))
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
