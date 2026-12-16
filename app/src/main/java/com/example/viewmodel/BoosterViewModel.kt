package com.example.viewmodel

import android.app.Activity
import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BoosterDatabase
import com.example.data.BoosterPreferencesStore
import com.example.data.BoosterRepository
import com.example.data.GameProfileEntity
import com.example.data.GameSessionEntity
import com.example.data.GlobalBoostStats
import com.example.engine.GameDetector
import com.example.engine.HardwareTelemetryMonitor
import com.example.engine.NetworkDiagnosticsEngine
import com.example.engine.StorageAnalyzerEngine
import com.example.engine.SystemOptimizer
import com.example.model.BackgroundAppInfo
import com.example.model.BattlePreset
import com.example.model.BoostResult
import com.example.model.CacheScanReport
import com.example.model.DisplayModeInfo
import com.example.model.FpsBenchmarkResult
import com.example.model.GameSessionRecord
import com.example.model.GraphicsTier
import com.example.model.HardwareTelemetry
import com.example.model.LaunchableAppEntry
import com.example.model.NetworkSpeedResult
import com.example.model.NetworkStabilityResult
import com.example.model.OemGuideInfo
import com.example.model.PermissionStatus
import com.example.model.PowerProfile
import com.example.model.RokPlayMode
import com.example.model.RokProfileConfig
import com.example.model.SafScannedFile
import com.example.model.SafStorageScanResult
import com.example.model.TouchBenchmarkResult
import com.example.model.TrackedGame
import com.example.service.GameMonitorService
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class BoosterUiState(
    val telemetry: HardwareTelemetry = HardwareTelemetry(),
    val ramHistory: List<Float> = emptyList(),
    val tempHistory: List<Float> = emptyList(),
    val fpsHistory: List<Float> = emptyList(),
    val pingHistory: List<Float> = emptyList(),
    val displayModes: List<DisplayModeInfo> = emptyList(),
    val rokConfig: RokProfileConfig = RokProfileConfig(),
    val globalStats: GlobalBoostStats = GlobalBoostStats(),
    val trackedGames: List<TrackedGame> = emptyList(),
    val allLaunchableApps: List<LaunchableAppEntry> = emptyList(),
    val backgroundApps: List<BackgroundAppInfo> = emptyList(),
    val cacheReport: CacheScanReport = CacheScanReport(),
    val safScanResult: SafStorageScanResult? = null,
    val isScanningSaf: Boolean = false,
    val permissions: PermissionStatus = PermissionStatus(),
    val oemGuide: OemGuideInfo = OemGuideInfo("", "", "", emptyList()),
    val isBoosting: Boolean = false,
    val isScanningCache: Boolean = false,
    val isLoadingApps: Boolean = false,
    val isRunningStabilityTest: Boolean = false,
    val stabilityProgress: Float = 0f,
    val stabilityResult: NetworkStabilityResult? = null,
    val isRunningSpeedTest: Boolean = false,
    val speedTestProgress: Float = 0f,
    val speedTestResult: NetworkSpeedResult? = null,
    val lastFpsBenchmark: FpsBenchmarkResult? = null,
    val lastTouchBenchmark: TouchBenchmarkResult? = null,
    val sessionTimerRunning: Boolean = false,
    val sessionTimerElapsedSec: Long = 0L,
    val manualBrightnessPercent: Int = 70,
    val lastBoostResult: BoostResult? = null,
    val bannerMessage: String? = null,
    val recentSessions: List<GameSessionRecord> = emptyList()
)

class BoosterViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val telemetryMonitor = HardwareTelemetryMonitor(appContext)
    private val gameDetector = GameDetector(appContext)
    private val networkEngine = NetworkDiagnosticsEngine(appContext)
    private val storageEngine = StorageAnalyzerEngine(appContext)
    private val optimizer = SystemOptimizer(appContext, telemetryMonitor, gameDetector)
    private val repository = BoosterRepository(
        BoosterDatabase.getInstance(appContext),
        BoosterPreferencesStore(appContext)
    )

    private val _uiState = MutableStateFlow(
        BoosterUiState(oemGuide = optimizer.buildOemGuide())
    )
    val uiState: StateFlow<BoosterUiState> = _uiState.asStateFlow()

    private var telemetryJob: Job? = null
    private var timerJob: Job? = null
    private var latestProfiles: List<GameProfileEntity> = emptyList()

    init {
        viewModelScope.launch {
            combine(
                repository.rokConfigFlow,
                repository.globalStatsFlow,
                repository.customProfilesFlow,
                repository.recentSessionsFlow
            ) { config, stats, profiles, sessions ->
                Quadruple(config, stats, profiles, sessions)
            }.collect { (config, stats, profiles, sessions) ->
                latestProfiles = profiles
                _uiState.update { state ->
                    state.copy(
                        rokConfig = config,
                        globalStats = stats,
                        recentSessions = sessions
                    )
                }
                refreshGamesList()
            }
        }
        refreshAllData()
    }

    fun startTelemetry() {
        telemetryMonitor.startFrameMonitoring()
        if (telemetryJob?.isActive == true) return
        telemetryJob = viewModelScope.launch {
            var tickCount = 0
            while (isActive) {
                if (tickCount % 4 == 0) {
                    telemetryMonitor.probeNetworkPingMs()
                }
                tickCount++
                val snapshot = telemetryMonitor.readSnapshot()
                val modes = telemetryMonitor.getSupportedDisplayModes()
                _uiState.update { current ->
                    val nextPingHistory = snapshot.networkPingMs?.let { ping ->
                        (current.pingHistory + ping.toFloat()).takeLast(24)
                    } ?: current.pingHistory
                    current.copy(
                        telemetry = snapshot,
                        displayModes = modes,
                        ramHistory = (current.ramHistory + snapshot.ramUsagePercent.toFloat()).takeLast(28),
                        tempHistory = (current.tempHistory + snapshot.batteryTempC).takeLast(28),
                        fpsHistory = (current.fpsHistory + snapshot.renderFps.toFloat()).takeLast(28),
                        pingHistory = nextPingHistory
                    )
                }
                delay(1_200L)
            }
        }
    }

    fun stopTelemetry() {
        telemetryMonitor.stopFrameMonitoring()
        telemetryJob?.cancel()
        telemetryJob = null
    }

    fun refreshAllData() {
        val perms = optimizer.checkPermissions()
        val modes = telemetryMonitor.getSupportedDisplayModes()
        val snapshot = telemetryMonitor.readSnapshot()
        _uiState.update {
            it.copy(
                permissions = perms,
                displayModes = modes,
                telemetry = snapshot,
                oemGuide = optimizer.buildOemGuide()
            )
        }
        viewModelScope.launch {
            telemetryMonitor.probeNetworkPingMs()
            _uiState.update { it.copy(telemetry = telemetryMonitor.readSnapshot()) }
        }
        refreshGamesList()
        refreshBackgroundApps()
        scanCache()
    }

    private fun refreshGamesList() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingApps = true) }
            val perms = optimizer.checkPermissions()
            val userAdded = latestProfiles.filter { it.isUserAdded }.map { it.packageName }.toSet()
            val profileMap = latestProfiles.associateBy { it.packageName }

            val detected = gameDetector.buildGameDashboardList(
                userAddedPackages = userAdded,
                hasUsageAccess = perms.hasUsageAccess
            ).map { game ->
                val saved = profileMap[game.packageName]
                if (saved != null) {
                    game.copy(
                        graphicsTier = runCatching { GraphicsTier.valueOf(saved.graphicsTierName) }
                            .getOrDefault(game.graphicsTier),
                        preferredHz = saved.preferredHz,
                        battlePreset = runCatching { BattlePreset.valueOf(saved.battlePresetName) }
                            .getOrDefault(game.battlePreset)
                    )
                } else {
                    game
                }
            }
            val launchables = gameDetector.getAllLaunchableApps()

            _uiState.update {
                it.copy(
                    trackedGames = detected,
                    allLaunchableApps = launchables,
                    isLoadingApps = false
                )
            }
        }
    }

    fun refreshBackgroundApps() {
        viewModelScope.launch {
            val protected = _uiState.value.trackedGames.map { it.packageName }.toSet()
            val apps = optimizer.getEligibleBackgroundApps(protected)
            _uiState.update { it.copy(backgroundApps = apps) }
        }
    }

    fun performOneClickBoost(activity: Activity?) {
        if (_uiState.value.isBoosting) return
        viewModelScope.launch {
            _uiState.update { it.copy(isBoosting = true, bannerMessage = null) }
            val config = _uiState.value.rokConfig
            val protected = _uiState.value.trackedGames.map { it.packageName }.toSet()
            val result = optimizer.runBoost(
                activity = activity,
                tier = config.currentTier(),
                targetHz = config.currentTargetHz(),
                enableDnd = config.enableDndOnBoost,
                lockBrightness = config.lockBrightnessOnBoost,
                wifiLowLatency = config.wifiLowLatencyOnBoost,
                keepScreenAwake = config.keepScreenAwakeOnBoost,
                lockRotation = config.lockRotationOnBoost,
                powerProfile = config.powerProfile,
                preferredResolution = config.preferredResolutionLabel,
                protectedPackages = protected
            )
            repository.recordBoost(result.ramFreedMb, result.timestampMs)
            val updatedSnap = telemetryMonitor.readSnapshot()
            _uiState.update {
                it.copy(
                    isBoosting = false,
                    lastBoostResult = result,
                    telemetry = updatedSnap,
                    bannerMessage = "Boost complete • ${result.ramFreedMb} MB freed • ${result.targetHzApplied}Hz target"
                )
            }
            refreshBackgroundApps()
        }
    }

    fun toggleGamingMode(activity: Activity?, enabled: Boolean) {
        if (enabled) {
            performOneClickBoost(activity)
        } else {
            viewModelScope.launch {
                val restored = optimizer.restorePreviousSettings(activity)
                repository.setGamingModeActive(false)
                val updatedSnap = telemetryMonitor.readSnapshot()
                _uiState.update {
                    it.copy(
                        telemetry = updatedSnap,
                        bannerMessage = if (restored) {
                            "Gaming Mode OFF • System settings & Wi-Fi lock restored"
                        } else {
                            "Gaming Mode OFF"
                        }
                    )
                }
            }
        }
    }

    fun selectPowerProfile(activity: Activity?, profile: PowerProfile) {
        viewModelScope.launch {
            repository.updateRokConfig { it.copy(powerProfile = profile) }
            val effectiveHz = _uiState.value.rokConfig.currentTargetHz().coerceAtMost(profile.targetHzCap)
            telemetryMonitor.applyDisplayRefreshRate(
                activity,
                effectiveHz,
                _uiState.value.rokConfig.preferredResolutionLabel
            )
            if (!profile.enableLowLatencyWifi) {
                optimizer.releaseWifiLock()
            }
            _uiState.update {
                it.copy(
                    telemetry = telemetryMonitor.readSnapshot(),
                    displayModes = telemetryMonitor.getSupportedDisplayModes(),
                    bannerMessage = "${profile.title} active (${effectiveHz}Hz cap)"
                )
            }
        }
    }

    fun activateBattleMode(activity: Activity?, preset: BattlePreset) {
        viewModelScope.launch {
            repository.updateRokConfig {
                it.copy(
                    activePlayMode = RokPlayMode.LARGE_BATTLE,
                    activeBattlePreset = preset,
                    battleTier = preset.graphicsTier,
                    battleTargetHz = preset.recommendedHz
                )
            }
            _uiState.update { it.copy(isBoosting = true) }
            val config = _uiState.value.rokConfig
            val protected = _uiState.value.trackedGames.map { it.packageName }.toSet()
            val result = optimizer.runBoost(
                activity = activity,
                tier = preset.graphicsTier,
                targetHz = preset.recommendedHz,
                enableDnd = config.enableDndOnBoost,
                lockBrightness = config.lockBrightnessOnBoost,
                wifiLowLatency = config.wifiLowLatencyOnBoost,
                keepScreenAwake = config.keepScreenAwakeOnBoost,
                lockRotation = config.lockRotationOnBoost,
                powerProfile = config.powerProfile,
                preferredResolution = config.preferredResolutionLabel,
                protectedPackages = protected
            )
            repository.recordBoost(result.ramFreedMb, result.timestampMs)
            val updatedSnap = telemetryMonitor.readSnapshot()
            _uiState.update {
                it.copy(
                    isBoosting = false,
                    lastBoostResult = result,
                    telemetry = updatedSnap,
                    bannerMessage = "${preset.title} profile active • ${result.targetHzApplied}Hz"
                )
            }
        }
    }

    fun selectRokPlayMode(mode: RokPlayMode) {
        viewModelScope.launch {
            repository.updateRokConfig { it.copy(activePlayMode = mode) }
        }
    }

    fun updateCurrentRokTier(tier: GraphicsTier) {
        viewModelScope.launch {
            repository.updateRokConfig { current ->
                if (current.activePlayMode == RokPlayMode.LARGE_BATTLE) {
                    current.copy(battleTier = tier)
                } else {
                    current.copy(normalTier = tier)
                }
            }
        }
    }

    fun updateCurrentRokHz(hz: Int) {
        viewModelScope.launch {
            repository.updateRokConfig { current ->
                if (current.activePlayMode == RokPlayMode.LARGE_BATTLE) {
                    current.copy(battleTargetHz = hz)
                } else {
                    current.copy(normalTargetHz = hz)
                }
            }
        }
    }

    fun applyRefreshRate(activity: Activity?, targetHz: Int) {
        val resolution = _uiState.value.rokConfig.preferredResolutionLabel
        val applied = telemetryMonitor.applyDisplayRefreshRate(activity, targetHz, resolution)
        viewModelScope.launch {
            updateCurrentRokHz(applied)
            val modes = telemetryMonitor.getSupportedDisplayModes()
            _uiState.update {
                it.copy(
                    displayModes = modes,
                    telemetry = telemetryMonitor.readSnapshot(),
                    bannerMessage = "Display target set to ${applied}Hz"
                )
            }
        }
    }

    fun applyResolutionMode(activity: Activity?, resolutionLabel: String) {
        val currentHz = _uiState.value.rokConfig.currentTargetHz()
        val appliedHz = telemetryMonitor.applyDisplayRefreshRate(activity, currentHz, resolutionLabel)
        viewModelScope.launch {
            repository.updateRokConfig { it.copy(preferredResolutionLabel = resolutionLabel) }
            _uiState.update {
                it.copy(
                    displayModes = telemetryMonitor.getSupportedDisplayModes(),
                    telemetry = telemetryMonitor.readSnapshot(),
                    bannerMessage = "Window mode set to $resolutionLabel @ ${appliedHz}Hz"
                )
            }
        }
    }

    fun applyManualBrightness(percent: Int) {
        _uiState.update { it.copy(manualBrightnessPercent = percent) }
        val ok = optimizer.applyManualBrightnessPercent(percent)
        if (!ok) {
            _uiState.update {
                it.copy(bannerMessage = "Grant Modify System Settings permission to adjust brightness")
            }
        }
    }

    fun selectBattlePreset(preset: BattlePreset) {
        viewModelScope.launch {
            repository.updateRokConfig { it.copy(activeBattlePreset = preset) }
        }
    }

    fun setThermalThreshold(tempC: Float) {
        viewModelScope.launch {
            repository.updateRokConfig { it.copy(thermalWarningThresholdC = tempC) }
        }
    }

    fun setDndOnBoost(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateRokConfig { it.copy(enableDndOnBoost = enabled) }
        }
    }

    fun setBrightnessLock(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateRokConfig { it.copy(lockBrightnessOnBoost = enabled) }
        }
    }

    fun setWifiLowLatencyOnBoost(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateRokConfig { it.copy(wifiLowLatencyOnBoost = enabled) }
            if (!enabled) {
                optimizer.releaseWifiLock()
                _uiState.update { it.copy(telemetry = telemetryMonitor.readSnapshot()) }
            }
        }
    }

    fun setKeepScreenAwakeOnBoost(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateRokConfig { it.copy(keepScreenAwakeOnBoost = enabled) }
        }
    }

    fun setLockRotationOnBoost(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateRokConfig { it.copy(lockRotationOnBoost = enabled) }
        }
    }

    fun setRestoreOnExit(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateRokConfig { it.copy(restoreOnExit = enabled) }
        }
    }

    fun setAutoGameMode(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateRokConfig { it.copy(autoGameModeEnabled = enabled) }
            if (enabled) {
                GameMonitorService.start(appContext)
                _uiState.update {
                    it.copy(bannerMessage = "Automatic Game Mode monitor started")
                }
            } else {
                GameMonitorService.stop(appContext)
                _uiState.update {
                    it.copy(bannerMessage = "Automatic Game Mode monitor stopped")
                }
            }
        }
    }

    fun closeBackgroundApp(app: BackgroundAppInfo) {
        viewModelScope.launch {
            val freed = optimizer.closeBackgroundApp(app.packageName)
            val snap = telemetryMonitor.readSnapshot()
            _uiState.update {
                it.copy(
                    telemetry = snap,
                    bannerMessage = if (freed > 0L) {
                        "Trimmed ${app.appName} (+$freed MB RAM)"
                    } else {
                        "Trim requested for ${app.appName}. Use Force Stop in App Info if protected by OS."
                    }
                )
            }
            refreshBackgroundApps()
        }
    }

    fun trimAllBackgroundApps() {
        viewModelScope.launch {
            val protected = _uiState.value.trackedGames.map { it.packageName }.toSet()
            val (count, freed) = optimizer.trimAllBackgroundApps(protected)
            val snap = telemetryMonitor.readSnapshot()
            _uiState.update {
                it.copy(
                    telemetry = snap,
                    bannerMessage = if (freed > 0L) {
                        "Trimmed $count background apps (+$freed MB RAM)"
                    } else {
                        "Multi-pass memory trim sent to $count non-game apps"
                    }
                )
            }
            refreshBackgroundApps()
        }
    }

    // Network Diagnostics
    fun refreshPingOnce() {
        viewModelScope.launch {
            val ping = telemetryMonitor.probeNetworkPingMs()
            _uiState.update {
                val snap = telemetryMonitor.readSnapshot()
                it.copy(
                    telemetry = snap,
                    bannerMessage = ping?.let { p -> "Live Ping: ${p}ms" }
                        ?: "Offline or unreachable"
                )
            }
        }
    }

    fun runNetworkStabilityTest() {
        if (_uiState.value.isRunningStabilityTest) return
        viewModelScope.launch {
            _uiState.update { it.copy(isRunningStabilityTest = true, stabilityProgress = 0f) }
            val result = networkEngine.runStabilityTest(sampleCount = 10) { idx, _ ->
                _uiState.update { it.copy(stabilityProgress = idx / 10f) }
            }
            _uiState.update {
                it.copy(
                    isRunningStabilityTest = false,
                    stabilityProgress = 1f,
                    stabilityResult = result,
                    bannerMessage = if (result != null) {
                        "Stability: Avg ${result.avgPingMs}ms • Jitter ${result.jitterMs}ms • Loss ${result.packetLossPercent}%"
                    } else {
                        "No internet connection for stability probe"
                    }
                )
            }
        }
    }

    fun runNetworkSpeedTest() {
        if (_uiState.value.isRunningSpeedTest) return
        viewModelScope.launch {
            _uiState.update { it.copy(isRunningSpeedTest = true, speedTestProgress = 0f) }
            val outcome = networkEngine.runDownloadSpeedTest { progress ->
                _uiState.update { it.copy(speedTestProgress = progress) }
            }
            outcome.onSuccess { res ->
                _uiState.update {
                    it.copy(
                        isRunningSpeedTest = false,
                        speedTestProgress = 1f,
                        speedTestResult = res,
                        bannerMessage = String.format(
                            "Download Speed: %.1f Mbps (%s)",
                            res.downloadMbps,
                            res.serverLabel
                        )
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isRunningSpeedTest = false,
                        speedTestProgress = 0f,
                        bannerMessage = err.message ?: "Speed test unavailable offline"
                    )
                }
            }
        }
    }

    // Storage & Cleaner
    fun scanCache() {
        viewModelScope.launch {
            _uiState.update { it.copy(isScanningCache = true) }
            val report = optimizer.scanCacheAndStorage()
            _uiState.update { state ->
                state.copy(
                    isScanningCache = false,
                    cacheReport = report.copy(
                        lastCleanedBytes = state.cacheReport.lastCleanedBytes,
                        lastCleanedAtMs = state.cacheReport.lastCleanedAtMs
                    )
                )
            }
        }
    }

    fun cleanSafeCache() {
        viewModelScope.launch {
            _uiState.update { it.copy(isScanningCache = true) }
            val freedBytes = optimizer.cleanSafeLocalCache()
            val refreshed = optimizer.scanCacheAndStorage()
            _uiState.update {
                it.copy(
                    isScanningCache = false,
                    cacheReport = refreshed.copy(
                        lastCleanedBytes = freedBytes,
                        lastCleanedAtMs = System.currentTimeMillis()
                    ),
                    bannerMessage = "Safe cache cleaned (${formatBytes(freedBytes)}). Game saves untouched."
                )
            }
        }
    }

    fun scanSafFolder(treeUri: Uri) {
        viewModelScope.launch {
            _uiState.update { it.copy(isScanningSaf = true) }
            val result = storageEngine.scanSafTree(treeUri)
            result.onSuccess { report ->
                _uiState.update {
                    it.copy(
                        isScanningSaf = false,
                        safScanResult = report,
                        bannerMessage = "Scanned ${report.totalFilesScanned} files in ${report.folderName}"
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isScanningSaf = false,
                        bannerMessage = "Folder scan failed: ${err.message ?: "Access denied"}"
                    )
                }
            }
        }
    }

    fun deleteSafFile(file: SafScannedFile) {
        viewModelScope.launch {
            val deleted = storageEngine.deleteSafDocument(file.uriString)
            if (deleted) {
                _uiState.update { state ->
                    val current = state.safScanResult
                    val updated = current?.let { scan ->
                        val nextJunk = scan.junkFiles.filterNot { it.uriString == file.uriString }
                        val nextLarge = scan.largeFiles.filterNot { it.uriString == file.uriString }
                        val nextDups = scan.duplicateGroups
                            .map { g -> g.copy(files = g.files.filterNot { it.uriString == file.uriString }) }
                            .filter { it.files.size >= 2 }
                        scan.copy(
                            junkFiles = nextJunk,
                            largeFiles = nextLarge,
                            duplicateGroups = nextDups
                        )
                    }
                    state.copy(
                        safScanResult = updated,
                        bannerMessage = "Deleted ${file.name} (${formatBytes(file.sizeBytes)})"
                    )
                }
                scanCache()
            } else {
                _uiState.update {
                    it.copy(bannerMessage = "Unable to delete ${file.name} from selected folder")
                }
            }
        }
    }

    // Gaming Session Stopwatch & Benchmarks
    fun toggleSessionTimer() {
        val running = _uiState.value.sessionTimerRunning
        if (running) {
            timerJob?.cancel()
            timerJob = null
            _uiState.update { it.copy(sessionTimerRunning = false) }
        } else {
            _uiState.update { it.copy(sessionTimerRunning = true) }
            timerJob?.cancel()
            timerJob = viewModelScope.launch {
                while (isActive) {
                    delay(1_000L)
                    _uiState.update { it.copy(sessionTimerElapsedSec = it.sessionTimerElapsedSec + 1L) }
                }
            }
        }
    }

    fun resetAndLogSessionTimer() {
        val elapsedSec = _uiState.value.sessionTimerElapsedSec
        timerJob?.cancel()
        timerJob = null
        _uiState.update { it.copy(sessionTimerRunning = false, sessionTimerElapsedSec = 0L) }
        if (elapsedSec >= 10L) {
            val mins = (elapsedSec / 60L).toInt().coerceAtLeast(1)
            val snap = _uiState.value.telemetry
            val config = _uiState.value.rokConfig
            viewModelScope.launch {
                repository.logSession(
                    GameSessionEntity(
                        packageName = "manual.session",
                        gameName = "Manual Gaming Session",
                        profileLabel = config.powerProfile.shortLabel,
                        startedAtMs = System.currentTimeMillis() - elapsedSec * 1000L,
                        durationMinutes = mins,
                        peakTempC = snap.batteryTempC,
                        ramFreedMb = _uiState.value.lastBoostResult?.ramFreedMb ?: 0L
                    )
                )
                _uiState.update { it.copy(bannerMessage = "Logged $mins min session to Gaming History") }
            }
        }
    }

    fun recordFpsBenchmark(result: FpsBenchmarkResult) {
        _uiState.update {
            it.copy(
                lastFpsBenchmark = result,
                bannerMessage = "FPS Benchmark: Avg ${result.avgFps} FPS • 1% Low ${result.onePercentLowFps} FPS"
            )
        }
    }

    fun recordTouchBenchmark(result: TouchBenchmarkResult) {
        _uiState.update {
            it.copy(
                lastTouchBenchmark = result,
                bannerMessage = "Touch Benchmark: ~${result.estimatedSamplingHz}Hz sampling (${String.format("%.1f", result.bestIntervalMs)}ms best)"
            )
        }
    }

    // Games Library
    fun addUserGame(entry: LaunchableAppEntry) {
        viewModelScope.launch {
            repository.saveGameProfile(
                packageName = entry.packageName,
                displayName = entry.displayName,
                tier = GraphicsTier.BALANCED,
                preferredHz = _uiState.value.telemetry.maxSupportedHz.coerceAtMost(120),
                battlePreset = BattlePreset.OPEN_FIELD,
                isUserAdded = true
            )
            _uiState.update { it.copy(bannerMessage = "Added ${entry.displayName} to Game Launcher") }
        }
    }

    fun removeUserGame(game: TrackedGame) {
        if (game.isPrimaryRok) return
        viewModelScope.launch {
            repository.removeGameProfile(game.packageName)
            _uiState.update { it.copy(bannerMessage = "Removed ${game.displayName}") }
        }
    }

    fun updateGameProfile(
        game: TrackedGame,
        tier: GraphicsTier,
        preferredHz: Int,
        preset: BattlePreset
    ) {
        viewModelScope.launch {
            repository.saveGameProfile(
                packageName = game.packageName,
                displayName = game.displayName,
                tier = tier,
                preferredHz = preferredHz,
                battlePreset = preset,
                isUserAdded = game.isUserAdded
            )
            _uiState.update { it.copy(bannerMessage = "Saved profile for ${game.displayName}") }
        }
    }

    fun boostAndLaunchGame(activity: Activity?, game: TrackedGame) {
        viewModelScope.launch {
            _uiState.update { it.copy(isBoosting = true) }
            val config = _uiState.value.rokConfig
            val tier = if (game.isPrimaryRok) config.currentTier() else game.graphicsTier
            val hz = if (game.isPrimaryRok) config.currentTargetHz() else game.preferredHz
            val protected = _uiState.value.trackedGames.map { it.packageName }.toSet()

            val result = optimizer.runBoost(
                activity = activity,
                tier = tier,
                targetHz = hz,
                enableDnd = config.enableDndOnBoost,
                lockBrightness = config.lockBrightnessOnBoost,
                wifiLowLatency = config.wifiLowLatencyOnBoost,
                keepScreenAwake = config.keepScreenAwakeOnBoost,
                lockRotation = config.lockRotationOnBoost,
                powerProfile = config.powerProfile,
                preferredResolution = config.preferredResolutionLabel,
                protectedPackages = protected
            )
            repository.recordBoost(result.ramFreedMb, result.timestampMs)
            _uiState.update {
                it.copy(
                    isBoosting = false,
                    lastBoostResult = result,
                    telemetry = telemetryMonitor.readSnapshot()
                )
            }

            val launchIntent = optimizer.launchGameIntent(game.packageName)
            if (launchIntent != null) {
                runCatching { appContext.startActivity(launchIntent) }
                    .onFailure {
                        _uiState.update {
                            it.copy(bannerMessage = "Unable to launch ${game.displayName}")
                        }
                    }
            } else {
                _uiState.update {
                    it.copy(bannerMessage = "${game.displayName} is not installed on this device.")
                }
            }
        }
    }

    fun clearSessionHistory() {
        viewModelScope.launch {
            repository.clearSessions()
            _uiState.update { it.copy(bannerMessage = "Session history cleared") }
        }
    }

    fun dismissBanner() {
        _uiState.update { it.copy(bannerMessage = null) }
    }

    fun showInfoBanner(message: String) {
        _uiState.update { it.copy(bannerMessage = message) }
    }

    fun launchSystemIntent(intent: Intent) {
        runCatching { appContext.startActivity(intent) }.onFailure {
            _uiState.update { it.copy(bannerMessage = "System screen unavailable on this ROM") }
        }
    }

    fun launchScreenRecorder() {
        val intent = optimizer.openScreenRecorderIntentOrNull()
        if (intent != null) {
            launchSystemIntent(intent)
        } else {
            _uiState.update {
                it.copy(bannerMessage = "Swipe down Android Quick Settings and tap Screen Record")
            }
        }
    }

    fun getAppDetailsIntent(pkg: String): Intent = optimizer.openAppDetailsIntent(pkg)
    fun getUsageAccessIntent(): Intent = optimizer.openUsageAccessIntent()
    fun getDndAccessIntent(): Intent = optimizer.openDndAccessIntent()
    fun getWriteSettingsIntent(): Intent = optimizer.openWriteSettingsIntent()
    fun getDisplaySettingsIntent(): Intent = optimizer.openDisplaySettingsIntent()
    fun getBatterySaverIntent(): Intent = optimizer.openBatterySaverSettingsIntent()
    fun getDnsSettingsIntent(): Intent = optimizer.openDnsSettingsIntent()
    fun getWifiSettingsIntent(): Intent = optimizer.openWifiSettingsIntent()
    fun getDataUsageIntent(): Intent = optimizer.openDataUsageIntent()
    fun getNotificationSettingsIntent(): Intent = optimizer.openNotificationSettingsIntent()
    fun getOemGameSuiteIntent(): Intent = optimizer.openOemGameSuiteIntent()

    private data class Quadruple<A, B, C, D>(
        val first: A,
        val second: B,
        val third: C,
        val fourth: D
    )
}

fun formatBytes(bytes: Long): String {
    if (bytes <= 0L) return "0 KB"
    val kb = bytes / 1024.0
    val mb = kb / 1024.0
    val gb = mb / 1024.0
    return when {
        gb >= 1.0 -> String.format("%.2f GB", gb)
        mb >= 1.0 -> String.format("%.1f MB", mb)
        else -> String.format("%.0f KB", kb)
    }
}
