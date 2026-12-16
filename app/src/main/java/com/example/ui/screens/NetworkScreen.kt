package com.example.ui.screens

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
import androidx.compose.material.icons.rounded.CellTower
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.NetworkCheck
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Router
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.components.CircularTelemetryMeter
import com.example.ui.components.GlassBadge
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
import com.example.ui.theme.GlassSurfaceBottom
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.VioletPulse
import com.example.viewmodel.BoosterUiState
import com.example.viewmodel.formatBytes

@Composable
fun NetworkScreen(
    uiState: BoosterUiState,
    onRefreshPing: () -> Unit,
    onToggleWifiLowLatency: (Boolean) -> Unit,
    onRunStabilityTest: () -> Unit,
    onRunSpeedTest: () -> Unit,
    onOpenDnsSettings: () -> Unit,
    onOpenWifiSettings: () -> Unit,
    onOpenDataUsageSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val telemetry = uiState.telemetry
    val config = uiState.rokConfig
    val pingMs = telemetry.networkPingMs

    val pingAccent = when {
        pingMs == null -> AmberWarm
        pingMs <= 55 -> EmeraldOptimal
        pingMs <= 110 -> CobaltBright
        else -> CrimsonAlert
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
                Column {
                    Text("LATENCY & SIGNAL DIAGNOSTICS", style = MaterialTheme.typography.labelSmall, color = CobaltBright)
                    Text("Network Booster", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                }
            }

            // 1. Live Ping, Wi-Fi Signal & Low-Latency Lock
            item {
                TacticalCard(glowAccent = ElectricBlue) {
                    SectionHeader(
                        title = "Real-Time Ping & Wi-Fi Signal",
                        subtitle = "${telemetry.networkTypeLabel} • Band ${telemetry.wifiBandLabel}",
                        icon = Icons.Rounded.Wifi,
                        accentColor = CyberCyan,
                        trailing = {
                            TextButton(
                                onClick = onRefreshPing,
                                modifier = Modifier.testTag("refresh_ping_button")
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = "Ping", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Ping")
                            }
                        }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        CircularTelemetryMeter(
                            progress = pingMs?.let { (1f - (it / 200f)).coerceIn(0.08f, 1f) } ?: 0.1f,
                            valueText = pingMs?.let { "${it}ms" } ?: "--",
                            label = "Live Ping",
                            subText = if (pingMs == null) "Offline" else if (pingMs <= 60) "Low Latency" else "Moderate",
                            accentColor = pingAccent,
                            secondaryColor = ElectricBlue
                        )
                        val rssiProgress = telemetry.wifiRssiDbm?.let { ((it + 100) / 60f).coerceIn(0.05f, 1f) } ?: 0.25f
                        CircularTelemetryMeter(
                            progress = rssiProgress,
                            valueText = telemetry.wifiRssiDbm?.let { "${it}dBm" } ?: telemetry.wifiBandLabel,
                            label = "Wi-Fi Signal",
                            subText = telemetry.wifiLinkSpeedMbps?.let { "${it} Mbps" } ?: telemetry.networkTypeLabel,
                            accentColor = CobaltBright,
                            secondaryColor = VioletPulse
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    TelemetrySparklineChart(
                        values = uiState.pingHistory,
                        minValue = 0f,
                        maxValue = 180f,
                        lineColor = CyberCyan,
                        label = "Ping Latency History (ms)",
                        currentReading = pingMs?.let { "$it ms" } ?: "Offline"
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Wi-Fi Low-Latency Lock", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Text(
                                text = "Holds WIFI_MODE_FULL_LOW_LATENCY during active boosts",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Switch(
                            checked = config.wifiLowLatencyOnBoost,
                            onCheckedChange = onToggleWifiLowLatency,
                            colors = SwitchDefaults.colors(checkedThumbColor = ObsidianBg, checkedTrackColor = ElectricBlue),
                            modifier = Modifier.testTag("network_low_latency_switch")
                        )
                    }
                }
            }

            // 2. Network Stability & Jitter Test
            item {
                TacticalCard(glowAccent = ElectricPurple) {
                    SectionHeader(
                        title = "Network Stability Test",
                        subtitle = "10-sample burst probe for jitter & packet loss",
                        icon = Icons.Rounded.NetworkCheck,
                        accentColor = VioletPulse
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    if (uiState.isRunningStabilityTest) {
                        LinearProgressIndicator(
                            progress = { uiState.stabilityProgress },
                            color = VioletPulse,
                            trackColor = GlassSurfaceBottom.copy(alpha = 0.14f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(RoundedCornerShape(50))
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    uiState.stabilityResult?.let { stab ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            VitalMetricTile(
                                label = "Avg / Min-Max",
                                value = "${stab.avgPingMs} ms",
                                subValue = "${stab.minPingMs}–${stab.maxPingMs} ms",
                                icon = Icons.Rounded.NetworkCheck,
                                accentColor = CobaltBright,
                                modifier = Modifier.weight(1f)
                            )
                            VitalMetricTile(
                                label = "Jitter & Loss",
                                value = "${stab.jitterMs} ms",
                                subValue = "${stab.packetLossPercent}% loss",
                                icon = Icons.Rounded.Router,
                                accentColor = if (stab.packetLossPercent == 0) EmeraldOptimal else CrimsonAlert,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    Button(
                        onClick = onRunStabilityTest,
                        enabled = !uiState.isRunningStabilityTest,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricPurple, contentColor = TextPrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("run_stability_test_button")
                    ) {
                        Text(if (uiState.isRunningStabilityTest) "Probing Network..." else "Run 10-Probe Stability Test")
                    }
                }
            }

            // 3. Internet Speed Test
            item {
                TacticalCard(glowAccent = ElectricBlue) {
                    SectionHeader(
                        title = "Internet Speed Test",
                        subtitle = "On-demand download throughput probe (requires internet)",
                        icon = Icons.Rounded.Speed,
                        accentColor = CyberCyan
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    if (uiState.isRunningSpeedTest) {
                        LinearProgressIndicator(
                            progress = { uiState.speedTestProgress },
                            color = CyberCyan,
                            trackColor = GlassSurfaceBottom.copy(alpha = 0.14f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(RoundedCornerShape(50))
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                    uiState.speedTestResult?.let { speed ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = String.format("%.1f Mbps", speed.downloadMbps),
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = EmeraldOptimal
                                )
                                Text(
                                    text = "${formatBytes(speed.bytesTransferred)} in ${speed.durationMs}ms • ${speed.serverLabel}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            GlassBadge(text = "TESTED", accentColor = EmeraldOptimal)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                    Button(
                        onClick = onRunSpeedTest,
                        enabled = !uiState.isRunningSpeedTest,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue, contentColor = ObsidianBg),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("run_speed_test_button")
                    ) {
                        Text(if (uiState.isRunningSpeedTest) "Testing Speed..." else "Run Download Speed Test")
                    }
                }
            }

            // 4. Mobile Data Monitor & DNS Shortcuts
            item {
                TacticalCard {
                    SectionHeader(
                        title = "Mobile Data & DNS Shortcuts",
                        subtitle = "Session device counters via Android TrafficStats",
                        icon = Icons.Rounded.CellTower,
                        accentColor = CobaltBright
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        VitalMetricTile(
                            label = "Mobile Data",
                            value = formatBytes(telemetry.mobileRxBytes + telemetry.mobileTxBytes),
                            subValue = "RX ${formatBytes(telemetry.mobileRxBytes)}",
                            icon = Icons.Rounded.CellTower,
                            accentColor = VioletPulse,
                            modifier = Modifier.weight(1f)
                        )
                        VitalMetricTile(
                            label = "Total Boot Traffic",
                            value = formatBytes(telemetry.totalRxBytes + telemetry.totalTxBytes),
                            subValue = "TX ${formatBytes(telemetry.totalTxBytes)}",
                            icon = Icons.Rounded.Dns,
                            accentColor = CobaltBright,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onOpenDnsSettings,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(0.8.dp, GlassBorderSoft),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("open_dns_settings_button")
                        ) { Text("Private DNS", maxLines = 1) }
                        OutlinedButton(
                            onClick = onOpenWifiSettings,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(0.8.dp, GlassBorderSoft),
                            modifier = Modifier.weight(1f)
                        ) { Text("Wi-Fi", maxLines = 1) }
                        OutlinedButton(
                            onClick = onOpenDataUsageSettings,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(0.8.dp, GlassBorderSoft),
                            modifier = Modifier.weight(1f)
                        ) { Text("Data Usage", maxLines = 1) }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    TransparencyNoticeCard(
                        title = "Private DNS Gaming Tip",
                        body = "Android restricts third-party apps from changing system DNS silently without a VPN profile. Tap Private DNS to configure 1dot1dot1dot1.cloudflare-dns.com or dns.google directly in Android Settings."
                    )
                }
            }
        }
    }
}
