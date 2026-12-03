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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DisplaySettings
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.BackgroundAppInfo
import com.example.model.GraphicsTier
import com.example.ui.components.SectionHeader
import com.example.ui.components.TacticalCard
import com.example.ui.components.TelemetrySparklineChart
import com.example.ui.components.TransparencyNoticeCard
import com.example.ui.components.VitalMetricTile
import com.example.ui.theme.AmberWarm
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.EmeraldOptimal
import com.example.ui.theme.ImperialGold
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.TacticalCyan
import com.example.viewmodel.BoosterUiState
import com.example.viewmodel.formatBytes

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ToolsMonitorScreen(
    uiState: BoosterUiState,
    onApplyRefreshRate: (Activity?, Int) -> Unit,
    onOpenDisplaySettings: () -> Unit,
    onSelectGraphicsTier: (GraphicsTier) -> Unit,
    onCloseBackgroundApp: (BackgroundAppInfo) -> Unit,
    onOpenAppDetails: (String) -> Unit,
    onOpenUsageAccess: () -> Unit,
    onRefreshApps: () -> Unit,
    onCleanSafeCache: () -> Unit,
    onRescanCache: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val telemetry = uiState.telemetry
    val cache = uiState.cacheReport
    val currentTier = uiState.rokConfig.currentTier()

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. FPS, CPU & Temperature Monitor
            item {
                TacticalCard(borderColor = TacticalCyan.copy(alpha = 0.4f)) {
                    SectionHeader(
                        title = "FPS & Thermal Monitor",
                        subtitle = "Real-time hardware sensors & frame pacing",
                        icon = Icons.Rounded.Speed,
                        accentColor = TacticalCyan
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        VitalMetricTile(
                            label = "Render FPS",
                            value = "${telemetry.renderFps} FPS",
                            subValue = "Jank frames: ${telemetry.jankCount}",
                            icon = Icons.Rounded.Speed,
                            accentColor = EmeraldOptimal,
                            modifier = Modifier.weight(1f)
                        )
                        VitalMetricTile(
                            label = "Device Thermal",
                            value = telemetry.thermalStatusLabel,
                            subValue = telemetry.thermalHeadroom?.let {
                                String.format("Headroom: %.2f", it)
                            } ?: String.format("Battery: %.1f°C", telemetry.batteryTempC),
                            icon = Icons.Rounded.Thermostat,
                            accentColor = if (telemetry.batteryTempC >= 41f) CrimsonAlert else AmberWarm,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    TelemetrySparklineChart(
                        values = uiState.fpsHistory,
                        minValue = 0f,
                        maxValue = telemetry.maxSupportedHz.coerceAtLeast(60).toFloat(),
                        lineColor = EmeraldOptimal,
                        label = "Live Frame Pacing (Choreographer)",
                        currentReading = "${telemetry.renderFps} FPS (${String.format("%.1f", telemetry.frameTimeMs)} ms)"
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    TelemetrySparklineChart(
                        values = uiState.tempHistory,
                        minValue = 20f,
                        maxValue = 50f,
                        lineColor = AmberWarm,
                        label = "Battery Temperature History",
                        currentReading = String.format("%.1f °C", telemetry.batteryTempC)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    TelemetrySparklineChart(
                        values = uiState.ramHistory,
                        minValue = 0f,
                        maxValue = 100f,
                        lineColor = TacticalCyan,
                        label = "RAM Utilization History",
                        currentReading = "${telemetry.ramUsedMb} / ${telemetry.ramTotalMb} MB (${telemetry.ramUsagePercent}%)"
                    )

                    if (telemetry.cpuCoreFreqsMhz.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Live CPU Core Clocks (MHz • ${telemetry.cpuSourceLabel})",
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
                                        text = "C$idx: ${mhz}MHz",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TacticalCyan,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    TransparencyNoticeCard(
                        title = "Telemetry Accuracy Note",
                        body = "FPS measures live Choreographer frame pacing. On non-root Android 14–16, reading external full-screen game FPS or locked /proc/stat CPU requires Shizuku/ADB or Xiaomi Game Turbo's native overlay."
                    )
                }
            }

            // 2. Refresh Rate Booster
            item {
                TacticalCard(borderColor = ImperialGold.copy(alpha = 0.35f)) {
                    SectionHeader(
                        title = "Refresh Rate Booster",
                        subtitle = "Active: ${telemetry.currentDisplayHz}Hz • Max Hardware: ${telemetry.maxSupportedHz}Hz",
                        icon = Icons.Rounded.DisplaySettings,
                        accentColor = ImperialGold
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    val uniqueRates = uiState.displayModes
                        .map { it.refreshRateHz }
                        .distinct()
                        .sorted()
                        .ifEmpty { listOf(60) }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        uniqueRates.forEach { hz ->
                            val isCurrent = telemetry.currentDisplayHz == hz
                            FilterChip(
                                selected = isCurrent,
                                onClick = { onApplyRefreshRate(activity, hz) },
                                label = {
                                    Text(
                                        text = if (hz == telemetry.maxSupportedHz) "${hz}Hz (Max)" else "${hz}Hz",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ImperialGold.copy(alpha = 0.22f),
                                    selectedLabelColor = ImperialGold
                                ),
                                modifier = Modifier.testTag("refresh_rate_chip_$hz")
                            )
                        }
                    }

                    if (uiState.displayModes.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Detected Display Modes (${uiState.displayModes.size})",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        uiState.displayModes.take(5).forEach { mode ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${mode.width} × ${mode.height}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "${String.format("%.2f", mode.rawRefreshRate)} Hz" +
                                        if (mode.isCurrent) " (Active)" else "",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (mode.isCurrent) EmeraldOptimal else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = onOpenDisplaySettings,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("open_system_display_settings")
                    ) {
                        Icon(Icons.Rounded.Settings, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Open System Display Refresh Settings")
                    }
                }
            }

            // 3. Graphics Booster Profiles
            item {
                TacticalCard {
                    SectionHeader(
                        title = "Graphics Booster Profile",
                        subtitle = "Active: ${currentTier.title}",
                        icon = Icons.Rounded.GraphicEq,
                        accentColor = TacticalCyan
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    GraphicsTier.entries.forEach { tier ->
                        val selected = currentTier == tier
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = if (selected) {
                                TacticalCyan.copy(alpha = 0.14f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                            },
                            border = BorderStroke(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) TacticalCyan else ObsidianBorder
                            ),
                            onClick = { onSelectGraphicsTier(tier) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .testTag("graphics_tier_card_${tier.name.lowercase()}")
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = tier.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (selected) TacticalCyan else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "RoK: ${tier.rokFrameRate}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ImperialGold
                                    )
                                }
                                Text(
                                    text = tier.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // 4. RAM Booster
            item {
                TacticalCard {
                    SectionHeader(
                        title = "RAM Booster",
                        subtitle = "${telemetry.ramAvailMb} MB free of ${telemetry.ramTotalMb} MB",
                        icon = Icons.Rounded.Memory,
                        accentColor = TacticalCyan,
                        trailing = {
                            TextButton(
                                onClick = onRefreshApps,
                                modifier = Modifier.testTag("refresh_bg_apps_button")
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = "Refresh apps", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Scan")
                            }
                        }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { (telemetry.ramUsagePercent / 100f).coerceIn(0f, 1f) },
                        color = if (telemetry.ramUsagePercent > 85) CrimsonAlert else TacticalCyan,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                    )

                    if (!uiState.permissions.hasUsageAccess) {
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = onOpenUsageAccess,
                            border = BorderStroke(1.dp, AmberWarm),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = AmberWarm),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ram_grant_usage_button")
                        ) {
                            Text("Grant Usage Access to Rank Active Background Apps")
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    if (uiState.backgroundApps.isEmpty()) {
                        Text(
                            text = "No eligible background apps detected right now.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        uiState.backgroundApps.take(8).forEachIndexed { idx, app ->
                            if (idx > 0) HorizontalDivider(color = ObsidianBorder.copy(alpha = 0.5f))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = app.appName,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = app.packageName,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    OutlinedButton(
                                        onClick = { onCloseBackgroundApp(app) },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier.testTag("close_bg_${idx}")
                                    ) {
                                        Icon(Icons.Rounded.Close, contentDescription = "Trim", modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Trim", style = MaterialTheme.typography.labelSmall)
                                    }
                                    TextButton(
                                        onClick = { onOpenAppDetails(app.packageName) },
                                        modifier = Modifier.testTag("app_info_bg_${idx}")
                                    ) {
                                        Text("Stop", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 5. Cache Cleaner & Safe Storage
            item {
                TacticalCard(borderColor = EmeraldOptimal.copy(alpha = 0.35f)) {
                    SectionHeader(
                        title = "Safe Cache Cleaner",
                        subtitle = "Never touches game accounts, OBBs, or saved progress",
                        icon = Icons.Rounded.CleaningServices,
                        accentColor = EmeraldOptimal,
                        trailing = {
                            TextButton(
                                onClick = onRescanCache,
                                modifier = Modifier.testTag("rescan_cache_button")
                            ) {
                                Text("Scan")
                            }
                        }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    val usedStorage = (cache.internalTotalBytes - cache.internalFreeBytes).coerceAtLeast(0L)
                    val storageRatio = if (cache.internalTotalBytes > 0L) {
                        (usedStorage.toFloat() / cache.internalTotalBytes.toFloat()).coerceIn(0f, 1f)
                    } else 0f

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.Storage, contentDescription = null, tint = EmeraldOptimal, modifier = Modifier.size(16.dp))
                            Text("Internal Storage Free", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(
                            text = "${formatBytes(cache.internalFreeBytes)} / ${formatBytes(cache.internalTotalBytes)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { storageRatio },
                        color = EmeraldOptimal,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "App Temporary Cache",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Reclaimable safely: ${formatBytes(cache.ownAppCacheBytes)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = EmeraldOptimal
                            )
                        }
                        Button(
                            onClick = onCleanSafeCache,
                            enabled = !uiState.isScanningCache,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldOptimal,
                                contentColor = MaterialTheme.colorScheme.background
                            ),
                            modifier = Modifier.testTag("clean_safe_cache_button")
                        ) {
                            Text(if (uiState.isScanningCache) "Cleaning..." else "Clean Cache")
                        }
                    }

                    if (cache.appCacheInspectList.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Top App Caches (Tap to Clear in Android Settings)",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        cache.appCacheInspectList.take(6).forEachIndexed { idx, app ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = app.appName,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = formatBytes(app.cacheBytes ?: 0L),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ImperialGold,
                                    modifier = Modifier.padding(horizontal = 8.dp)
                                )
                                OutlinedButton(
                                    onClick = { onOpenAppDetails(app.packageName) },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                    modifier = Modifier.testTag("clear_app_cache_$idx")
                                ) {
                                    Text("Manage", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    } else {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Android 14–16 protects other apps' private cache folders. Grant Usage Access above to inspect exact cache sizes per game and jump straight to each app's Storage screen.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
