package com.example.ui.screens

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.provider.MediaStore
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.FpsBenchmarkResult
import com.example.model.SafScannedFile
import com.example.model.TouchBenchmarkResult
import com.example.ui.components.FloatingHudOverlayDialog
import com.example.ui.components.GlassBadge
import com.example.ui.components.GlassChipPill
import com.example.ui.components.InteractiveFpsBenchmarkCard
import com.example.ui.components.InteractiveTouchBenchmarkCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.TacticalCard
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
import com.example.ui.theme.GlassDivider
import com.example.ui.theme.GlassSurfaceBottom
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.VioletPulse
import com.example.viewmodel.BoosterUiState
import com.example.viewmodel.formatBytes
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class ToolsSectionFilter(val label: String) {
    ALL("All"),
    GAMING_TOOLS("Gaming Tools"),
    BENCHMARKS("Benchmarks"),
    STORAGE("Storage")
}

private enum class SafListCategory(val label: String) {
    JUNK("Junk"),
    LARGE("Large >=10MB"),
    DUPLICATES("Duplicates")
}

@Composable
fun ToolsScreen(
    uiState: BoosterUiState,
    onBoostNow: (Activity?) -> Unit,
    onTrimAll: () -> Unit,
    onToggleTimer: () -> Unit,
    onResetAndLogTimer: () -> Unit,
    onToggleDndOnBoost: (Boolean) -> Unit,
    onOpenDndAccess: () -> Unit,
    onOpenNotificationSettings: () -> Unit,
    onLaunchScreenRecorder: () -> Unit,
    onShowBanner: (String) -> Unit,
    onFpsBenchmarkComplete: (FpsBenchmarkResult) -> Unit,
    onTouchBenchmarkRecorded: (TouchBenchmarkResult) -> Unit,
    onCleanSafeCache: () -> Unit,
    onRescanCache: () -> Unit,
    onOpenAppDetails: (String) -> Unit,
    onScanSafFolder: (Uri) -> Unit,
    onDeleteSafFile: (SafScannedFile) -> Unit,
    onClearHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val telemetry = uiState.telemetry
    val config = uiState.rokConfig
    val cacheReport = uiState.cacheReport

    var selectedFilter by remember { mutableStateOf(ToolsSectionFilter.ALL) }
    var selectedSafCategory by remember { mutableStateOf(SafListCategory.JUNK) }
    var showHudDialog by remember { mutableStateOf(false) }

    val safFolderPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        if (uri != null) {
            onScanSafFolder(uri)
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
            // Header + Category Filter Pills
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Column {
                        Text(
                            text = "UTILITIES, BENCHMARKS & CLEANER",
                            style = MaterialTheme.typography.labelSmall,
                            color = CobaltBright
                        )
                        Text(
                            text = "Gaming Tools",
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary
                        )
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(ToolsSectionFilter.entries) { filter ->
                            GlassChipPill(
                                text = filter.label,
                                selected = selectedFilter == filter,
                                accentColor = ElectricBlue,
                                onClick = { selectedFilter = filter },
                                modifier = Modifier.testTag("tools_filter_${filter.name.lowercase()}")
                            )
                        }
                    }
                }
            }

            // 1. Gaming Tools Section
            if (selectedFilter == ToolsSectionFilter.ALL || selectedFilter == ToolsSectionFilter.GAMING_TOOLS) {
                // Session Timer + Floating HUD
                item {
                    TacticalCard(glowAccent = ElectricBlue) {
                        SectionHeader(
                            title = "Gaming Session Timer & HUD",
                            subtitle = "Track match duration & log thermal/RAM telemetry",
                            icon = Icons.Rounded.Timer,
                            accentColor = CyberCyan,
                            trailing = {
                                GlassBadge(
                                    text = if (uiState.sessionTimerRunning) "RUNNING" else "READY",
                                    accentColor = if (uiState.sessionTimerRunning) EmeraldOptimal else CobaltBright
                                )
                            }
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = GlassSurfaceBottom.copy(alpha = 0.08f),
                            border = BorderStroke(0.8.dp, GlassBorderSoft),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = formatTimer(uiState.sessionTimerElapsedSec),
                                        style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                                        color = if (uiState.sessionTimerRunning) CyberCyan else TextPrimary
                                    )
                                    Text(
                                        text = "Profile: ${config.powerProfile.shortLabel} • ${telemetry.currentDisplayHz}Hz",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = onToggleTimer,
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (uiState.sessionTimerRunning) AmberWarm else ElectricBlue,
                                            contentColor = ObsidianBg
                                        ),
                                        modifier = Modifier.testTag("timer_toggle_button")
                                    ) {
                                        Icon(
                                            imageVector = if (uiState.sessionTimerRunning) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                            contentDescription = if (uiState.sessionTimerRunning) "Pause timer" else "Start timer",
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(if (uiState.sessionTimerRunning) "Pause" else "Start")
                                    }
                                    OutlinedButton(
                                        onClick = onResetAndLogTimer,
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(0.8.dp, GlassBorderSoft),
                                        modifier = Modifier.testTag("timer_log_button")
                                    ) {
                                        Icon(Icons.Rounded.RestartAlt, contentDescription = "Save & Reset", modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Log")
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = { showHudDialog = true },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(0.9.dp, VioletPulse.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("tools_hud_button")
                        ) {
                            Icon(Icons.Rounded.PictureInPictureAlt, contentDescription = null, tint = VioletPulse, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Open Quick Floating Control HUD", color = VioletPulse)
                        }
                    }
                }

                // Focus, Recorder & Screenshot Shortcuts
                item {
                    TacticalCard(glowAccent = ElectricPurple) {
                        SectionHeader(
                            title = "Focus & Capture Shortcuts",
                            subtitle = "DND, notifications, screen recording & screenshot tools",
                            icon = Icons.Rounded.DoNotDisturbOn,
                            accentColor = VioletPulse
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Do Not Disturb on Boost", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                Text(
                                    text = if (uiState.permissions.hasDndAccess) {
                                        "Priority Gaming Focus enabled automatically on boost"
                                    } else {
                                        "Grant DND Policy Access to silence interruptions"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (!uiState.permissions.hasDndAccess) {
                                TextButton(onClick = onOpenDndAccess) { Text("Grant") }
                            }
                            Switch(
                                checked = config.enableDndOnBoost,
                                onCheckedChange = onToggleDndOnBoost,
                                colors = SwitchDefaults.colors(checkedThumbColor = ObsidianBg, checkedTrackColor = ElectricBlue),
                                modifier = Modifier.testTag("tools_dnd_switch")
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = onLaunchScreenRecorder,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(0.8.dp, CobaltBright.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("launch_screen_recorder_button")
                            ) {
                                Icon(Icons.Rounded.Videocam, contentDescription = null, tint = CobaltBright, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Recorder", maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            OutlinedButton(
                                onClick = {
                                    val galleryIntent = Intent(Intent.ACTION_VIEW, MediaStore.Images.Media.EXTERNAL_CONTENT_URI).apply {
                                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    }
                                    runCatching { context.startActivity(galleryIntent) }
                                        .onFailure {
                                            onShowBanner("Press Power + Volume Down (or swipe 3 fingers) to capture a screenshot")
                                        }
                                },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(0.8.dp, GlassBorderSoft),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("screenshot_shortcut_button")
                            ) {
                                Icon(Icons.Rounded.PhotoCamera, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Screenshots", maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = onOpenNotificationSettings,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(0.8.dp, GlassBorderSoft),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("open_notifications_button")
                        ) {
                            Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Manage System Notification Channels")
                        }
                    }
                }

                // Gaming History
                item {
                    TacticalCard {
                        SectionHeader(
                            title = "Gaming Session History",
                            subtitle = "Logged by Auto Game Mode & Stopwatch Timer",
                            icon = Icons.Rounded.History,
                            accentColor = CobaltBright,
                            trailing = {
                                if (uiState.recentSessions.isNotEmpty()) {
                                    TextButton(onClick = onClearHistory) { Text("Clear") }
                                }
                            }
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        if (uiState.recentSessions.isEmpty()) {
                            Text(
                                text = "No sessions recorded yet. Start the Session Timer above (10s+) or enable Auto Game Mode in Settings.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            val formatter = remember { SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()) }
                            uiState.recentSessions.take(8).forEachIndexed { idx, session ->
                                if (idx > 0) HorizontalDivider(color = GlassDivider)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(session.gameName, style = MaterialTheme.typography.titleSmall, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(
                                            text = "${session.profileLabel} • ${formatter.format(Date(session.startedAtMs))}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text("${session.durationMinutes} min", style = MaterialTheme.typography.labelMedium, color = CobaltBright)
                                        Text(
                                            text = "Peak ${String.format("%.1f°C", session.peakTempC)} • +${session.ramFreedMb}MB",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = VioletPulse
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 2. Benchmarks & Hardware Info Section
            if (selectedFilter == ToolsSectionFilter.ALL || selectedFilter == ToolsSectionFilter.BENCHMARKS) {
                item {
                    InteractiveFpsBenchmarkCard(
                        lastResult = uiState.lastFpsBenchmark,
                        onBenchmarkComplete = onFpsBenchmarkComplete
                    )
                }

                item {
                    InteractiveTouchBenchmarkCard(
                        lastResult = uiState.lastTouchBenchmark,
                        onResultRecorded = onTouchBenchmarkRecorded
                    )
                }

                item {
                    TacticalCard {
                        SectionHeader(
                            title = "Device Hardware Specifications",
                            subtitle = "${telemetry.deviceManufacturer} ${telemetry.deviceModel}",
                            icon = Icons.Rounded.PhoneAndroid,
                            accentColor = CyberCyan
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            VitalMetricTile(
                                label = "SoC / CPU",
                                value = "${telemetry.cpuCoreCount} Cores",
                                subValue = telemetry.cpuAbiLabel.ifBlank { "ARM64" },
                                icon = Icons.Rounded.PhoneAndroid,
                                accentColor = ElectricBlue,
                                modifier = Modifier.weight(1f)
                            )
                            VitalMetricTile(
                                label = "GPU Hardware",
                                value = telemetry.gpuInfo.renderer,
                                subValue = "${telemetry.gpuInfo.vendor} • ${telemetry.gpuInfo.glesVersion}",
                                icon = Icons.Rounded.PhoneAndroid,
                                accentColor = VioletPulse,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            VitalMetricTile(
                                label = "Display Panel",
                                value = "${telemetry.maxSupportedHz}Hz Max",
                                subValue = telemetry.currentResolutionLabel.ifBlank { "Native" },
                                icon = Icons.Rounded.PhoneAndroid,
                                accentColor = CyberCyan,
                                modifier = Modifier.weight(1f)
                            )
                            VitalMetricTile(
                                label = "OS & Sustained",
                                value = telemetry.androidVersionLabel,
                                subValue = if (telemetry.isSustainedPerformanceSupported) "Sustained API OK" else "Standard Power",
                                icon = Icons.Rounded.PhoneAndroid,
                                accentColor = EmeraldOptimal,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // 3. Storage Analyzer & Zero-Permission Cleaner Section
            if (selectedFilter == ToolsSectionFilter.ALL || selectedFilter == ToolsSectionFilter.STORAGE) {
                item {
                    TacticalCard(glowAccent = ElectricBlue) {
                        SectionHeader(
                            title = "Storage Analyzer & Safe Cache",
                            subtitle = "${formatBytes(cacheReport.internalFreeBytes)} free of ${formatBytes(cacheReport.internalTotalBytes)}",
                            icon = Icons.Rounded.Storage,
                            accentColor = EmeraldOptimal,
                            trailing = {
                                TextButton(onClick = onRescanCache) {
                                    Icon(Icons.Rounded.Refresh, contentDescription = "Rescan", modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Rescan")
                                }
                            }
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        val usedBytes = (cacheReport.internalTotalBytes - cacheReport.internalFreeBytes).coerceAtLeast(0L)
                        val usedFraction = if (cacheReport.internalTotalBytes > 0L) {
                            (usedBytes.toFloat() / cacheReport.internalTotalBytes.toFloat()).coerceIn(0f, 1f)
                        } else 0f
                        LinearProgressIndicator(
                            progress = { usedFraction },
                            color = if (usedFraction > 0.88f) CrimsonAlert else EmeraldOptimal,
                            trackColor = GlassSurfaceBottom.copy(alpha = 0.14f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(50))
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Local Temporary Cache: ${formatBytes(cacheReport.ownAppCacheBytes)}", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                Text(
                                    text = if (cacheReport.lastCleanedAtMs != null) "Last freed ${formatBytes(cacheReport.lastCleanedBytes)} • Game data safe" else "Cleans only app temporary cache; saves untouched",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Button(
                                onClick = onCleanSafeCache,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldOptimal, contentColor = ObsidianBg),
                                modifier = Modifier.testTag("tools_clean_cache_button")
                            ) {
                                Icon(Icons.Rounded.CleaningServices, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Clean")
                            }
                        }

                        if (cacheReport.appCacheInspectList.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("Heavy App Caches (Tap to open App Info)", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Spacer(modifier = Modifier.height(6.dp))
                            cacheReport.appCacheInspectList.take(5).forEachIndexed { idx, app ->
                                if (idx > 0) HorizontalDivider(color = GlassDivider)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 7.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(app.appName, style = MaterialTheme.typography.bodyMedium, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                    Text(formatBytes(app.cacheBytes ?: 0L), style = MaterialTheme.typography.labelMedium, color = CobaltBright)
                                    TextButton(onClick = { onOpenAppDetails(app.packageName) }) { Text("App Info") }
                                }
                            }
                        }
                    }
                }

                // Zero-Permission SAF Junk, Large & Duplicate Scanner
                item {
                    TacticalCard(glowAccent = ElectricPurple) {
                        SectionHeader(
                            title = "Junk, Large & Duplicate Scanner",
                            subtitle = "Zero-permission Storage Access Framework scanner",
                            icon = Icons.Rounded.FolderOpen,
                            accentColor = VioletPulse
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = { safFolderPicker.launch(null) },
                            enabled = !uiState.isScanningSaf,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricPurple, contentColor = TextPrimary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("saf_scan_folder_button")
                        ) {
                            Icon(Icons.Rounded.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (uiState.isScanningSaf) "Scanning Folder..." else "Select Folder to Scan (Downloads / Media)")
                        }

                        if (uiState.isScanningSaf) {
                            Spacer(modifier = Modifier.height(8.dp))
                            LinearProgressIndicator(
                                color = VioletPulse,
                                trackColor = GlassSurfaceBottom.copy(alpha = 0.14f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(50))
                            )
                        }

                        uiState.safScanResult?.let { scan ->
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${scan.folderName} • ${scan.totalFilesScanned} files",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary
                                )
                                GlassBadge(
                                    text = "${formatBytes(scan.potentialReclaimBytes)} found",
                                    accentColor = CobaltBright
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                SafListCategory.entries.forEach { cat ->
                                    val count = when (cat) {
                                        SafListCategory.JUNK -> scan.junkFiles.size
                                        SafListCategory.LARGE -> scan.largeFiles.size
                                        SafListCategory.DUPLICATES -> scan.duplicateGroups.sumOf { it.files.size }
                                    }
                                    GlassChipPill(
                                        text = "${cat.label} ($count)",
                                        selected = selectedSafCategory == cat,
                                        accentColor = VioletPulse,
                                        onClick = { selectedSafCategory = cat }
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            when (selectedSafCategory) {
                                SafListCategory.JUNK -> {
                                    SafFileListSection(
                                        files = scan.junkFiles,
                                        emptyText = "No .tmp, .log, .bak, or 0-byte junk files found in this folder.",
                                        onDelete = onDeleteSafFile
                                    )
                                }
                                SafListCategory.LARGE -> {
                                    SafFileListSection(
                                        files = scan.largeFiles,
                                        emptyText = "No files >= 10 MB found in this folder.",
                                        onDelete = onDeleteSafFile
                                    )
                                }
                                SafListCategory.DUPLICATES -> {
                                    if (scan.duplicateGroups.isEmpty()) {
                                        Text("No identical SHA-256 duplicate files found.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    } else {
                                        scan.duplicateGroups.take(5).forEachIndexed { gIdx, group ->
                                            if (gIdx > 0) HorizontalDivider(color = GlassDivider)
                                            Column(modifier = Modifier.padding(vertical = 6.dp)) {
                                                Text(
                                                    text = "Duplicate Group (${formatBytes(group.sizeBytes)} each • hash ${group.sha256Prefix})",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = AmberWarm
                                                )
                                                group.files.forEachIndexed { fIdx, dup ->
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text(
                                                            text = if (fIdx == 0) "${dup.name} (Original)" else dup.name,
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = TextPrimary,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis,
                                                            modifier = Modifier.weight(1f)
                                                        )
                                                        if (fIdx > 0) {
                                                            IconButton(onClick = { onDeleteSafFile(dup) }) {
                                                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete duplicate ${dup.name}", tint = CrimsonAlert)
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

                        Spacer(modifier = Modifier.height(10.dp))
                        TransparencyNoticeCard(
                            title = "Play Policy Safe Storage Scanner",
                            body = "Uses Android's privacy-safe Storage Access Framework instead of broad storage permissions. You choose which folder to inspect and confirm every file removal."
                        )
                    }
                }
            }
        }
    }

    if (showHudDialog) {
        FloatingHudOverlayDialog(
            telemetry = telemetry,
            isGamingModeActive = uiState.globalStats.gamingModeActive,
            onBoostNow = {
                onBoostNow(activity)
                showHudDialog = false
            },
            onTrimAll = {
                onTrimAll()
                showHudDialog = false
            },
            onDismiss = { showHudDialog = false }
        )
    }
}

@Composable
private fun SafFileListSection(
    files: List<SafScannedFile>,
    emptyText: String,
    onDelete: (SafScannedFile) -> Unit
) {
    if (files.isEmpty()) {
        Text(emptyText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        return
    }
    files.take(10).forEachIndexed { idx, file ->
        if (idx > 0) HorizontalDivider(color = GlassDivider)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(file.name, style = MaterialTheme.typography.titleSmall, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(formatBytes(file.sizeBytes), style = MaterialTheme.typography.labelSmall, color = CobaltBright)
            }
            IconButton(onClick = { onDelete(file) }) {
                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete ${file.name}", tint = CrimsonAlert)
            }
        }
    }
}

private fun formatTimer(totalSec: Long): String {
    val hrs = totalSec / 3600L
    val mins = (totalSec % 3600L) / 60L
    val secs = totalSec % 60L
    return if (hrs > 0L) {
        String.format(Locale.US, "%02d:%02d:%02d", hrs, mins, secs)
    } else {
        String.format(Locale.US, "%02d:%02d", mins, secs)
    }
}
