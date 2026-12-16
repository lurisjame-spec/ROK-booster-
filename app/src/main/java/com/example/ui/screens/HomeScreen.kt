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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.Wifi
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.PowerProfile
import com.example.model.TrackedGame
import com.example.ui.components.AppPackageIcon
import com.example.ui.components.CyberBoostReactor
import com.example.ui.components.FloatingHudOverlayDialog
import com.example.ui.components.GlassBadge
import com.example.ui.components.GlassChipPill
import com.example.ui.components.TacticalCard
import com.example.ui.components.VitalMetricTile
import com.example.ui.theme.AmberWarm
import com.example.ui.theme.CobaltBright
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.EmeraldOptimal
import com.example.ui.theme.GlassBorderSoft
import com.example.ui.theme.GlassSurfaceBottom
import com.example.ui.theme.GlassSurfaceTint
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.VioletPulse
import com.example.viewmodel.BoosterUiState

@Composable
fun HomeScreen(
    uiState: BoosterUiState,
    onBoostClick: (Activity?) -> Unit,
    onToggleGamingMode: (Activity?, Boolean) -> Unit,
    onSelectPowerProfile: (Activity?, PowerProfile) -> Unit,
    onLaunchGame: (Activity?, TrackedGame) -> Unit,
    onTrimAll: () -> Unit,
    onNavigateToPerformance: () -> Unit,
    onNavigateToNetwork: () -> Unit,
    onNavigateToTools: () -> Unit,
    onNavigateToGames: () -> Unit,
    onOpenBatterySettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val telemetry = uiState.telemetry
    val config = uiState.rokConfig
    val readinessScore = telemetry.calculateReadinessScore()

    var showHudDialog by remember { mutableStateOf(false) }

    val statusColor = when {
        telemetry.thermalStatusLevel >= 3 || telemetry.batteryTempC >= 43f -> CrimsonAlert
        telemetry.isPowerSaveMode || telemetry.thermalStatusLevel == 2 -> AmberWarm
        else -> EmeraldOptimal
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 700.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Control Center Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "GAMING CONTROL CENTER",
                            style = MaterialTheme.typography.labelSmall,
                            color = CobaltBright
                        )
                        Text(
                            text = "RoK Booster",
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = "${telemetry.deviceManufacturer} ${telemetry.deviceModel} • ${telemetry.gpuInfo.renderer}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GlassBadge(
                            text = if (uiState.globalStats.gamingModeActive) "ENGAGED" else "STANDBY",
                            accentColor = if (uiState.globalStats.gamingModeActive) EmeraldOptimal else CobaltBright
                        )
                        Switch(
                            checked = uiState.globalStats.gamingModeActive,
                            onCheckedChange = { onToggleGamingMode(activity, it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = ObsidianBg,
                                checkedTrackColor = ElectricBlue
                            ),
                            modifier = Modifier.testTag("gaming_mode_switch")
                        )
                    }
                }
            }

            if (telemetry.isPowerSaveMode) {
                item {
                    TacticalCard(borderColor = AmberWarm.copy(alpha = 0.55f), contentPadding = PaddingValues(13.dp)) {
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
                                    Text("System Battery Saver Active", style = MaterialTheme.typography.titleSmall, color = AmberWarm)
                                    Text("Limits CPU clocks and high refresh rate.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            OutlinedButton(
                                onClick = onOpenBatterySettings,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(0.8.dp, AmberWarm.copy(alpha = 0.6f)),
                                modifier = Modifier.testTag("disable_battery_saver_button")
                            ) {
                                Text("Adjust", color = AmberWarm)
                            }
                        }
                    }
                }
            }

            // 2. Hero Command Deck (Power Profile + Boost Core)
            item {
                TacticalCard(glowAccent = ElectricBlue) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Power Mode",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary
                        )
                        GlassBadge(
                            text = "Readiness $readinessScore%",
                            accentColor = if (readinessScore >= 75) EmeraldOptimal else AmberWarm
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PowerProfile.entries.forEach { profile ->
                            GlassChipPill(
                                text = profile.shortLabel,
                                selected = config.powerProfile == profile,
                                accentColor = if (profile == PowerProfile.GAMING_POWER) VioletPulse else ElectricBlue,
                                onClick = { onSelectPowerProfile(activity, profile) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("power_profile_${profile.name.lowercase()}")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CyberBoostReactor(
                            isBoosting = uiState.isBoosting,
                            isGamingModeActive = uiState.globalStats.gamingModeActive,
                            ramUsagePercent = telemetry.ramUsagePercent,
                            readinessScore = readinessScore,
                            onClick = { onBoostClick(activity) }
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GlassBadge(
                            text = "${config.currentTargetHz()}Hz • ${config.currentTier().name}",
                            accentColor = CobaltBright
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        GlassBadge(
                            text = telemetry.networkPingMs?.let { "${it}ms Ping" } ?: telemetry.networkTypeLabel,
                            accentColor = if (telemetry.wifiLowLatencyActive) EmeraldOptimal else VioletPulse
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        GlassBadge(
                            text = "${uiState.globalStats.totalBoostCount} Boosts",
                            accentColor = CyberCyan
                        )
                    }

                    telemetry.readinessAdvice()?.let { advice ->
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = AmberWarm.copy(alpha = 0.08f),
                            border = BorderStroke(0.8.dp, AmberWarm.copy(alpha = 0.36f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = AmberWarm, modifier = Modifier.size(16.dp))
                                Text(advice, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                            }
                        }
                    }

                    AnimatedVisibility(visible = uiState.lastBoostResult != null) {
                        uiState.lastBoostResult?.let { result ->
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = GlassSurfaceBottom.copy(alpha = 0.06f),
                                border = BorderStroke(0.8.dp, EmeraldOptimal.copy(alpha = 0.36f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 12.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(11.dp),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldOptimal, modifier = Modifier.size(16.dp))
                                        Text("Optimization Applied", style = MaterialTheme.typography.titleSmall, color = EmeraldOptimal)
                                    }
                                    result.summaryLines.take(4).forEach { line ->
                                        Text("• $line", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 3. Real-Time 4-Sensor Telemetry Matrix
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        VitalMetricTile(
                            label = "RAM Memory",
                            value = "${telemetry.ramUsagePercent}%",
                            subValue = "${telemetry.ramAvailMb} MB free",
                            icon = Icons.Rounded.Memory,
                            accentColor = ElectricBlue,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onNavigateToPerformance() }
                        )
                        VitalMetricTile(
                            label = "CPU / Load",
                            value = telemetry.cpuUsagePercent?.let { "$it%" } ?: "${telemetry.cpuCoreCount} Cores",
                            subValue = if (telemetry.cpuCoreFreqsMhz.isNotEmpty()) "${telemetry.cpuCoreFreqsMhz.max()} MHz peak" else telemetry.cpuSourceLabel,
                            icon = Icons.Rounded.Speed,
                            accentColor = VioletPulse,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onNavigateToPerformance() }
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        VitalMetricTile(
                            label = "Render FPS",
                            value = "${telemetry.renderFps} FPS",
                            subValue = "${telemetry.currentDisplayHz}Hz / ${telemetry.maxSupportedHz}Hz",
                            icon = Icons.Rounded.Speed,
                            accentColor = CyberCyan,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onNavigateToPerformance() }
                        )
                        VitalMetricTile(
                            label = "Thermal",
                            value = String.format("%.1f °C", telemetry.cpuTempC ?: telemetry.batteryTempC),
                            subValue = "${telemetry.thermalStatusLabel} • ${telemetry.batteryLevel}%",
                            icon = Icons.Rounded.Thermostat,
                            accentColor = statusColor,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onNavigateToPerformance() }
                        )
                    }
                }
            }

            // 4. Quick Launch Game Strip
            item {
                TacticalCard(glowAccent = ElectricPurple) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Quick Game Launcher", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text("${uiState.trackedGames.size} games configured", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        OutlinedButton(
                            onClick = onNavigateToGames,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(0.8.dp, GlassBorderSoft),
                            modifier = Modifier.testTag("quick_all_games_button")
                        ) {
                            Text("All Games")
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(Icons.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(15.dp))
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        itemsIndexed(uiState.trackedGames.take(6), key = { _, g -> g.packageName }) { idx, game ->
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = GlassSurfaceBottom.copy(alpha = 0.08f),
                                border = BorderStroke(0.85.dp, if (game.isPrimaryRok) CobaltBright.copy(alpha = 0.55f) else GlassBorderSoft),
                                modifier = Modifier.width(156.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(11.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        AppPackageIcon(packageName = game.packageName, isPrimaryRok = game.isPrimaryRok, size = 36.dp)
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(game.displayName, style = MaterialTheme.typography.titleSmall, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text("${game.preferredHz}Hz", style = MaterialTheme.typography.labelSmall, color = CobaltBright)
                                        }
                                    }
                                    Button(
                                        onClick = { onLaunchGame(activity, game) },
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue, contentColor = ObsidianBg),
                                        contentPadding = PaddingValues(vertical = 6.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("home_quick_launch_$idx")
                                    ) {
                                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(if (game.isInstalled) "Play" else "Boost", style = MaterialTheme.typography.labelLarge)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 5. Control Shortcuts
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HomeUtilityPad(
                        title = "Quick HUD",
                        subtitle = "Floating panel",
                        icon = Icons.Rounded.PictureInPictureAlt,
                        accent = VioletPulse,
                        testTag = "home_hud_button",
                        onClick = { showHudDialog = true },
                        modifier = Modifier.weight(1f)
                    )
                    HomeUtilityPad(
                        title = "Network",
                        subtitle = telemetry.networkPingMs?.let { "${it}ms ping" } ?: "Speed & DNS",
                        icon = Icons.Rounded.Wifi,
                        accent = CyberCyan,
                        testTag = "home_network_button",
                        onClick = onNavigateToNetwork,
                        modifier = Modifier.weight(1f)
                    )
                    HomeUtilityPad(
                        title = "Cleaner",
                        subtitle = "Storage & Junk",
                        icon = Icons.Rounded.CleaningServices,
                        accent = EmeraldOptimal,
                        testTag = "home_cleaner_button",
                        onClick = onNavigateToTools,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }

    if (showHudDialog) {
        FloatingHudOverlayDialog(
            telemetry = telemetry,
            isGamingModeActive = uiState.globalStats.gamingModeActive,
            onBoostNow = {
                onBoostClick(activity)
                showHudDialog = false
            },
            onTrimAll = {
                onTrimAll()
                showHudDialog = false
            },
            onDismiss = { showHudDialog = false }
        )
    }
}

@Composable
private fun HomeUtilityPad(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.small,
        color = GlassSurfaceTint,
        border = BorderStroke(0.85.dp, accent.copy(alpha = 0.38f)),
        modifier = modifier.testTag(testTag)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(20.dp))
            Text(title, style = MaterialTheme.typography.titleSmall, color = TextPrimary, maxLines = 1)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = accent, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
