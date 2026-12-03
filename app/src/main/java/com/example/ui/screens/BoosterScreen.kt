package com.example.ui.screens

import android.app.Activity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import com.example.ui.components.SectionHeader
import com.example.ui.components.TacticalCard
import com.example.ui.theme.AmberWarm
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.EmeraldOptimal
import com.example.ui.theme.ImperialGold
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.TacticalCyan
import com.example.viewmodel.BoosterUiState
import com.example.viewmodel.formatBytes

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

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Battle Mode Banner
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(142.dp)
                        .clip(MaterialTheme.shapes.large)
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
                                        MaterialTheme.colorScheme.background.copy(alpha = 0.25f),
                                        MaterialTheme.colorScheme.background.copy(alpha = 0.94f)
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
                            text = "PERFORMANCE & BATTLE SUITE",
                            style = MaterialTheme.typography.labelSmall,
                            color = TacticalCyan
                        )
                        Text(
                            text = "Optimization & RoK Tuning",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // 1. RoK Battle Mode & Normal/Battle Switcher
            item {
                TacticalCard(glowAccent = ElectricPurple) {
                    SectionHeader(
                        title = "RoK Profile & Battle Mode",
                        subtitle = "Dedicated tuning for Normal Gameplay & Mass Battles",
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
                                modifier = Modifier.testTag("rok_mode_${mode.name.lowercase()}")
                            ) {
                                Text(mode.title, style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))

                    BattlePreset.entries.forEach { preset ->
                        val selected = selectedPreset == preset
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = if (selected) {
                                ElectricPurple.copy(alpha = 0.16f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                            },
                            border = BorderStroke(
                                if (selected) 1.5.dp else 1.dp,
                                if (selected) ElectricPurple else ObsidianBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clickable { onSelectBattlePreset(preset) }
                                .testTag("battle_preset_${preset.name.lowercase()}")
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = preset.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (selected) TacticalCyan else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${preset.recommendedHz}Hz • <${preset.thermalAlertC.toInt()}°C",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ImperialGold
                                    )
                                }
                                Text(
                                    text = preset.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (selected) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    preset.tacticalNotes.forEach { note ->
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            modifier = Modifier.padding(vertical = 2.dp)
                                        ) {
                                            Icon(
                                                Icons.Rounded.CheckCircle,
                                                contentDescription = null,
                                                tint = EmeraldOptimal,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = note,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = { onActivateBattleMode(activity, selectedPreset) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ElectricPurple,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("activate_battle_mode_button")
                    ) {
                        Icon(Icons.Rounded.Bolt, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Activate ${selectedPreset.title}",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }

            // 2. Graphics Booster & RoK Recommended In-Game Settings
            item {
                TacticalCard(glowAccent = NeonBlue) {
                    SectionHeader(
                        title = "Graphics Booster",
                        subtitle = "Active: ${currentTier.title}",
                        icon = Icons.Rounded.GraphicEq,
                        accentColor = NeonBlue
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GraphicsTier.entries.forEach { tier ->
                            val selected = currentTier == tier
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectTier(tier) },
                                label = {
                                    Text(
                                        text = when (tier) {
                                            GraphicsTier.LOW -> "Low"
                                            GraphicsTier.BALANCED -> "Balanced"
                                            GraphicsTier.HIGH -> "High"
                                            GraphicsTier.ULTRA -> "Ultra"
                                        },
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = TacticalCyan.copy(alpha = 0.22f),
                                    selectedLabelColor = TacticalCyan
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("graphics_tier_card_${tier.name.lowercase()}")
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = currentTier.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Rounded.Shield, contentDescription = null, tint = ImperialGold, modifier = Modifier.size(16.dp))
                                Text("Recommended RoK In-Game Settings", style = MaterialTheme.typography.titleSmall, color = ImperialGold)
                            }
                            Text("• Frame Rate: ${currentTier.rokFrameRate}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                            Text("• Quality: ${currentTier.rokQuality} • Simple Display: ${currentTier.rokSimpleDisplay}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                            Text("• Battle Particles: ${currentTier.rokParticles}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }

            // 3. Refresh Rate Booster
            item {
                TacticalCard(glowAccent = TacticalCyan) {
                    SectionHeader(
                        title = "Refresh Rate Booster",
                        subtitle = "Active: ${telemetry.currentDisplayHz}Hz • Max: ${telemetry.maxSupportedHz}Hz",
                        icon = Icons.Rounded.DisplaySettings,
                        accentColor = TacticalCyan
                    )
                    Spacer(modifier = Modifier.height(10.dp))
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
                                    Text(if (hz == telemetry.maxSupportedHz) "${hz}Hz (Max)" else "${hz}Hz")
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = TacticalCyan.copy(alpha = 0.22f),
                                    selectedLabelColor = TacticalCyan
                                ),
                                modifier = Modifier.testTag("refresh_rate_chip_$hz")
                            )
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
                        Text("System Display Refresh Settings")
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
                        accentColor = NeonBlue,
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
                            Text("Grant Usage Access to Rank Background Apps")
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    if (uiState.backgroundApps.isEmpty()) {
                        Text(
                            text = "No eligible background apps detected right now.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        uiState.backgroundApps.take(7).forEachIndexed { idx, app ->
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
                                        modifier = Modifier.testTag("close_bg_$idx")
                                    ) {
                                        Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Trim", style = MaterialTheme.typography.labelSmall)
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

            // 5. Safe Cache Cleaner
            item {
                TacticalCard(borderColor = EmeraldOptimal.copy(alpha = 0.35f)) {
                    SectionHeader(
                        title = "Safe Cache Cleaner",
                        subtitle = "Game accounts, OBBs & saves are never touched",
                        icon = Icons.Rounded.CleaningServices,
                        accentColor = EmeraldOptimal,
                        trailing = {
                            TextButton(
                                onClick = onRescanCache,
                                modifier = Modifier.testTag("rescan_cache_button")
                            ) { Text("Scan") }
                        }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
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
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { ratio },
                        color = EmeraldOptimal,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Reclaimable Temp Cache", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                            Text(formatBytes(cache.ownAppCacheBytes), style = MaterialTheme.typography.labelMedium, color = EmeraldOptimal)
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
                        Spacer(modifier = Modifier.height(10.dp))
                        cache.appCacheInspectList.take(5).forEachIndexed { idx, app ->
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
                                    color = TacticalCyan,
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
                    }
                }
            }
        }
    }
}
