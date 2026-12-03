package com.example.ui.screens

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DisplaySettings
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ui.components.CircularTelemetryMeter
import com.example.ui.components.SectionHeader
import com.example.ui.components.TacticalCard
import com.example.ui.components.TelemetrySparklineChart
import com.example.ui.components.TransparencyNoticeCard
import com.example.ui.components.VitalMetricTile
import com.example.ui.theme.AmberWarm
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.EmeraldOptimal
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.TacticalCyan
import com.example.viewmodel.BoosterUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MonitorScreen(
    uiState: BoosterUiState,
    modifier: Modifier = Modifier
) {
    val telemetry = uiState.telemetry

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
                        text = "LIVE TELEMETRY HUD",
                        style = MaterialTheme.typography.labelSmall,
                        color = TacticalCyan
                    )
                    Text(
                        text = "Performance & Thermal Monitor",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${telemetry.deviceManufacturer} ${telemetry.deviceModel} • ${telemetry.androidVersionLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Circular Gauges Summary
            item {
                TacticalCard(glowAccent = ElectricPurple) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        val fpsNorm = (telemetry.renderFps.toFloat() / telemetry.maxSupportedHz.coerceAtLeast(60)).coerceIn(0f, 1f)
                        CircularTelemetryMeter(
                            progress = fpsNorm,
                            valueText = "${telemetry.renderFps}",
                            label = "Render FPS",
                            subText = "${telemetry.currentDisplayHz}Hz",
                            accentColor = TacticalCyan,
                            secondaryColor = NeonBlue
                        )
                        CircularTelemetryMeter(
                            progress = telemetry.ramUsagePercent / 100f,
                            valueText = "${telemetry.ramUsagePercent}%",
                            label = "RAM Load",
                            subText = "${telemetry.ramUsedMb}MB",
                            accentColor = NeonBlue,
                            secondaryColor = ElectricPurple
                        )
                        val tempVal = telemetry.cpuTempC ?: telemetry.batteryTempC
                        val tempColor = when {
                            tempVal >= 43f -> CrimsonAlert
                            tempVal >= 39f -> AmberWarm
                            else -> EmeraldOptimal
                        }
                        CircularTelemetryMeter(
                            progress = ((tempVal - 20f) / 35f).coerceIn(0.1f, 1f),
                            valueText = String.format("%.1f°", tempVal),
                            label = if (telemetry.cpuTempC != null) "CPU Temp" else "Device Temp",
                            subText = telemetry.thermalStatusLabel,
                            accentColor = tempColor,
                            secondaryColor = ElectricPurple
                        )
                    }
                }
            }

            // Hardware Sensor Cards
            item {
                TacticalCard(glowAccent = TacticalCyan) {
                    SectionHeader(
                        title = "Thermal & CPU Sensors",
                        subtitle = "Real Android sensor & sysfs readings",
                        icon = Icons.Rounded.Thermostat,
                        accentColor = ElectricPurple
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        VitalMetricTile(
                            label = "CPU Temperature",
                            value = telemetry.cpuTempC?.let { String.format("%.1f °C", it) } ?: "Restricted",
                            subValue = telemetry.cpuTempSource,
                            icon = Icons.Rounded.Thermostat,
                            accentColor = ElectricPurple,
                            modifier = Modifier.weight(1f)
                        )
                        VitalMetricTile(
                            label = "Device / Battery",
                            value = String.format("%.1f °C", telemetry.batteryTempC),
                            subValue = telemetry.thermalHeadroom?.let {
                                String.format("Headroom: %.2f", it)
                            } ?: telemetry.thermalStatusLabel,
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
                            label = "CPU Load",
                            value = telemetry.cpuUsagePercent?.let { "$it%" } ?: "Restricted",
                            subValue = telemetry.cpuSourceLabel,
                            icon = Icons.Rounded.Memory,
                            accentColor = NeonBlue,
                            modifier = Modifier.weight(1f)
                        )
                        VitalMetricTile(
                            label = "Frame Pacing",
                            value = if (telemetry.frameTimeMs > 0f) String.format("%.1f ms", telemetry.frameTimeMs) else "-- ms",
                            subValue = "Jank events: ${telemetry.jankCount}",
                            icon = Icons.Rounded.Speed,
                            accentColor = TacticalCyan,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (telemetry.cpuCoreFreqsMhz.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Live CPU Core Frequencies (MHz)",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            telemetry.cpuCoreFreqsMhz.forEachIndexed { idx, mhz ->
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Text(
                                        text = "Core $idx: ${mhz} MHz",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TacticalCyan,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Live Sparklines
            item {
                TacticalCard(glowAccent = NeonBlue) {
                    SectionHeader(
                        title = "Real-Time Telemetry Graphs",
                        subtitle = "Live sampling while Monitor is active",
                        icon = Icons.Rounded.Speed,
                        accentColor = NeonBlue
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    TelemetrySparklineChart(
                        values = uiState.fpsHistory,
                        minValue = 0f,
                        maxValue = telemetry.maxSupportedHz.coerceAtLeast(60).toFloat(),
                        lineColor = TacticalCyan,
                        label = "Render FPS (Choreographer)",
                        currentReading = "${telemetry.renderFps} FPS"
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    TelemetrySparklineChart(
                        values = uiState.tempHistory,
                        minValue = 20f,
                        maxValue = 50f,
                        lineColor = ElectricPurple,
                        label = "Device Temperature (°C)",
                        currentReading = String.format("%.1f °C", telemetry.batteryTempC)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    TelemetrySparklineChart(
                        values = uiState.ramHistory,
                        minValue = 0f,
                        maxValue = 100f,
                        lineColor = NeonBlue,
                        label = "RAM Utilization (%)",
                        currentReading = "${telemetry.ramUsedMb} / ${telemetry.ramTotalMb} MB"
                    )
                }
            }

            // Hardware Display Modes
            item {
                TacticalCard {
                    SectionHeader(
                        title = "Hardware Display Modes",
                        subtitle = "Detected via Display.supportedModes",
                        icon = Icons.Rounded.DisplaySettings,
                        accentColor = TacticalCyan
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    uiState.displayModes.take(6).forEach { mode ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${mode.width} × ${mode.height}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${String.format("%.2f", mode.rawRefreshRate)} Hz" +
                                    if (mode.isCurrent) " • ACTIVE" else "",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (mode.isCurrent) EmeraldOptimal else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    TransparencyNoticeCard(
                        title = "Non-Root Telemetry Note",
                        body = "Android 14–16 SELinux restricts third-party apps from reading some kernel /sys/class/thermal nodes or another full-screen game's SurfaceFlinger FPS without Root/Shizuku. Available hardware metrics are displayed honestly."
                    )
                }
            }
        }
    }
}
