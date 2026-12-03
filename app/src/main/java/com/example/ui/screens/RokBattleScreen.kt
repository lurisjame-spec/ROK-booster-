package com.example.ui.screens

import android.app.Activity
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.BattlePreset
import com.example.model.GraphicsTier
import com.example.model.RokPlayMode
import com.example.ui.components.SectionHeader
import com.example.ui.components.TacticalCard
import com.example.ui.components.TransparencyNoticeCard
import com.example.ui.theme.EmeraldOptimal
import com.example.ui.theme.ImperialGold
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.TacticalCyan
import com.example.viewmodel.BoosterUiState

@Composable
fun RokBattleScreen(
    uiState: BoosterUiState,
    onSelectPlayMode: (RokPlayMode) -> Unit,
    onSelectTier: (GraphicsTier) -> Unit,
    onSelectTargetHz: (Int) -> Unit,
    onSelectBattlePreset: (BattlePreset) -> Unit,
    onActivateBattleMode: (Activity?, BattlePreset) -> Unit,
    onOpenXiaomiGameTurbo: () -> Unit,
    onOpenDisplaySettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val config = uiState.rokConfig
    val selectedPreset = config.activeBattlePreset
    val currentTier = config.currentTier()
    val currentHz = config.currentTargetHz()
    val availableHz = uiState.displayModes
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
                        .height(152.dp)
                        .clip(MaterialTheme.shapes.large)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_battle_mode_1796308947380),
                        contentDescription = "Battle Mode tactical radar",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        MaterialTheme.colorScheme.background.copy(alpha = 0.2f),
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
                            text = "RISE OF KINGDOMS • BATTLE COMMAND",
                            style = MaterialTheme.typography.labelSmall,
                            color = ImperialGold
                        )
                        Text(
                            text = "RoK & Battle Mode Profiles",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Dedicated tuning for Normal Gameplay vs KvK, Canyon & Ark of Osiris",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // RoK Normal vs Large Battle Mode Profile Switcher
            item {
                TacticalCard(borderColor = ImperialGold.copy(alpha = 0.35f)) {
                    SectionHeader(
                        title = "RoK Gameplay Profile",
                        subtitle = "Separate saved configs for daily farming vs war",
                        icon = Icons.Rounded.Shield,
                        accentColor = ImperialGold
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        RokPlayMode.entries.forEachIndexed { index, mode ->
                            SegmentedButton(
                                selected = config.activePlayMode == mode,
                                onClick = { onSelectPlayMode(mode) },
                                shape = SegmentedButtonDefaults.itemShape(
                                    index = index,
                                    count = RokPlayMode.entries.size
                                ),
                                modifier = Modifier.testTag("rok_mode_${mode.name.lowercase()}")
                            ) {
                                Text(mode.title, style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = config.activePlayMode.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Graphics & Thermal Tier (${config.activePlayMode.title})",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(8.dp))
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
                                    .testTag("rok_tier_${tier.name.lowercase()}")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Target Refresh Rate (${currentHz}Hz saved)",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        availableHz.forEach { hz ->
                            FilterChip(
                                selected = currentHz == hz,
                                onClick = { onSelectTargetHz(hz) },
                                label = {
                                    Text(
                                        text = "${hz}Hz",
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ImperialGold.copy(alpha = 0.22f),
                                    selectedLabelColor = ImperialGold
                                ),
                                modifier = Modifier.testTag("rok_hz_$hz")
                            )
                        }
                    }
                }
            }

            // Recommended In-Game RoK Graphics Settings
            item {
                TacticalCard {
                    SectionHeader(
                        title = "Recommended RoK In-Game Settings",
                        subtitle = "Match these inside RoK > Settings > General for ${currentTier.title}",
                        icon = Icons.Rounded.Tune,
                        accentColor = TacticalCyan
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    SettingSpecRow("Frame Rate", currentTier.rokFrameRate)
                    SettingSpecRow("Graphics Quality", currentTier.rokQuality)
                    SettingSpecRow("Simple Display", currentTier.rokSimpleDisplay)
                    SettingSpecRow("Battle Particles / Effects", currentTier.rokParticles)
                    Spacer(modifier = Modifier.height(10.dp))
                    TransparencyNoticeCard(
                        title = "Android 14–16 Scoped Storage Rule",
                        body = "Non-root Android apps cannot overwrite RoK's private config files. Apply the in-game settings above once inside RoK, while RoK Booster handles DND, RAM trim, display pacing, and thermal monitoring automatically."
                    )
                }
            }

            // Battle Mode Presets (KvK, Canyon, Ark of Osiris, Open Field, Heavy Troop)
            item {
                TacticalCard(borderColor = ImperialGold.copy(alpha = 0.35f)) {
                    SectionHeader(
                        title = "Battle Mode Presets",
                        subtitle = "Select a war scenario and tap Activate",
                        icon = Icons.Rounded.LocalFireDepartment,
                        accentColor = ImperialGold
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        BattlePreset.entries.forEach { preset ->
                            val isSelected = selectedPreset == preset
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = if (isSelected) {
                                    ImperialGold.copy(alpha = 0.14f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                },
                                border = BorderStroke(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) ImperialGold else ObsidianBorder
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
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
                                            style = MaterialTheme.typography.titleMedium,
                                            color = if (isSelected) ImperialGold else MaterialTheme.colorScheme.onSurface
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = MaterialTheme.colorScheme.surface
                                        ) {
                                            Text(
                                                text = "${preset.recommendedHz}Hz • <${preset.thermalAlertC.toInt()}°C",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TacticalCyan,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = preset.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (isSelected) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        preset.tacticalNotes.forEach { note ->
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                verticalAlignment = Alignment.Top,
                                                modifier = Modifier.padding(vertical = 2.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.CheckCircle,
                                                    contentDescription = null,
                                                    tint = EmeraldOptimal,
                                                    modifier = Modifier
                                                        .padding(top = 2.dp)
                                                        .size(14.dp)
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
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = { onActivateBattleMode(activity, selectedPreset) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ImperialGold,
                            contentColor = MaterialTheme.colorScheme.background
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("activate_battle_mode_button")
                    ) {
                        Icon(imageVector = Icons.Rounded.Bolt, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Activate ${selectedPreset.title}",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }

            // Xiaomi / HyperOS & Xiaomi 14 Optimization Card
            item {
                TacticalCard(borderColor = TacticalCyan.copy(alpha = 0.35f)) {
                    SectionHeader(
                        title = if (uiState.telemetry.isXiaomiDevice) {
                            "Xiaomi / HyperOS Tuning Active"
                        } else {
                            "Xiaomi 14 & HyperOS Optimization Guide"
                        },
                        subtitle = uiState.telemetry.miuiOrHyperOsVersion
                            ?: "Snapdragon 8 Gen 3 / LTPO 120Hz best practices",
                        icon = Icons.Rounded.PhoneAndroid,
                        accentColor = TacticalCyan
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    val tips = listOf(
                        "HyperOS Battery: Set both RoK and RoK Booster to 'No restrictions' in App Battery Saver so Auto Game Mode isn't killed.",
                        "Xiaomi 14 LTPO 120Hz: Use Display > Refresh Rate > Custom > 120Hz and enable RoK inside Game Turbo for stable touch sampling.",
                        "Game Turbo Performance Mode: Open Xiaomi Security > Game Turbo and set RoK to Performance Mode (avoid Wild Boost if battery > 42°C in KvK)."
                    )
                    tips.forEach { tip ->
                        Text(
                            text = "• $tip",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 3.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onOpenXiaomiGameTurbo,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("open_xiaomi_game_turbo_button")
                        ) {
                            Icon(Icons.Rounded.Settings, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Game Turbo")
                        }
                        OutlinedButton(
                            onClick = onOpenDisplaySettings,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("open_display_settings_rok_button")
                        ) {
                            Text("Display Refresh")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingSpecRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Surface(
            shape = RoundedCornerShape(6.dp),
            color = MaterialTheme.colorScheme.surfaceVariant
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium,
                color = TacticalCyan,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
    }
}
