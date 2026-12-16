package com.example.model

enum class PowerProfile(
    val title: String,
    val shortLabel: String,
    val subtitle: String,
    val targetHzCap: Int,
    val brightnessCapPercent: Int,
    val aggressiveTrim: Boolean,
    val enableLowLatencyWifi: Boolean
) {
    BATTERY_SAVER(
        title = "Battery Saver Profile",
        shortLabel = "Battery",
        subtitle = "60Hz thermal-cool pacing with conservative brightness",
        targetHzCap = 60,
        brightnessCapPercent = 50,
        aggressiveTrim = false,
        enableLowLatencyWifi = false
    ),
    BALANCED(
        title = "Balanced Profile",
        shortLabel = "Balanced",
        subtitle = "Smooth 90Hz responsiveness with steady battery draw",
        targetHzCap = 90,
        brightnessCapPercent = 70,
        aggressiveTrim = true,
        enableLowLatencyWifi = true
    ),
    GAMING_POWER(
        title = "Gaming Power Profile",
        shortLabel = "Gaming",
        subtitle = "Max panel Hz, multi-pass RAM trim & Wi-Fi Low-Latency",
        targetHzCap = 144,
        brightnessCapPercent = 85,
        aggressiveTrim = true,
        enableLowLatencyWifi = true
    )
}

enum class GraphicsTier(
    val title: String,
    val subtitle: String,
    val targetBrightnessPercent: Int,
    val aggressiveMemoryTrim: Boolean,
    val enableDnd: Boolean,
    val rokFrameRate: String,
    val rokQuality: String,
    val rokSimpleDisplay: String,
    val rokParticles: String
) {
    LOW(
        title = "Low (Battery & Thermal)",
        subtitle = "Coolest thermals for marathon gathering & farm accounts",
        targetBrightnessPercent = 50,
        aggressiveMemoryTrim = false,
        enableDnd = true,
        rokFrameRate = "Medium (30 FPS)",
        rokQuality = "Smooth",
        rokSimpleDisplay = "ON (Recommended)",
        rokParticles = "Low"
    ),
    BALANCED(
        title = "Balanced",
        subtitle = "Steady 60 FPS with controlled battery draw",
        targetBrightnessPercent = 65,
        aggressiveMemoryTrim = true,
        enableDnd = true,
        rokFrameRate = "High (60 FPS)",
        rokQuality = "Medium",
        rokSimpleDisplay = "ON in Battles",
        rokParticles = "Medium"
    ),
    HIGH(
        title = "High Performance",
        subtitle = "Prioritizes frame pacing & responsiveness for PvP",
        targetBrightnessPercent = 80,
        aggressiveMemoryTrim = true,
        enableDnd = true,
        rokFrameRate = "High (60 FPS)",
        rokQuality = "High",
        rokSimpleDisplay = "ON for KvK/AoO",
        rokParticles = "Medium"
    ),
    ULTRA(
        title = "Ultra Tactical",
        subtitle = "Max refresh rate & brightness; watch thermal headroom",
        targetBrightnessPercent = 95,
        aggressiveMemoryTrim = true,
        enableDnd = true,
        rokFrameRate = "Highest Supported",
        rokQuality = "Ultra (High in Mass PvP)",
        rokSimpleDisplay = "Toggle ON in Open Field",
        rokParticles = "High"
    )
}

enum class BattlePreset(
    val title: String,
    val shortLabel: String,
    val description: String,
    val thermalAlertC: Float,
    val recommendedHz: Int,
    val graphicsTier: GraphicsTier,
    val tacticalNotes: List<String>
) {
    KVK(
        title = "KvK Battles",
        shortLabel = "KvK",
        description = "Sustained multi-hour stability for Kingdom vs Kingdom passes, altars, and ruins.",
        thermalAlertC = 41.0f,
        recommendedHz = 60,
        graphicsTier = GraphicsTier.BALANCED,
        tacticalNotes = listOf(
            "Enable RoK Simple Display to reduce 100+ march draw calls",
            "60Hz lock prevents LTPO thermal throttling over 2+ hours",
            "DND blocks pop-up heads-up notifications during micro-marches"
        )
    ),
    CANYON(
        title = "Sunset & Lost Canyon",
        shortLabel = "Canyon",
        description = "Fast formation swaps and instant menu responsiveness for timed canyon bouts.",
        thermalAlertC = 43.0f,
        recommendedHz = 120,
        graphicsTier = GraphicsTier.HIGH,
        tacticalNotes = listOf(
            "Highest refresh rate (90–120Hz) improves UI scroll & swap speed",
            "Memory trim clears background social apps before reset"
        )
    ),
    ARK_OF_OSIRIS(
        title = "Ark of Osiris",
        shortLabel = "Ark",
        description = "60-minute competitive match priority with zero-interruption focus mode.",
        thermalAlertC = 41.5f,
        recommendedHz = 90,
        graphicsTier = GraphicsTier.HIGH,
        tacticalNotes = listOf(
            "Aggressive background trim keeps games resident in RAM",
            "Keep Simple Display ON when contesting Obelisks and Ark carrier"
        )
    ),
    OPEN_FIELD(
        title = "Large-Scale Open Field",
        shortLabel = "Open Field",
        description = "Optimized for murderballs and hundreds of simultaneous marches on screen.",
        thermalAlertC = 40.5f,
        recommendedHz = 60,
        graphicsTier = GraphicsTier.LOW,
        tacticalNotes = listOf(
            "Set RoK Graphics to Smooth + Simple Display ON to prevent frame drops",
            "Disable extra damage numbers and high audio channels in RoK"
        )
    ),
    HEAVY_TROOP(
        title = "Heavy Troop & Rally Defense",
        shortLabel = "Rallies",
        description = "High stability for garrison swaps, swarm timing, and multi-rally coordination.",
        thermalAlertC = 41.0f,
        recommendedHz = 90,
        graphicsTier = GraphicsTier.BALANCED,
        tacticalNotes = listOf(
            "Avoid fast-charging while defending prolonged rallies to keep temp < 41°C",
            "DND prevents accidental call/banner taps during garrison reinforcement"
        )
    )
}

enum class RokPlayMode(val title: String, val subtitle: String) {
    NORMAL("Normal Gameplay", "Daily quests, farming & standard matches"),
    LARGE_BATTLE("Competitive / Large Battle", "KvK, Ark, Battle Royale & intense teamfights")
}

data class RokProfileConfig(
    val powerProfile: PowerProfile = PowerProfile.GAMING_POWER,
    val activePlayMode: RokPlayMode = RokPlayMode.LARGE_BATTLE,
    val normalTier: GraphicsTier = GraphicsTier.BALANCED,
    val normalTargetHz: Int = 90,
    val battleTier: GraphicsTier = GraphicsTier.HIGH,
    val battleTargetHz: Int = 120,
    val activeBattlePreset: BattlePreset = BattlePreset.KVK,
    val preferredResolutionLabel: String? = null,
    val thermalWarningThresholdC: Float = 42.0f,
    val enableDndOnBoost: Boolean = true,
    val lockBrightnessOnBoost: Boolean = false,
    val wifiLowLatencyOnBoost: Boolean = true,
    val keepScreenAwakeOnBoost: Boolean = true,
    val lockRotationOnBoost: Boolean = false,
    val restoreOnExit: Boolean = true,
    val autoGameModeEnabled: Boolean = false
) {
    fun currentTier(): GraphicsTier =
        if (activePlayMode == RokPlayMode.LARGE_BATTLE) battleTier else normalTier

    fun currentTargetHz(): Int =
        (if (activePlayMode == RokPlayMode.LARGE_BATTLE) battleTargetHz else normalTargetHz)
            .coerceAtMost(powerProfile.targetHzCap)
}

data class DisplayModeInfo(
    val modeId: Int,
    val width: Int,
    val height: Int,
    val refreshRateHz: Int,
    val rawRefreshRate: Float,
    val isCurrent: Boolean
) {
    val resolutionLabel: String get() = "${width}×${height}"
}

data class GpuHardwareInfo(
    val vendor: String = "Reading...",
    val renderer: String = "Reading...",
    val glesVersion: String = "OpenGL ES",
    val eglChecked: Boolean = false
)

data class HardwareTelemetry(
    val ramTotalMb: Long = 0L,
    val ramAvailMb: Long = 0L,
    val ramUsedMb: Long = 0L,
    val ramUsagePercent: Int = 0,
    val isLowMemory: Boolean = false,
    val cpuUsagePercent: Int? = null,
    val cpuSourceLabel: String = "Reading...",
    val cpuCoreFreqsMhz: List<Int> = emptyList(),
    val cpuCoreCount: Int = 0,
    val cpuAbiLabel: String = "",
    val cpuTempC: Float? = null,
    val cpuTempSource: String = "Thermal Sensor",
    val gpuInfo: GpuHardwareInfo = GpuHardwareInfo(),
    val batteryTempC: Float = 0f,
    val batteryLevel: Int = 0,
    val batteryVoltageMv: Int = 0,
    val batteryHealthLabel: String = "Good",
    val chargeSourceLabel: String = "Battery",
    val isCharging: Boolean = false,
    val batteryCurrentMa: Int? = null,
    val thermalStatusLevel: Int = 0,
    val thermalStatusLabel: String = "Nominal",
    val thermalHeadroom: Float? = null,
    val renderFps: Int = 0,
    val frameTimeMs: Float = 0f,
    val jankCount: Int = 0,
    val currentDisplayHz: Int = 60,
    val maxSupportedHz: Int = 60,
    val currentResolutionLabel: String = "",
    val isPowerSaveMode: Boolean = false,
    val isSustainedPerformanceSupported: Boolean = false,
    val networkTypeLabel: String = "Checking...",
    val networkPingMs: Int? = null,
    val wifiRssiDbm: Int? = null,
    val wifiLinkSpeedMbps: Int? = null,
    val wifiFrequencyMhz: Int? = null,
    val wifiBandLabel: String = "--",
    val wifiLowLatencyActive: Boolean = false,
    val mobileRxBytes: Long = 0L,
    val mobileTxBytes: Long = 0L,
    val totalRxBytes: Long = 0L,
    val totalTxBytes: Long = 0L,
    val deviceManufacturer: String = "",
    val deviceModel: String = "",
    val androidVersionLabel: String = "",
    val isXiaomiDevice: Boolean = false,
    val miuiOrHyperOsVersion: String? = null
) {
    val performanceStatus: String
        get() = when {
            thermalStatusLevel >= 3 || batteryTempC >= 43f -> "Thermal Throttling Risk"
            isPowerSaveMode -> "Battery Saver Active (Throttled)"
            ramUsagePercent >= 88 -> "High Memory Pressure"
            thermalStatusLevel == 2 || batteryTempC >= 39.5f -> "Warm — Monitor Load"
            else -> "Optimal Gaming State"
        }

    fun calculateReadinessScore(): Int {
        var score = 0
        score += when {
            ramUsagePercent < 65 -> 30
            ramUsagePercent < 78 -> 24
            ramUsagePercent < 88 -> 15
            else -> 6
        }
        val effectiveTemp = cpuTempC ?: batteryTempC
        score += when {
            thermalStatusLevel == 0 && effectiveTemp < 38.5f -> 30
            thermalStatusLevel <= 1 && effectiveTemp < 40.5f -> 22
            thermalStatusLevel <= 2 && effectiveTemp < 42.5f -> 12
            else -> 4
        }
        if (!isPowerSaveMode) score += 16
        if (!(isCharging && batteryTempC >= 39f)) score += 4
        score += when {
            networkPingMs != null && networkPingMs <= 55 -> 20
            networkPingMs != null && networkPingMs <= 110 -> 14
            networkPingMs != null -> 8
            networkTypeLabel != "Offline" -> 12
            else -> 0
        }
        return score.coerceIn(0, 100)
    }

    fun readinessAdvice(): String? = when {
        isPowerSaveMode -> "Disable Battery Saver to unlock full CPU clocks & high Hz"
        thermalStatusLevel >= 3 || batteryTempC >= 42f -> "Device is hot — step down to 60Hz or unplug charger"
        ramUsagePercent >= 85 -> "RAM load high — tap Boost or Trim All before launching a match"
        networkPingMs != null && networkPingMs > 120 -> "High ping (${networkPingMs}ms) — move closer to router or switch to 5G"
        networkTypeLabel == "Offline" -> "Offline mode — core booster, telemetry & cleaner remain ready"
        else -> null
    }
}

data class NetworkStabilityResult(
    val minPingMs: Int,
    val avgPingMs: Int,
    val maxPingMs: Int,
    val jitterMs: Int,
    val packetLossPercent: Int,
    val sampleCount: Int,
    val timestampMs: Long
)

data class NetworkSpeedResult(
    val downloadMbps: Float,
    val bytesTransferred: Long,
    val durationMs: Long,
    val serverLabel: String,
    val timestampMs: Long
)

data class FpsBenchmarkResult(
    val avgFps: Int,
    val onePercentLowFps: Int,
    val minFrameMs: Float,
    val maxFrameMs: Float,
    val totalFrames: Int,
    val jankFrames: Int,
    val durationSec: Int
)

data class TouchBenchmarkResult(
    val tapCount: Int,
    val avgIntervalMs: Float,
    val bestIntervalMs: Float,
    val estimatedSamplingHz: Int
)

enum class StorageFileCategory {
    JUNK,
    LARGE,
    DUPLICATE
}

data class SafScannedFile(
    val uriString: String,
    val name: String,
    val sizeBytes: Long,
    val mimeType: String,
    val category: StorageFileCategory
)

data class DuplicateFileGroup(
    val sha256Prefix: String,
    val sizeBytes: Long,
    val files: List<SafScannedFile>
)

data class SafStorageScanResult(
    val folderName: String,
    val totalFilesScanned: Int,
    val junkFiles: List<SafScannedFile>,
    val largeFiles: List<SafScannedFile>,
    val duplicateGroups: List<DuplicateFileGroup>,
    val potentialReclaimBytes: Long
)

data class OemGuideInfo(
    val manufacturerName: String,
    val osSkin: String,
    val gameSuiteName: String,
    val tips: List<String>
)

data class BackgroundAppInfo(
    val packageName: String,
    val appName: String,
    val lastUsedTimestampMs: Long,
    val cacheBytes: Long? = null,
    val isGame: Boolean = false
)

data class CacheScanReport(
    val ownAppCacheBytes: Long = 0L,
    val internalTotalBytes: Long = 0L,
    val internalFreeBytes: Long = 0L,
    val appCacheInspectList: List<BackgroundAppInfo> = emptyList(),
    val lastCleanedBytes: Long = 0L,
    val lastCleanedAtMs: Long? = null
)

data class TrackedGame(
    val packageName: String,
    val displayName: String,
    val isInstalled: Boolean,
    val isPrimaryRok: Boolean = false,
    val graphicsTier: GraphicsTier = GraphicsTier.BALANCED,
    val preferredHz: Int = 90,
    val battlePreset: BattlePreset = BattlePreset.KVK,
    val todayPlayMinutes: Long = 0L,
    val weekPlayMinutes: Long = 0L,
    val lastPlayedMs: Long = 0L,
    val isUserAdded: Boolean = false
)

data class LaunchableAppEntry(
    val packageName: String,
    val displayName: String,
    val isDetectedGame: Boolean
)

data class PermissionStatus(
    val hasUsageAccess: Boolean = false,
    val hasDndAccess: Boolean = false,
    val hasWriteSettings: Boolean = false,
    val hasPostNotifications: Boolean = true
)

data class BoostResult(
    val timestampMs: Long,
    val ramFreedMb: Long,
    val trimmedProcessCount: Int,
    val dndApplied: Boolean,
    val brightnessApplied: Boolean,
    val wifiLowLatencyApplied: Boolean,
    val sustainedPerfApplied: Boolean,
    val screenTimeoutApplied: Boolean,
    val targetHzApplied: Int,
    val summaryLines: List<String>
)

data class GameSessionRecord(
    val id: Long = 0L,
    val packageName: String,
    val gameName: String,
    val profileLabel: String,
    val startedAtMs: Long,
    val durationMinutes: Int,
    val peakTempC: Float,
    val ramFreedMb: Long
)
