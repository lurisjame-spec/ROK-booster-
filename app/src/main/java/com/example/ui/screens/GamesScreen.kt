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
import androidx.compose.material.icons.rounded.Search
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
import com.example.ui.theme.CobaltBright
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.GlassBorderSoft
import com.example.ui.theme.GlassSurfaceBottom
import com.example.ui.theme.GlassSurfaceElevated
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.VioletPulse
import com.example.viewmodel.BoosterUiState

@Composable
fun GamesScreen(
    uiState: BoosterUiState,
    onAddGame: (LaunchableAppEntry) -> Unit,
    onRemoveGame: (TrackedGame) -> Unit,
    onUpdateGameProfile: (TrackedGame, GraphicsTier, Int, BattlePreset) -> Unit,
    onActivateBattleMode: (Activity?, BattlePreset) -> Unit,
    onOpenPerformanceTuning: () -> Unit,
    onBoostAndLaunch: (Activity?, TrackedGame) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val config = uiState.rokConfig
    val rokGame = uiState.trackedGames.firstOrNull { it.isPrimaryRok }

    var searchQuery by remember { mutableStateOf("") }
    var installedOnly by remember { mutableStateOf(false) }
    var showAddDialog by remember { mutableStateOf(false) }
    var editingGame by remember { mutableStateOf<TrackedGame?>(null) }

    val otherGames = remember(uiState.trackedGames, searchQuery, installedOnly) {
        uiState.trackedGames
            .filter { !it.isPrimaryRok }
            .filter { !installedOnly || it.isInstalled }
            .filter {
                searchQuery.isBlank() ||
                    it.displayName.contains(searchQuery, ignoreCase = true) ||
                    it.packageName.contains(searchQuery, ignoreCase = true)
            }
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
            // 1. Launcher Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("GAME LAUNCHER", style = MaterialTheme.typography.labelSmall, color = CobaltBright)
                        Text("Game Library", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                    }
                    Surface(
                        onClick = { showAddDialog = true },
                        shape = RoundedCornerShape(12.dp),
                        color = ElectricBlue.copy(alpha = 0.16f),
                        border = BorderStroke(0.9.dp, ElectricBlue.copy(alpha = 0.60f)),
                        modifier = Modifier.testTag("add_game_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "Add game", tint = CobaltBright, modifier = Modifier.size(18.dp))
                            Text("Add Game", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                        }
                    }
                }
            }

            // 2. Spotlight Hero Card (Primary Strategy / Battle Game)
            item {
                TacticalCard(borderColor = ElectricBlue.copy(alpha = 0.55f)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(128.dp)
                            .clip(MaterialTheme.shapes.small)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_rok_hero_1796308946686),
                            contentDescription = "Primary game spotlight",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(ObsidianBg.copy(alpha = 0.25f), ObsidianBg.copy(alpha = 0.94f))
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
                                size = 48.dp
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                GlassBadge(text = "PRIMARY PROFILE", accentColor = CobaltBright)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Rise of Kingdoms", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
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

                    Spacer(modifier = Modifier.height(12.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(BattlePreset.entries) { preset ->
                            GlassChipPill(
                                text = preset.shortLabel,
                                selected = config.activeBattlePreset == preset,
                                accentColor = VioletPulse,
                                onClick = { onActivateBattleMode(activity, preset) },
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
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue, contentColor = ObsidianBg),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("rok_quick_launch_button")
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (rokGame?.isInstalled == true) "Boost & Launch" else "Boost Profile")
                        }
                        Surface(
                            onClick = onOpenPerformanceTuning,
                            shape = RoundedCornerShape(12.dp),
                            color = GlassSurfaceBottom.copy(alpha = 0.08f),
                            border = BorderStroke(0.9.dp, CobaltBright.copy(alpha = 0.48f)),
                            modifier = Modifier.testTag("rok_customize_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Rounded.Tune, contentDescription = "Tune profile", tint = CobaltBright, modifier = Modifier.size(16.dp))
                                Text("Tune", style = MaterialTheme.typography.labelLarge, color = CobaltBright)
                            }
                        }
                    }
                }
            }

            // 3. Search & Filter Strip
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search installed games...") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        singleLine = true,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("games_search_input")
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Detected & Custom Games (${otherGames.size})",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        GlassChipPill(
                            text = if (installedOnly) "Installed Only" else "All Tracked",
                            selected = installedOnly,
                            accentColor = ElectricBlue,
                            onClick = { installedOnly = !installedOnly }
                        )
                    }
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
                            Icon(Icons.Rounded.Shield, contentDescription = null, tint = CobaltBright, modifier = Modifier.size(30.dp))
                            Text("No additional games match your filter", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Text("Tap Add Game above to configure a custom performance profile for any app or game.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            } else {
                itemsIndexed(otherGames, key = { _, g -> g.packageName }) { idx, game ->
                    TacticalCard(glowAccent = ElectricPurple, contentPadding = PaddingValues(13.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            AppPackageIcon(packageName = game.packageName, isPrimaryRok = false, size = 44.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(game.displayName, style = MaterialTheme.typography.titleMedium, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    text = buildString {
                                        append("${game.graphicsTier.name.lowercase().replaceFirstChar { it.uppercase() }} • ${game.preferredHz}Hz")
                                        if (uiState.permissions.hasUsageAccess && game.todayPlayMinutes > 0) {
                                            append(" • ${game.todayPlayMinutes}m today")
                                        }
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = CobaltBright,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                if (game.isUserAdded) {
                                    IconButton(
                                        onClick = { onRemoveGame(game) },
                                        modifier = Modifier.testTag("remove_game_$idx")
                                    ) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove ${game.displayName}", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                IconButton(
                                    onClick = { editingGame = game },
                                    modifier = Modifier.testTag("edit_game_profile_$idx")
                                ) {
                                    Icon(Icons.Rounded.Tune, contentDescription = "Profile settings for ${game.displayName}", tint = TextPrimary)
                                }
                                Button(
                                    onClick = { onBoostAndLaunch(activity, game) },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue, contentColor = ObsidianBg),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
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
        title = { Text("Add Game to Launcher") },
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
                            Text("No matching apps found.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                                    AppPackageIcon(packageName = entry.packageName, isPrimaryRok = false, size = 36.dp)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(entry.displayName, style = MaterialTheme.typography.titleSmall, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(entry.packageName, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    if (entry.isDetectedGame) {
                                        GlassBadge(text = "GAME", accentColor = CobaltBright)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } }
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
        title = { Text("${game.displayName} Profile") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Graphics Tier", style = MaterialTheme.typography.titleSmall)
                GraphicsTier.entries.forEach { tier ->
                    val selected = selectedTier == tier
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = if (selected) ElectricBlue.copy(alpha = 0.18f) else GlassSurfaceBottom.copy(alpha = 0.06f),
                        border = BorderStroke(0.9.dp, if (selected) ElectricBlue.copy(alpha = 0.72f) else GlassBorderSoft),
                        onClick = { selectedTier = tier },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(tier.title, style = MaterialTheme.typography.bodyMedium, color = if (selected) CobaltBright else TextPrimary, modifier = Modifier.padding(11.dp))
                    }
                }
                Text("Target Refresh Rate", style = MaterialTheme.typography.titleSmall)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(supportedHz) { hz ->
                        GlassChipPill(text = "${hz}Hz", selected = selectedHz == hz, accentColor = ElectricBlue, onClick = { selectedHz = hz })
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(selectedTier, selectedHz, game.battlePreset) },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue, contentColor = ObsidianBg)
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
