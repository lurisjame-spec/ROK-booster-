package com.example.ui.screens

import android.app.Activity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DisplaySettings
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.BackgroundAppInfo
import com.example.model.BattlePreset
import com.example.model.GraphicsTier
import com.example.model.RokPlayMode
import com.example.ui.components.GlassBadge
import com.example.ui.components.GlassChipPill
import com.example.ui.components.SectionHeader
import com.example.ui.components.TacticalCard
import com.example.ui.theme.AmberWarm
import com.example.ui.theme.BurnishedBronze
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.EmeraldOptimal
import com.example.ui.theme.GlassBorderSoft
import com.example.ui.theme.GlassDivider
import com.example.ui.theme.GlassSurfaceBottom
import com.example.ui.theme.ImperialGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PlatinumIvory
import com.example.viewmodel.BoosterUiState
import com.example.viewmodel.formatBytes

private enum class BoosterSectionFilter(val label: String) {
    ALL("All"),
    BATTLE("Battle"),
    DISPLAY("Graphics"),
    MEMORY("Memory")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BoosterScreen(
    uiState: BoosterUiState,
    onSelectPlayMode: (RokPlayMode) -> Unit,
    onSelectTier: (GraphicsTier) -> Unit,
    onApplyRefreshRate: (Activity?, Int) -> Unit,
    onOpenDisplaySettings: () -> Unit,
    onSelectBattlePreset: (BattlePreset) -> Unit,
    onActivateBattleMode: (Activity?, BattlePreset) -> Unit,
    onCloseBackgroundApp: (BackgroundAppInfo) -> Unit,
    onOpenAppDetails: (String) -> Unit,
    onOpenUsageAccess: () -> Unit,
    onRefreshApps: () -> Unit,
    onTrimAllBackgroundApps: () -> Unit,
    onCleanSafeCache: () -> Unit,
    onRescanCache: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val config = uiState.rokConfig
    val telemetry = uiState.telemetry
    val cache = uiState.cacheReport
    val currentTier = config.currentTier()
    val selectedPreset = config.activeBattlePreset
    val uniqueRates = uiState.displayModes
        .map { it.refreshRateHz }
        .distinct()
        .sorted()
        .ifEmpty { listOf(60, 90, 120) }

    var selectedFilter by remember { mutableStateOf(BoosterSectionFilter.ALL) }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Editorial Atelier Banner + Filter Strip
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(114.dp)
                            .clip(MaterialTheme.shapes.medium)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_battle_mode_1796308947380),
                            contentDescription = "Battle Mode tactical header",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            ObsidianBg.copy(alpha = 0.24f),
                                            ObsidianBg.copy(alpha = 0.94f)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.Bottom
                        ) {
                            Text(
                                text = "ATELIER TUNING CONSOLE",
                                style = MaterialTheme.typography.labelSmall,
                                color = ChampagneGold
                            )
                            Text(
                                text = "RoK & System Calibration",
                                style = MaterialTheme.typography.headlineMedium,
                                color = PlatinumIvory
                            )
                        }
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(BoosterSectionFilter.entries) { filter ->
                            GlassChipPill(
                                text = filter.label,
                                selected = selectedFilter == filter,
                                accentColor = ChampagneGold,
                                onClick = { selectedFilter = filter }
                            )
                        }
                    }
                }
            }

            // 1. RoK Battle Atelier
            if (selectedFilter == BoosterSectionFilter.ALL || selectedFilter == BoosterSectionFilter.BATTLE) {
                item {
                    TacticalCard(glowAccent = ChampagneGold) {
                        SectionHeader(
                            title = "RoK Battle Suite",
                            subtitle = "Dedicated calibration for city & war marches",
                            icon = Icons.Rounded.LocalFireDepartment,
                            accentColor = ImperialGold
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            RokPlayMode.entries.forEachIndexed { idx, mode ->
                                SegmentedButton(
                                    selected = config.activePlayMode == mode,
                                    onClick = { onSelectPlayMode(mode) },
                                    shape = SegmentedButtonDefaults.itemShape(idx, RokPlayMode.entries.size),
                                    colors = SegmentedButtonDefaults.colors(
                                        activeContainerColor = ChampagneGold.copy(alpha = 0.20f),
                                        activeContentColor = ChampagneGold,
                                        activeBorderColor = ChampagneGold.copy(alpha = 0.65f)
                                    ),
                                    modifier = Modifier.testTag("rok_mode_${mode.name.lowercase()}")
                                ) {
                                    Text(mode.title, style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(BattlePreset.entries) { preset ->
                                GlassChipPill(
                                    text = preset.shortLabel,
                                    selected = selectedPreset == preset,
                                    accentColor = ChampagneGold,
                                    onClick = { onSelectBattlePreset(preset) },
                                    modifier = Modifier.testTag("battle_preset_${preset.name.lowercase()}")
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = GlassSurfaceBottom.copy(alpha = 0.06f),
                            border = BorderStroke(0.8.dp, ChampagneGold.copy(alpha = 0.36f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = selectedPreset.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = PlatinumIvory
                                    )
                                    GlassBadge(
                                        text = "${selectedPreset.recommendedHz}Hz • <${selectedPreset.thermalAlertC.toInt()}°C" +
                                            (telemetry.networkPingMs?.let { " • ${it}ms" } ?: ""),
                                        accentColor = if (telemetry.wifiLowLatencyActive) EmeraldOptimal else ImperialGold
                                    )
                                }
                                Text(
                                    text = selectedPreset.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                selectedPreset.tacticalNotes.forEach { note ->
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Icon(
                                            Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = EmeraldOptimal,
                                            modifier = Modifier
                                                .padding(top = 2.dp)
                                                .size(14.dp)
                                        )
                                        Text(
                                            text = note,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = PlatinumIvory
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { onActivateBattleMode(activity, selectedPreset) },
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ChampagneGold,
                                contentColor = ObsidianBg
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("activate_battle_mode_button")
                        ) {
                            Icon(Icons.Rounded.Bolt, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Engage ${selectedPreset.shortLabel} Mode",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }

            // 2. Graphics & Refresh Rate Calibration
            if (selectedFilter == BoosterSectionFilter.ALL || selectedFilter == BoosterSectionFilter.DISPLAY) {
                item {
                    TacticalCard(glowAccent = BurnishedBronze) {
                        SectionHeader(
                            title = "Graphics Calibration",
                            subtitle = currentTier.subtitle,
                            icon = Icons.Rounded.GraphicEq,
                            accentColor = ChampagneGold
                        )
                        Spacer(modifier = Modifier.height(12.dp))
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
                                    accentColor = ChampagneGold,
                                    onClick = { onSelectTier(tier) },
                                    modifier = Modifier.testTag("graphics_tier_card_${tier.name.lowercase()}")
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = GlassSurfaceBottom.copy(alpha = 0.06f),
                            border = BorderStroke(0.8.dp, GlassBorderSoft),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Rounded.Shield, contentDescription = null, tint = ImperialGold, modifier = Modifier.size(16.dp))
                                    Text("RoK In-Game Spec Sheet", style = MaterialTheme.typography.titleSmall, color = ImperialGold)
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    AtelierSpecCell("Frame Rate", currentTier.rokFrameRate, Modifier.weight(1f))
                                    AtelierSpecCell("Quality", currentTier.rokQuality, Modifier.weight(1f))
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    AtelierSpecCell("Simple Display", currentTier.rokSimpleDisplay, Modifier.weight(1f))
                                    AtelierSpecCell("Particles", currentTier.rokParticles, Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }

                item {
                    TacticalCard(glowAccent = ChampagneGold) {
                        SectionHeader(
                            title = "Display Refresh Rate",
                            subtitle = "Active ${telemetry.currentDisplayHz}Hz • Panel Max ${telemetry.maxSupportedHz}Hz",
                            icon = Icons.Rounded.DisplaySettings,
                            accentColor = PlatinumIvory
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            uniqueRates.forEach { hz ->
                                GlassChipPill(
                                    text = if (hz == telemetry.maxSupportedHz) "${hz}Hz Max" else "${hz}Hz",
                                    selected = telemetry.currentDisplayHz == hz,
                                    accentColor = ChampagneGold,
                                    onClick = { onApplyRefreshRate(activity, hz) },
                                    modifier = Modifier.testTag("refresh_rate_chip_$hz")
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedButton(
                            onClick = onOpenDisplaySettings,
                            shape = RoundedCornerShape(50),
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

            // 3. Memory & Safe Cache Atelier
            if (selectedFilter == BoosterSectionFilter.ALL || selectedFilter == BoosterSectionFilter.MEMORY) {
                item {
                    TacticalCard(glowAccent = BurnishedBronze) {
                        SectionHeader(
                            title = "Memory Optimization",
                            subtitle = "${telemetry.ramAvailMb} MB free of ${telemetry.ramTotalMb} MB",
                            icon = Icons.Rounded.Memory,
                            accentColor = ChampagneGold,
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
                        Spacer(modifier = Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { (telemetry.ramUsagePercent / 100f).coerceIn(0f, 1f) },
                            color = if (telemetry.ramUsagePercent > 85) CrimsonAlert else ChampagneGold,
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
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(0.9.dp, AmberWarm.copy(alpha = 0.7f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = AmberWarm),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("ram_grant_usage_button")
                            ) {
                                Text("Grant Usage Access to Rank Background Apps")
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        if (uiState.backgroundApps.isEmpty()) {
                            Text(
                                text = "Memory looks clean right now.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${uiState.backgroundApps.size} recent non-game apps",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Surface(
                                    onClick = onTrimAllBackgroundApps,
                                    shape = RoundedCornerShape(50),
                                    color = ChampagneGold.copy(alpha = 0.16f),
                                    border = BorderStroke(0.9.dp, ChampagneGold.copy(alpha = 0.55f)),
                                    modifier = Modifier.testTag("trim_all_bg_button")
                                ) {
                                    Text(
                                        text = "Trim All",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ChampagneGold,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                            uiState.backgroundApps.take(5).forEachIndexed { idx, app ->
                                if (idx > 0) HorizontalDivider(color = GlassDivider)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = app.appName,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = PlatinumIvory,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            onClick = { onCloseBackgroundApp(app) },
                                            shape = RoundedCornerShape(50),
                                            color = ChampagneGold.copy(alpha = 0.13f),
                                            border = BorderStroke(0.8.dp, ChampagneGold.copy(alpha = 0.45f)),
                                            modifier = Modifier.testTag("close_bg_$idx")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(Icons.Rounded.Close, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(13.dp))
                                                Text("Trim", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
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
                    }
                }

                item {
                    TacticalCard(borderColor = EmeraldOptimal.copy(alpha = 0.36f)) {
                        SectionHeader(
                            title = "Safe Cache Purge",
                            subtitle = "Accounts, OBBs & saves remain untouched",
                            icon = Icons.Rounded.CleaningServices,
                            accentColor = EmeraldOptimal,
                            trailing = {
                                TextButton(
                                    onClick = onRescanCache,
                                    modifier = Modifier.testTag("rescan_cache_button")
                                ) { Text("Scan") }
                            }
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        val usedStorage = (cache.internalTotalBytes - cache.internalFreeBytes).coerceAtLeast(0L)
                        val ratio = if (cache.internalTotalBytes > 0L) {
                            (usedStorage.toFloat() / cache.internalTotalBytes.toFloat()).coerceIn(0f, 1f)
                        } else 0f
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Rounded.Storage, contentDescription = null, tint = EmeraldOptimal, modifier = Modifier.size(16.dp))
                                Text("Free Storage", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(
                                text = "${formatBytes(cache.internalFreeBytes)} / ${formatBytes(cache.internalTotalBytes)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = PlatinumIvory
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { ratio },
                            color = EmeraldOptimal,
                            trackColor = GlassSurfaceBottom.copy(alpha = 0.14f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(50))
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Temp Cache", style = MaterialTheme.typography.titleSmall, color = PlatinumIvory)
                                Text(formatBytes(cache.ownAppCacheBytes), style = MaterialTheme.typography.labelMedium, color = EmeraldOptimal)
                            }
                            Button(
                                onClick = onCleanSafeCache,
                                enabled = !uiState.isScanningCache,
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = EmeraldOptimal,
                                    contentColor = ObsidianBg
                                ),
                                modifier = Modifier.testTag("clean_safe_cache_button")
                            ) {
                                Text(if (uiState.isScanningCache) "Purging..." else "Clean Cache")
                            }
                        }

                        if (cache.appCacheInspectList.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            HorizontalDivider(color = GlassDivider)
                            Spacer(modifier = Modifier.height(6.dp))
                            cache.appCacheInspectList.take(4).forEachIndexed { idx, app ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = app.appName,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = PlatinumIvory,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = formatBytes(app.cacheBytes ?: 0L),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ChampagneGold,
                                        modifier = Modifier.padding(horizontal = 8.dp)
                                    )
                                    OutlinedButton(
                                        onClick = { onOpenAppDetails(app.packageName) },
                                        shape = RoundedCornerShape(50),
                                        border = BorderStroke(0.8.dp, GlassBorderSoft),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                        modifier = Modifier.testTag("clear_app_cache_$idx")
                                    ) {
                                        Text("Manage", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AtelierSpecCell(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = PlatinumIvory,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
