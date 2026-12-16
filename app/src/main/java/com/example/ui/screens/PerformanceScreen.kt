package com.example.ui.screens

import android.app.Activity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DisplaySettings
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.BackgroundAppInfo
import com.example.model.GraphicsTier
import com.example.model.PowerProfile
import com.example.ui.components.CircularTelemetryMeter
import com.example.ui.components.GlassBadge
import com.example.ui.components.GlassChipPill
import com.example.ui.components.SectionHeader
import com.example.ui.components.TacticalCard
import com.example.ui.components.TelemetrySparklineChart
import com.example.ui.components.TransparencyNoticeCard
import com.example.ui.components.VitalMetricTile
import com.example.ui.theme.AmberWarm
import com.example.ui.theme.CobaltBright
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.EmeraldOptimal
import com.example.ui.theme.GlassBorderSoft
import com.example.ui.theme.GlassDivider
import com.example.ui.theme.GlassSurfaceBottom
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.VioletPulse
import com.example.viewmodel.BoosterUiState
import kotlin.math.roundToInt

private enum class PerfSectionFilter(val label: String) {
    ALL("All"),
    TELEMETRY("Monitor"),
    GRAPHICS("Display & GFX"),
    BATTERY("Battery & RAM")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PerformanceScreen(
    uiState: BoosterUiState,
    onSelectTier: (GraphicsTier) -> Unit,
    onSelectPowerProfile: (Activity?, PowerProfile) -> Unit,
    onApplyRefreshRate: (Activity?, Int) -> Unit,
    onApplyResolution: (Activity?, String) -> Unit,
    onApplyBrightness: (Int) -> Unit,
    onSelectThermalThreshold: (Float) -> Unit,
    onOpenDisplaySettings: () -> Unit,
    onOpenBatterySettings: () -> Unit,
    onCloseBackgroundApp: (BackgroundAppInfo) -> Unit,
    onTrimAllBackgroundApps: () -> Unit,
    onOpenAppDetails: (String) -> Unit,
    onOpenUsageAccess: () -> Unit,
    onRefreshApps: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val telemetry = uiState.telemetry
    val config = uiState.rokConfig
    val currentTier = config.currentTier()

    var selectedFilter by remember { mutableStateOf(PerfSectionFilter.ALL) }

    val uniqueRates = remember(uiState.displayModes) {
        uiState.displayModes.map { it.refreshRateHz }.distinct().sorted().ifEmpty { listOf(60, 90, 120) }
    }
    val uniqueResolutions = remember(uiState.displayModes) {
        uiState.displayModes.map { it.resolutionLabel }.distinct()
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
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Column {
                        Text("HARDWARE TELEMETRY & TUNING", style = MaterialTheme.typography.labelSmall, color = CobaltBright)
                        Text("Performance Studio", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(PerfSectionFilter.entries) { filter ->
                            GlassChipPill(
                                text = filter.label,
                                selected = selectedFilter == filter,
                                accentColor = ElectricBlue,
                                onClick = { selectedFilter = filter }
                            )
                        }
                    }
                }
            }

            if (selectedFilter == PerfSectionFilter.ALL || selectedFilter == PerfSectionFilter.TELEMETRY) {
                // Live Subdials + GPU + CPU + Thermal + Sparklines
                item {
                    TacticalCard(glowAccent = ElectricBlue) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            CircularTelemetryMeter(
                                progress = (telemetry.renderFps.toFloat() / telemetry.maxSupportedHz.coerceAtLeast(60)).coerceIn(0f, 1f),
                                valueText = "${telemetry.renderFps}",
                                label = "Render FPS",
                                subText = "${telemetry.currentDisplayHz}Hz",
                                accentColor = CyberCyan,
                                secondaryColor = ElectricBlue
                            )
                            CircularTelemetryMeter(
                                progress = telemetry.ramUsagePercent / 100f,
                                valueText = "${telemetry.ramUsagePercent}%",
                                label = "RAM Load",
                                subText = "${telemetry.ramAvailMb}MB free",
                                accentColor = ElectricBlue,
                                secondaryColor = VioletPulse
                            )
                            val primaryTemp = telemetry.cpuTempC ?: telemetry.batteryTempC
                            CircularTelemetryMeter(
                                progress = ((primaryTemp - 20f) / 35f).coerceIn(0.1f, 1f),
                                valueText = String.format("%.1f°", primaryTemp),
                                label = if (telemetry.cpuTempC != null) "CPU Temp" else "Device Temp",
                                subText = telemetry.thermalStatusLabel,
                                accentColor = if (primaryTemp >= 42f) CrimsonAlert else EmeraldOptimal,
                                secondaryColor = ElectricBlue
                            )
                        }
                    }
                }

                item {
                    TacticalCard(glowAccent = ElectricPurple) {
                        SectionHeader(
                            title = "CPU & GPU Hardware",
                            subtitle = "${telemetry.cpuCoreCount} Cores • ${telemetry.cpuAbiLabel}",
                            icon = Icons.Rounded.GraphicEq,
                            accentColor = VioletPulse
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            VitalMetricTile(
                                label = "GPU Renderer",
                                value = telemetry.gpuInfo.renderer,
                                subValue = "${telemetry.gpuInfo.vendor} • ${telemetry.gpuInfo.glesVersion}",
                                icon = Icons.Rounded.GraphicEq,
                                accentColor = VioletPulse,
                                modifier = Modifier.weight(1f)
                            )
                            VitalMetricTile(
                                label = "CPU Utilization",
                                value = telemetry.cpuUsagePercent?.let { "$it%" } ?: "SELinux",
                                subValue = telemetry.cpuSourceLabel,
                                icon = Icons.Rounded.Memory,
                                accentColor = CobaltBright,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            VitalMetricTile(
                                label = "Frame Pacing",
                                value = if (telemetry.frameTimeMs > 0f) String.format("%.1f ms", telemetry.frameTimeMs) else "-- ms",
                                subValue = "Jank events: ${telemetry.jankCount}",
                                icon = Icons.Rounded.Speed,
                                accentColor = CyberCyan,
                                modifier = Modifier.weight(1f)
                            )
                            VitalMetricTile(
                                label = "Thermal Headroom",
                                value = telemetry.thermalHeadroom?.let { String.format("%.2f", it) } ?: telemetry.thermalStatusLabel,
                                subValue = "CPU Temp: ${telemetry.cpuTempC?.let { String.format("%.1f°C", it) } ?: "Battery fallback"}",
                                icon = Icons.Rounded.Thermostat,
                                accentColor = if (telemetry.batteryTempC >= 41f) CrimsonAlert else EmeraldOptimal,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        if (telemetry.cpuCoreFreqsMhz.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                telemetry.cpuCoreFreqsMhz.forEachIndexed { idx, mhz ->
                                    GlassBadge(text = "C$idx: ${mhz}MHz", accentColor = CobaltBright)
                                }
                            }
                        }
                    }
                }

                item {
                    TacticalCard {
                        SectionHeader(
                            title = "Real-Time Telemetry Graphs",
                            subtitle = "Live hardware sampling",
                            icon = Icons.Rounded.Speed,
                            accentColor = CyberCyan
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        TelemetrySparklineChart(
                            values = uiState.fpsHistory,
                            minValue = 0f,
                            maxValue = telemetry.maxSupportedHz.coerceAtLeast(60).toFloat(),
                            lineColor = CyberCyan,
                            label = "Render FPS (Choreographer)",
                            currentReading = "${telemetry.renderFps} FPS"
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        TelemetrySparklineChart(
                            values = uiState.tempHistory,
                            minValue = 20f,
                            maxValue = 50f,
                            lineColor = VioletPulse,
                            label = "Device Temperature (°C)",
                            currentReading = String.format("%.1f °C", telemetry.batteryTempC)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        TelemetrySparklineChart(
                            values = uiState.ramHistory,
                            minValue = 0f,
                            maxValue = 100f,
                            lineColor = ElectricBlue,
                            label = "RAM Usage (%)",
                            currentReading = "${telemetry.ramUsedMb} / ${telemetry.ramTotalMb} MB"
                        )
                    }
                }
            }

            if (selectedFilter == PerfSectionFilter.ALL || selectedFilter == PerfSectionFilter.GRAPHICS) {
                item {
                    TacticalCard(glowAccent = ElectricBlue) {
                        SectionHeader(
                            title = "Graphics, Refresh Rate & Resolution",
                            subtitle = "Active ${telemetry.currentDisplayHz}Hz • ${telemetry.currentResolutionLabel}",
                            icon = Icons.Rounded.DisplaySettings,
                            accentColor = CobaltBright
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("Graphics Profile", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                        Spacer(modifier = Modifier.height(6.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            GraphicsTier.entries.forEach { tier ->
                                GlassChipPill(
                                    text = when (tier) {
                                        GraphicsTier.LOW -> "Low"
                                        GraphicsTier.BALANCED -> "Balanced"
                                        GraphicsTier.HIGH -> "High"
                                        GraphicsTier.ULTRA -> "Ultra"
                                    },
                                    selected = currentTier == tier,
                                    accentColor = ElectricBlue,
                                    onClick = { onSelectTier(tier) },
                                    modifier = Modifier.testTag("graphics_tier_card_${tier.name.lowercase()}")
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Display Refresh Rate (Supported Modes)", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                        Spacer(modifier = Modifier.height(6.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            uniqueRates.forEach { hz ->
                                GlassChipPill(
                                    text = "${hz}Hz",
                                    selected = telemetry.currentDisplayHz == hz,
                                    accentColor = CyberCyan,
                                    onClick = { onApplyRefreshRate(activity, hz) },
                                    modifier = Modifier.testTag("refresh_rate_chip_$hz")
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Display Resolution Mode", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                        Spacer(modifier = Modifier.height(6.dp))
                        if (uniqueResolutions.size > 1) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                uniqueResolutions.forEach { res ->
                                    GlassChipPill(
                                        text = res,
                                        selected = telemetry.currentResolutionLabel == res,
                                        accentColor = VioletPulse,
                                        onClick = { onApplyResolution(activity, res) }
                                    )
                                }
                            }
                        } else {
                            Text(
                                text = "Single native panel resolution reported by hardware (${telemetry.currentResolutionLabel.ifBlank { "Native" }}). Non-root apps cannot force lower framebuffer DPI.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Rounded.Brightness6, contentDescription = null, tint = CobaltBright, modifier = Modifier.size(16.dp))
                                Text("Quick Brightness (${uiState.manualBrightnessPercent}%)", style = MaterialTheme.typography.titleSmall)
                            }
                            if (!uiState.permissions.hasWriteSettings) {
                                GlassBadge(text = "NEEDS WRITE_SETTINGS", accentColor = AmberWarm)
                            }
                        }
                        Slider(
                            value = uiState.manualBrightnessPercent.toFloat(),
                            onValueChange = { onApplyBrightness(it.roundToInt()) },
                            valueRange = 20f..100f,
                            colors = SliderDefaults.colors(
                                thumbColor = CyberCyan,
                                activeTrackColor = ElectricBlue
                            ),
                            modifier = Modifier.testTag("brightness_slider")
                        )

                        OutlinedButton(
                            onClick = onOpenDisplaySettings,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(0.8.dp, GlassBorderSoft),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("open_system_display_settings")
                        ) {
                            Icon(Icons.Rounded.Settings, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("System Display Settings")
                        }
                    }
                }
            }

            if (selectedFilter == PerfSectionFilter.ALL || selectedFilter == PerfSectionFilter.BATTERY) {
                // Battery & Thermal Guardian
                item {
                    TacticalCard(glowAccent = ElectricPurple) {
                        SectionHeader(
                            title = "Battery & Thermal Monitor",
                            subtitle = "${telemetry.batteryLevel}% • ${telemetry.chargeSourceLabel} • Health: ${telemetry.batteryHealthLabel}",
                            icon = Icons.Rounded.BatteryChargingFull,
                            accentColor = EmeraldOptimal,
                            trailing = {
                                TextButton(onClick = onOpenBatterySettings) { Text("Power") }
                            }
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            VitalMetricTile(
                                label = "Battery Temp",
                                value = String.format("%.1f °C", telemetry.batteryTempC),
                                subValue = "Warn @ ${config.thermalWarningThresholdC.toInt()}°C",
                                icon = Icons.Rounded.Thermostat,
                                accentColor = if (telemetry.batteryTempC >= config.thermalWarningThresholdC) CrimsonAlert else EmeraldOptimal,
                                modifier = Modifier.weight(1f)
                            )
                            VitalMetricTile(
                                label = "Voltage / Current",
                                value = if (telemetry.batteryVoltageMv > 0) "${telemetry.batteryVoltageMv} mV" else "-- mV",
                                subValue = telemetry.batteryCurrentMa?.let { "${it} mA" } ?: telemetry.chargeSourceLabel,
                                icon = Icons.Rounded.BatteryChargingFull,
                                accentColor = CobaltBright,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("Power Profile", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PowerProfile.entries.forEach { profile ->
                                GlassChipPill(
                                    text = profile.shortLabel,
                                    selected = config.powerProfile == profile,
                                    accentColor = VioletPulse,
                                    onClick = { onSelectPowerProfile(activity, profile) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("Thermal Alert Threshold", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                        Spacer(modifier = Modifier.height(6.dp))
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

                // Background Process Management
                item {
                    TacticalCard {
                        SectionHeader(
                            title = "Background App Management",
                            subtitle = "${telemetry.ramAvailMb} MB free of ${telemetry.ramTotalMb} MB",
                            icon = Icons.Rounded.Memory,
                            accentColor = CobaltBright,
                            trailing = {
                                TextButton(
                                    onClick = onRefreshApps,
                                    modifier = Modifier.testTag("refresh_bg_apps_button")
                                ) {
                                    Icon(Icons.Rounded.Refresh, contentDescription = "Scan", modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Scan")
                                }
                            }
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { (telemetry.ramUsagePercent / 100f).coerceIn(0f, 1f) },
                            color = if (telemetry.ramUsagePercent > 85) CrimsonAlert else ElectricBlue,
                            trackColor = GlassSurfaceBottom.copy(alpha = 0.14f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(50))
                        )
                        if (!uiState.permissions.hasUsageAccess) {
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedButton(
                                onClick = onOpenUsageAccess,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(0.9.dp, AmberWarm.copy(alpha = 0.7f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = AmberWarm),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("ram_grant_usage_button")
                            ) {
                                Text("Grant Usage Access to Rank Active Apps")
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        if (uiState.backgroundApps.isEmpty()) {
                            Text("No heavy background apps detected.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("${uiState.backgroundApps.size} eligible apps", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Surface(
                                    onClick = onTrimAllBackgroundApps,
                                    shape = RoundedCornerShape(10.dp),
                                    color = ElectricBlue.copy(alpha = 0.16f),
                                    border = BorderStroke(0.9.dp, ElectricBlue.copy(alpha = 0.55f)),
                                    modifier = Modifier.testTag("trim_all_bg_button")
                                ) {
                                    Text("Trim All", style = MaterialTheme.typography.labelSmall, color = CobaltBright, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
                                }
                            }
                            uiState.backgroundApps.take(6).forEachIndexed { idx, app ->
                                if (idx > 0) HorizontalDivider(color = GlassDivider)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(app.appName, style = MaterialTheme.typography.titleSmall, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Surface(
                                            onClick = { onCloseBackgroundApp(app) },
                                            shape = RoundedCornerShape(10.dp),
                                            color = ElectricBlue.copy(alpha = 0.14f),
                                            border = BorderStroke(0.8.dp, ElectricBlue.copy(alpha = 0.45f)),
                                            modifier = Modifier.testTag("close_bg_$idx")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(Icons.Rounded.Close, contentDescription = null, tint = CobaltBright, modifier = Modifier.size(13.dp))
                                                Text("Trim", style = MaterialTheme.typography.labelSmall, color = CobaltBright)
                                            }
                                        }
                                        TextButton(
                                            onClick = { onOpenAppDetails(app.packageName) },
                                            modifier = Modifier.testTag("app_info_bg_$idx")
                                        ) {
                                            Text("Stop", style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        TransparencyNoticeCard(
                            title = "Android 10–16 Monitoring Scope",
                            body = "SELinux blocks non-root apps from reading kernel CPU thermal nodes or third-party game SurfaceFlinger FPS. Unavailable sensors are clearly marked rather than simulated."
                        )
                    }
                }
            }
        }
    }
}
