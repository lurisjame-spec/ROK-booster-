package com.example.ui.screens

import android.Manifest
import android.app.Activity
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Games
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.BattlePreset
import com.example.model.GraphicsTier
import com.example.model.LaunchableAppEntry
import com.example.model.TrackedGame
import com.example.ui.components.PermissionStatusRow
import com.example.ui.components.SectionHeader
import com.example.ui.components.TacticalCard
import com.example.ui.components.TransparencyNoticeCard
import com.example.ui.theme.EmeraldOptimal
import com.example.ui.theme.ImperialGold
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.TacticalCyan
import com.example.viewmodel.BoosterUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun GamesAutoScreen(
    uiState: BoosterUiState,
    onToggleAutoGameMode: (Boolean) -> Unit,
    onToggleDndOnBoost: (Boolean) -> Unit,
    onToggleBrightnessLock: (Boolean) -> Unit,
    onToggleRestoreOnExit: (Boolean) -> Unit,
    onGrantUsageAccess: () -> Unit,
    onGrantDndAccess: () -> Unit,
    onGrantWriteSettings: () -> Unit,
    onAddGame: (LaunchableAppEntry) -> Unit,
    onRemoveGame: (TrackedGame) -> Unit,
    onUpdateGameProfile: (TrackedGame, GraphicsTier, Int, BattlePreset) -> Unit,
    onBoostAndLaunch: (Activity?, TrackedGame) -> Unit,
    onClearHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val config = uiState.rokConfig
    val perms = uiState.permissions

    var showAddGameDialog by remember { mutableStateOf(false) }
    var editingGame by remember { mutableStateOf<TrackedGame?>(null) }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted ->
            if (granted) {
                onToggleAutoGameMode(true)
            }
        }
    )

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Automatic Game Mode & Behavior Settings
            item {
                TacticalCard(
                    borderColor = if (config.autoGameModeEnabled) {
                        EmeraldOptimal.copy(alpha = 0.45f)
                    } else {
                        ObsidianBorder
                    }
                ) {
                    SectionHeader(
                        title = "Automatic Game Mode",
                        subtitle = "Auto-boost on game launch & restore settings on exit",
                        icon = Icons.Rounded.AutoMode,
                        accentColor = if (config.autoGameModeEnabled) EmeraldOptimal else TacticalCyan,
                        trailing = {
                            Switch(
                                checked = config.autoGameModeEnabled,
                                onCheckedChange = { enable ->
                                    if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !perms.hasPostNotifications) {
                                        notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    } else {
                                        onToggleAutoGameMode(enable)
                                    }
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = MaterialTheme.colorScheme.background,
                                    checkedTrackColor = EmeraldOptimal
                                ),
                                modifier = Modifier.testTag("auto_game_mode_switch")
                            )
                        }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    ToggleOptionRow(
                        title = "Silence Distractions (DND) on Boost",
                        subtitle = "Sets Priority Do Not Disturb during gameplay",
                        checked = config.enableDndOnBoost,
                        testTag = "toggle_dnd_boost",
                        onCheckedChange = onToggleDndOnBoost
                    )
                    ToggleOptionRow(
                        title = "Apply Profile Brightness",
                        subtitle = "Locks display brightness to match tier target",
                        checked = config.lockBrightnessOnBoost,
                        testTag = "toggle_brightness_lock",
                        onCheckedChange = onToggleBrightnessLock
                    )
                    ToggleOptionRow(
                        title = "Restore Settings on Exit",
                        subtitle = "Automatically reverts DND & brightness after quitting game",
                        checked = config.restoreOnExit,
                        testTag = "toggle_restore_exit",
                        onCheckedChange = onToggleRestoreOnExit
                    )
                }
            }

            // 2. Permissions & Root Transparency
            item {
                TacticalCard {
                    SectionHeader(
                        title = "Android Permissions & Scope",
                        subtitle = "No Root required — only essential OS accesses",
                        icon = Icons.Rounded.Security,
                        accentColor = TacticalCyan
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    PermissionStatusRow(
                        title = "Usage Access",
                        description = "Needed to detect game launches, playtime & app cache sizes",
                        isGranted = perms.hasUsageAccess,
                        testTag = "grant_usage_access_button",
                        onGrantClick = onGrantUsageAccess
                    )
                    HorizontalDivider(color = ObsidianBorder.copy(alpha = 0.5f))
                    PermissionStatusRow(
                        title = "Do Not Disturb Access",
                        description = "Enables Priority Gaming Focus & restores DND on exit",
                        isGranted = perms.hasDndAccess,
                        testTag = "grant_dnd_access_button",
                        onGrantClick = onGrantDndAccess
                    )
                    HorizontalDivider(color = ObsidianBorder.copy(alpha = 0.5f))
                    PermissionStatusRow(
                        title = "Modify System Settings",
                        description = "Optional: allows saving & restoring screen brightness",
                        isGranted = perms.hasWriteSettings,
                        testTag = "grant_write_settings_button",
                        onGrantClick = onGrantWriteSettings
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    TransparencyNoticeCard(
                        title = "Non-Root Android Boundaries",
                        body = "CPU/GPU overclocking, kernel voltage tuning, and silent force-stopping of protected apps require Root or OEM system signatures. This app never fakes results and uses only real Android 14–16 APIs."
                    )
                }
            }

            // 3. Game Dashboard
            item {
                TacticalCard(borderColor = ImperialGold.copy(alpha = 0.35f)) {
                    SectionHeader(
                        title = "Game Dashboard",
                        subtitle = "${uiState.trackedGames.size} games • Rise of Kingdoms pinned primary",
                        icon = Icons.Rounded.Games,
                        accentColor = ImperialGold,
                        trailing = {
                            OutlinedButton(
                                onClick = { showAddGameDialog = true },
                                modifier = Modifier.testTag("add_game_button")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = "Add game", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Add")
                            }
                        }
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    uiState.trackedGames.forEachIndexed { idx, game ->
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = if (game.isPrimaryRok) {
                                ImperialGold.copy(alpha = 0.12f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            },
                            border = BorderStroke(
                                1.dp,
                                if (game.isPrimaryRok) ImperialGold.copy(alpha = 0.5f) else ObsidianBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 5.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        if (game.isPrimaryRok) {
                                            Icon(
                                                imageVector = Icons.Rounded.Shield,
                                                contentDescription = "Primary game",
                                                tint = ImperialGold,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                        }
                                        Column {
                                            Text(
                                                text = game.displayName,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = if (game.isPrimaryRok) ImperialGold else MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = buildString {
                                                    append(if (game.isInstalled) "Installed" else "Not Installed")
                                                    if (perms.hasUsageAccess) {
                                                        append(" • Today ${game.todayPlayMinutes}m • 7d ${game.weekPlayMinutes}m")
                                                    }
                                                },
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    if (!game.isPrimaryRok && game.isUserAdded) {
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

                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = MaterialTheme.colorScheme.surface
                                    ) {
                                        val label = if (game.isPrimaryRok) {
                                            "${config.currentTier().title} • ${config.currentTargetHz()}Hz"
                                        } else {
                                            "${game.graphicsTier.title} • ${game.preferredHz}Hz"
                                        }
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TacticalCyan,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        if (!game.isPrimaryRok) {
                                            OutlinedButton(
                                                onClick = { editingGame = game },
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                modifier = Modifier.testTag("edit_game_profile_$idx")
                                            ) {
                                                Icon(Icons.Rounded.Tune, contentDescription = null, modifier = Modifier.size(14.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Profile", style = MaterialTheme.typography.labelSmall)
                                            }
                                        }
                                        Button(
                                            onClick = { onBoostAndLaunch(activity, game) },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = if (game.isPrimaryRok) ImperialGold else TacticalCyan,
                                                contentColor = MaterialTheme.colorScheme.background
                                            ),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                            modifier = Modifier.testTag("launch_game_$idx")
                                        ) {
                                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = if (game.isInstalled) "Launch" else "Boost",
                                                style = MaterialTheme.typography.labelLarge
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4. Boosted Session History
            item {
                TacticalCard {
                    SectionHeader(
                        title = "Gaming Session Stats",
                        subtitle = "Recorded automatically by Auto Game Mode",
                        icon = Icons.Rounded.History,
                        accentColor = TacticalCyan,
                        trailing = {
                            if (uiState.recentSessions.isNotEmpty()) {
                                TextButton(onClick = onClearHistory) {
                                    Text("Clear")
                                }
                            }
                        }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    if (uiState.recentSessions.isEmpty()) {
                        Text(
                            text = "No boosted gaming sessions logged yet. Enable Automatic Game Mode and launch Rise of Kingdoms to track playtime, RAM reclaimed, and peak battery temperature.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        val formatter = remember { SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()) }
                        uiState.recentSessions.take(8).forEachIndexed { idx, session ->
                            if (idx > 0) HorizontalDivider(color = ObsidianBorder.copy(alpha = 0.5f))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = session.gameName,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${session.profileLabel} • ${formatter.format(Date(session.startedAtMs))}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "${session.durationMinutes} min",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = TacticalCyan
                                    )
                                    Text(
                                        text = "Peak ${String.format("%.1f°C", session.peakTempC)} • +${session.ramFreedMb}MB",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ImperialGold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddGameDialog) {
        AddGameDialog(
            allApps = uiState.allLaunchableApps,
            alreadyTrackedPackages = uiState.trackedGames.map { it.packageName }.toSet(),
            onDismiss = { showAddGameDialog = false },
            onSelectApp = { app ->
                onAddGame(app)
                showAddGameDialog = false
            }
        )
    }

    editingGame?.let { targetGame ->
        EditGameProfileDialog(
            game = targetGame,
            supportedHz = uiState.displayModes.map { it.refreshRateHz }.distinct().sorted().ifEmpty { listOf(60, 90, 120) },
            onDismiss = { editingGame = null },
            onSave = { tier, hz, preset ->
                onUpdateGameProfile(targetGame, tier, hz, preset)
                editingGame = null
            }
        )
    }
}

@Composable
private fun ToggleOptionRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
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
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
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
                                        Text(
                                            text = "GAME",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ImperialGold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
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
        title = { Text("${game.displayName} Profile") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Graphics Tier", style = MaterialTheme.typography.titleSmall)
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
                                if (selectedHz == hz) ImperialGold else ObsidianBorder
                            ),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = if (selectedHz == hz) ImperialGold else MaterialTheme.colorScheme.onSurface
                            )
                        ) {
                            Text("${hz}Hz")
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(selectedTier, selectedHz, game.battlePreset) }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
