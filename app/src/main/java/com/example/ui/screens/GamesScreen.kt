package com.example.ui.screens

import android.app.Activity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Games
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import com.example.model.BattlePreset
import com.example.model.GraphicsTier
import com.example.model.LaunchableAppEntry
import com.example.model.TrackedGame
import com.example.ui.components.AppPackageIcon
import com.example.ui.components.SectionHeader
import com.example.ui.components.TacticalCard
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.ImperialGold
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.TacticalCyan
import com.example.viewmodel.BoosterUiState

@Composable
fun GamesScreen(
    uiState: BoosterUiState,
    onAddGame: (LaunchableAppEntry) -> Unit,
    onRemoveGame: (TrackedGame) -> Unit,
    onUpdateGameProfile: (TrackedGame, GraphicsTier, Int, BattlePreset) -> Unit,
    onActivateBattleMode: (Activity?, BattlePreset) -> Unit,
    onOpenRokTuning: () -> Unit,
    onBoostAndLaunch: (Activity?, TrackedGame) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val config = uiState.rokConfig
    val rokGame = uiState.trackedGames.firstOrNull { it.isPrimaryRok }
    val otherGames = uiState.trackedGames.filter { !it.isPrimaryRok }

    var showAddDialog by remember { mutableStateOf(false) }
    var editingGame by remember { mutableStateOf<TrackedGame?>(null) }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "GAMING DASHBOARD",
                            style = MaterialTheme.typography.labelSmall,
                            color = TacticalCyan
                        )
                        Text(
                            text = "Game Library & Profiles",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Button(
                        onClick = { showAddDialog = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ElectricPurple,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        modifier = Modifier.testTag("add_game_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Add game", modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Game")
                    }
                }
            }

            // Special Featured Rise of Kingdoms Card
            item {
                TacticalCard(borderColor = ImperialGold.copy(alpha = 0.55f)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .clip(MaterialTheme.shapes.small)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_rok_hero_1796308946686),
                            contentDescription = "Rise of Kingdoms featured card",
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
                                            MaterialTheme.colorScheme.background.copy(alpha = 0.92f)
                                        )
                                    )
                                )
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp),
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            AppPackageIcon(
                                packageName = rokGame?.packageName ?: "com.lilithgame.roc.gp",
                                isPrimaryRok = true,
                                size = 52.dp
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = ImperialGold.copy(alpha = 0.22f)
                                ) {
                                    Text(
                                        text = "PRIMARY TARGET",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = ImperialGold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                                Text(
                                    text = "Rise of Kingdoms",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = buildString {
                                        append(if (rokGame?.isInstalled == true) "Installed" else "Profile Ready")
                                        if (uiState.permissions.hasUsageAccess && rokGame != null) {
                                            append(" • Today ${rokGame.todayPlayMinutes}m • 7d ${rokGame.weekPlayMinutes}m")
                                        }
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Active Profile: ${config.activePlayMode.title} • ${config.currentTier().title} • ${config.currentTargetHz()}Hz",
                        style = MaterialTheme.typography.labelMedium,
                        color = TacticalCyan
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(BattlePreset.entries) { preset ->
                            FilterChip(
                                selected = config.activeBattlePreset == preset,
                                onClick = { onActivateBattleMode(activity, preset) },
                                label = { Text(preset.shortLabel, style = MaterialTheme.typography.labelLarge) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ImperialGold.copy(alpha = 0.22f),
                                    selectedLabelColor = ImperialGold
                                ),
                                modifier = Modifier.testTag("rok_chip_${preset.name.lowercase()}")
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { rokGame?.let { onBoostAndLaunch(activity, it) } },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ImperialGold,
                                contentColor = MaterialTheme.colorScheme.background
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("rok_quick_launch_button")
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (rokGame?.isInstalled == true) "Quick Launch RoK" else "Apply & Test Boost")
                        }
                        OutlinedButton(
                            onClick = onOpenRokTuning,
                            border = BorderStroke(1.dp, ImperialGold.copy(alpha = 0.5f)),
                            modifier = Modifier.testTag("rok_customize_button")
                        ) {
                            Icon(Icons.Rounded.Tune, contentDescription = null, tint = ImperialGold, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Settings", color = ImperialGold)
                        }
                    }
                }
            }

            // Other Detected & Custom Games
            item {
                SectionHeader(
                    title = "Installed & Custom Games",
                    subtitle = if (otherGames.isEmpty()) "Tap Add Game to include any installed app" else "${otherGames.size} games configured",
                    icon = Icons.Rounded.Games,
                    accentColor = NeonBlue
                )
            }

            if (otherGames.isEmpty()) {
                item {
                    TacticalCard {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = null,
                                tint = ElectricPurple,
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                text = "No extra games detected yet",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Tap 'Add Game' above to pick any installed game or app and assign a custom graphics & refresh-rate profile.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                itemsIndexed(otherGames, key = { _, g -> g.packageName }) { idx, game ->
                    TacticalCard(glowAccent = NeonBlue) {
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
                                    packageName = game.packageName,
                                    isPrimaryRok = false,
                                    size = 46.dp
                                )
                                Column {
                                    Text(
                                        text = game.displayName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (uiState.permissions.hasUsageAccess) {
                                            "Today ${game.todayPlayMinutes}m • 7d ${game.weekPlayMinutes}m"
                                        } else {
                                            "${game.graphicsTier.title} • ${game.preferredHz}Hz"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            if (game.isUserAdded) {
                                IconButton(
                                    onClick = { onRemoveGame(game) },
                                    modifier = Modifier.testTag("remove_game_$idx")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Remove ${game.displayName}",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = NeonBlue.copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = "${game.graphicsTier.title} • ${game.preferredHz}Hz",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TacticalCyan,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = { editingGame = game },
                                    border = BorderStroke(1.dp, ObsidianBorder),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                    modifier = Modifier.testTag("edit_game_profile_$idx")
                                ) {
                                    Icon(Icons.Rounded.Tune, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Settings", style = MaterialTheme.typography.labelSmall)
                                }
                                Button(
                                    onClick = { onBoostAndLaunch(activity, game) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = TacticalCyan,
                                        contentColor = MaterialTheme.colorScheme.background
                                    ),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                                    modifier = Modifier.testTag("launch_game_$idx")
                                ) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Launch", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddGameDialog(
            allApps = uiState.allLaunchableApps,
            alreadyTrackedPackages = uiState.trackedGames.map { it.packageName }.toSet(),
            onDismiss = { showAddDialog = false },
            onSelectApp = { app ->
                onAddGame(app)
                showAddDialog = false
            }
        )
    }

    editingGame?.let { target ->
        EditGameProfileDialog(
            game = target,
            supportedHz = uiState.displayModes.map { it.refreshRateHz }.distinct().sorted().ifEmpty { listOf(60, 90, 120) },
            onDismiss = { editingGame = null },
            onSave = { tier, hz, preset ->
                onUpdateGameProfile(target, tier, hz, preset)
                editingGame = null
            }
        )
    }
}

@Composable
private fun AddGameDialog(
    allApps: List<LaunchableAppEntry>,
    alreadyTrackedPackages: Set<String>,
    onDismiss: () -> Unit,
    onSelectApp: (LaunchableAppEntry) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(allApps, alreadyTrackedPackages, query) {
        allApps.filter {
            !alreadyTrackedPackages.contains(it.packageName) &&
                (query.isBlank() ||
                    it.displayName.contains(query, ignoreCase = true) ||
                    it.packageName.contains(query, ignoreCase = true))
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Game or App") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text("Search installed apps") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (filtered.isEmpty()) {
                        item {
                            Text(
                                text = "No matching apps found.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        items(filtered) { entry ->
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                onClick = { onSelectApp(entry) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AppPackageIcon(
                                        packageName = entry.packageName,
                                        isPrimaryRok = false,
                                        size = 36.dp
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = entry.displayName,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = entry.packageName,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    if (entry.isDetectedGame) {
                                        Text("GAME", style = MaterialTheme.typography.labelSmall, color = TacticalCyan)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
private fun EditGameProfileDialog(
    game: TrackedGame,
    supportedHz: List<Int>,
    onDismiss: () -> Unit,
    onSave: (GraphicsTier, Int, BattlePreset) -> Unit
) {
    var selectedTier by remember { mutableStateOf(game.graphicsTier) }
    var selectedHz by remember { mutableStateOf(game.preferredHz) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${game.displayName} Optimization") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Graphics Profile", style = MaterialTheme.typography.titleSmall)
                GraphicsTier.entries.forEach { tier ->
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = if (selectedTier == tier) {
                            TacticalCyan.copy(alpha = 0.2f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        },
                        onClick = { selectedTier = tier },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = tier.title,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (selectedTier == tier) TacticalCyan else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
                Text("Target Refresh Rate", style = MaterialTheme.typography.titleSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    supportedHz.forEach { hz ->
                        OutlinedButton(
                            onClick = { selectedHz = hz },
                            border = BorderStroke(
                                1.dp,
                                if (selectedHz == hz) ElectricPurple else ObsidianBorder
                            ),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = if (selectedHz == hz) ElectricPurple else MaterialTheme.colorScheme.onSurface
                            )
                        ) {
                            Text("${hz}Hz")
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onSave(selectedTier, selectedHz, game.battlePreset) }) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
