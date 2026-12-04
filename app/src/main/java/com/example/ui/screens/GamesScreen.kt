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
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.BattlePreset
import com.example.model.GraphicsTier
import com.example.model.LaunchableAppEntry
import com.example.model.TrackedGame
import com.example.ui.components.AppPackageIcon
import com.example.ui.components.GlassBadge
import com.example.ui.components.GlassChipPill
import com.example.ui.components.TacticalCard
import com.example.ui.theme.BurnishedBronze
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.GlassBorderSoft
import com.example.ui.theme.GlassSurfaceBottom
import com.example.ui.theme.GlassSurfaceElevated
import com.example.ui.theme.ImperialGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PlatinumIvory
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
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Editorial Vault Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "PRIVATE VAULT",
                            style = MaterialTheme.typography.labelSmall,
                            color = ChampagneGold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Game Library",
                            style = MaterialTheme.typography.headlineMedium,
                            color = PlatinumIvory
                        )
                    }
                    Surface(
                        onClick = { showAddDialog = true },
                        shape = RoundedCornerShape(50),
                        color = ChampagneGold.copy(alpha = 0.14f),
                        border = BorderStroke(0.9.dp, ChampagneGold.copy(alpha = 0.65f)),
                        modifier = Modifier.testTag("add_game_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "Add game", tint = ChampagneGold, modifier = Modifier.size(18.dp))
                            Text("Add Game", style = MaterialTheme.typography.labelLarge, color = PlatinumIvory)
                        }
                    }
                }
            }

            // Sovereign Rise of Kingdoms Monolith
            item {
                TacticalCard(borderColor = ImperialGold.copy(alpha = 0.58f)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(136.dp)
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
                                            ObsidianBg.copy(alpha = 0.22f),
                                            ObsidianBg.copy(alpha = 0.94f)
                                        )
                                    )
                                )
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(14.dp),
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            AppPackageIcon(
                                packageName = rokGame?.packageName ?: "com.lilithgame.roc.gp",
                                isPrimaryRok = true,
                                size = 50.dp
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                GlassBadge(text = "SOVEREIGN EDITION", accentColor = ImperialGold)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Rise of Kingdoms",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = PlatinumIvory
                                )
                                Text(
                                    text = buildString {
                                        append("${config.currentTier().title} • ${config.currentTargetHz()}Hz")
                                        if (uiState.permissions.hasUsageAccess && rokGame != null) {
                                            append(" • ${rokGame.todayPlayMinutes}m today")
                                        }
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(BattlePreset.entries) { preset ->
                            GlassChipPill(
                                text = preset.shortLabel,
                                selected = config.activeBattlePreset == preset,
                                accentColor = ChampagneGold,
                                onClick = { onActivateBattleMode(activity, preset) },
                                modifier = Modifier.testTag("rok_chip_${preset.name.lowercase()}")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { rokGame?.let { onBoostAndLaunch(activity, it) } },
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ImperialGold,
                                contentColor = ObsidianBg
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("rok_quick_launch_button")
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (rokGame?.isInstalled == true) "Launch RoK" else "Engage RoK")
                        }
                        Surface(
                            onClick = onOpenRokTuning,
                            shape = RoundedCornerShape(50),
                            color = GlassSurfaceBottom.copy(alpha = 0.06f),
                            border = BorderStroke(0.9.dp, ChampagneGold.copy(alpha = 0.50f)),
                            modifier = Modifier.testTag("rok_customize_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Rounded.Tune, contentDescription = "Tune RoK", tint = ChampagneGold, modifier = Modifier.size(16.dp))
                                Text("Atelier", style = MaterialTheme.typography.labelLarge, color = ChampagneGold)
                            }
                        }
                    }
                }
            }

            // Curated Library Divider Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Curated Collection",
                        style = MaterialTheme.typography.titleMedium,
                        color = PlatinumIvory
                    )
                    Text(
                        text = if (otherGames.isEmpty()) "0 TITLES" else "${otherGames.size} TITLES",
                        style = MaterialTheme.typography.labelSmall,
                        color = ChampagneGold
                    )
                }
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
                                tint = ChampagneGold,
                                modifier = Modifier.size(32.dp)
                            )
                            Text(
                                text = "Your vault awaits additional titles",
                                style = MaterialTheme.typography.titleSmall,
                                color = PlatinumIvory
                            )
                            Text(
                                text = "Select Add Game above to craft a bespoke graphics & refresh-rate profile for any game.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                itemsIndexed(otherGames, key = { _, g -> g.packageName }) { idx, game ->
                    TacticalCard(glowAccent = BurnishedBronze, contentPadding = PaddingValues(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            AppPackageIcon(
                                packageName = game.packageName,
                                isPrimaryRok = false,
                                size = 46.dp
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = game.displayName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PlatinumIvory,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = buildString {
                                        append("${game.graphicsTier.name.lowercase().replaceFirstChar { it.uppercase() }} • ${game.preferredHz}Hz")
                                        if (uiState.permissions.hasUsageAccess && game.todayPlayMinutes > 0) {
                                            append(" • ${game.todayPlayMinutes}m")
                                        }
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ChampagneGold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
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
                                IconButton(
                                    onClick = { editingGame = game },
                                    modifier = Modifier.testTag("edit_game_profile_$idx")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Tune,
                                        contentDescription = "Profile settings for ${game.displayName}",
                                        tint = PlatinumIvory
                                    )
                                }
                                Button(
                                    onClick = { onBoostAndLaunch(activity, game) },
                                    shape = RoundedCornerShape(50),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = ChampagneGold,
                                        contentColor = ObsidianBg
                                    ),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                    modifier = Modifier.testTag("launch_game_$idx")
                                ) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Play", style = MaterialTheme.typography.labelLarge)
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
        containerColor = GlassSurfaceElevated,
        shape = MaterialTheme.shapes.large,
        title = { Text("Add to Vault") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text("Search installed apps") },
                    singleLine = true,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                )
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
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
                                color = GlassSurfaceBottom.copy(alpha = 0.08f),
                                border = BorderStroke(0.8.dp, GlassBorderSoft),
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
                                            color = PlatinumIvory,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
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
                                        GlassBadge(text = "GAME", accentColor = ChampagneGold)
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
        containerColor = GlassSurfaceElevated,
        shape = MaterialTheme.shapes.large,
        title = { Text("${game.displayName} Calibration") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Graphics Tier", style = MaterialTheme.typography.titleSmall)
                GraphicsTier.entries.forEach { tier ->
                    val selected = selectedTier == tier
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = if (selected) ChampagneGold.copy(alpha = 0.16f) else GlassSurfaceBottom.copy(alpha = 0.06f),
                        border = BorderStroke(0.9.dp, if (selected) ChampagneGold.copy(alpha = 0.72f) else GlassBorderSoft),
                        onClick = { selectedTier = tier },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = tier.title,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (selected) ChampagneGold else PlatinumIvory,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
                Text("Refresh Rate", style = MaterialTheme.typography.titleSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    supportedHz.forEach { hz ->
                        GlassChipPill(
                            text = "${hz}Hz",
                            selected = selectedHz == hz,
                            accentColor = ChampagneGold,
                            onClick = { selectedHz = hz }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(selectedTier, selectedHz, game.battlePreset) },
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianBg)
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
