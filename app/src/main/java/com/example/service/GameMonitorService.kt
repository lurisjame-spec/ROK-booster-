package com.example.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.data.BoosterDatabase
import com.example.data.BoosterPreferencesStore
import com.example.data.BoosterRepository
import com.example.data.GameSessionEntity
import com.example.engine.GameDetector
import com.example.engine.HardwareTelemetryMonitor
import com.example.engine.SystemOptimizer
import com.example.model.GraphicsTier
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class GameMonitorService : Service() {

    companion object {
        const val CHANNEL_ID = "rok_auto_game_mode"
        const val NOTIFICATION_ID = 4102
        const val ACTION_START = "com.example.action.START_MONITOR"
        const val ACTION_STOP = "com.example.action.STOP_MONITOR"
        const val ACTION_QUICK_TRIM = "com.example.action.QUICK_TRIM"
        const val ACTION_RESTORE_NOW = "com.example.action.RESTORE_NOW"

        fun start(context: Context) {
            val intent = Intent(context, GameMonitorService::class.java).apply {
                action = ACTION_START
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            val intent = Intent(context, GameMonitorService::class.java).apply {
                action = ACTION_STOP
            }
            context.startService(intent)
        }
    }

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var monitorJob: Job? = null

    private lateinit var telemetryMonitor: HardwareTelemetryMonitor
    private lateinit var gameDetector: GameDetector
    private lateinit var optimizer: SystemOptimizer
    private lateinit var repository: BoosterRepository

    private var activeGamePkg: String? = null
    private var activeGameName: String? = null
    private var activeProfileLabel: String = ""
    private var sessionStartMs: Long = 0L
    private var sessionPeakTempC: Float = 0f
    private var sessionRamFreedMb: Long = 0L
    private var nonGameTicks = 0
    private var thermalAlertDispatched = false

    override fun onCreate() {
        super.onCreate()
        telemetryMonitor = HardwareTelemetryMonitor(applicationContext)
        gameDetector = GameDetector(applicationContext)
        optimizer = SystemOptimizer(applicationContext, telemetryMonitor, gameDetector)
        repository = BoosterRepository(
            BoosterDatabase.getInstance(applicationContext),
            BoosterPreferencesStore(applicationContext)
        )
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                stopMonitoringAndSelf()
                return START_NOT_STICKY
            }
            ACTION_RESTORE_NOW -> {
                serviceScope.launch {
                    finalizeActiveSession(restoreSettings = true)
                }
                return START_STICKY
            }
            ACTION_QUICK_TRIM -> {
                serviceScope.launch {
                    val profiles = repository.customProfilesFlow.first()
                    val tracked = gameDetector.buildGameDashboardList(
                        userAddedPackages = profiles.filter { it.isUserAdded }.map { it.packageName }.toSet(),
                        hasUsageAccess = optimizer.hasUsageStatsPermission()
                    ).map { it.packageName }.toSet()
                    val (count, freed) = optimizer.trimAllBackgroundApps(tracked)
                    updateNotification(
                        activeGameName?.let { "Boost Active: $it" } ?: "Auto Game Mode Armed",
                        "Quick Trim complete • $count apps trimmed (+$freed MB RAM)"
                    )
                }
            }
        }

        val notification = buildNotification(
            "Auto Game Mode Armed",
            "Monitoring for Rise of Kingdoms & tracked games (Low Power)"
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }

        startMonitoringLoop()
        return START_STICKY
    }

    private fun startMonitoringLoop() {
        if (monitorJob?.isActive == true) return
        monitorJob = serviceScope.launch {
            var lastQueryMs = System.currentTimeMillis() - 5_000L
            while (isActive) {
                val config = repository.rokConfigFlow.first()
                if (!config.autoGameModeEnabled) {
                    stopMonitoringAndSelf()
                    break
                }

                if (optimizer.hasUsageStatsPermission()) {
                    val now = System.currentTimeMillis()
                    val foregroundPkg = detectLatestForegroundPackage(lastQueryMs, now)
                    lastQueryMs = now

                    val profiles = repository.customProfilesFlow.first()
                    val trackedGames = gameDetector.buildGameDashboardList(
                        userAddedPackages = profiles.filter { it.isUserAdded }.map { it.packageName }.toSet(),
                        hasUsageAccess = true
                    )
                    val trackedMap = trackedGames.associateBy { it.packageName }

                    if (foregroundPkg != null) {
                        val matchedGame = trackedMap[foregroundPkg]
                        if (matchedGame != null) {
                            nonGameTicks = 0
                            if (activeGamePkg != foregroundPkg) {
                                // New game entered foreground!
                                val profileEntity = profiles.firstOrNull { it.packageName == foregroundPkg }
                                val tier = profileEntity?.graphicsTierName?.let {
                                    runCatching { GraphicsTier.valueOf(it) }.getOrNull()
                                } ?: if (matchedGame.isPrimaryRok) config.currentTier() else matchedGame.graphicsTier
                                val hz = profileEntity?.preferredHz
                                    ?: if (matchedGame.isPrimaryRok) config.currentTargetHz() else matchedGame.preferredHz

                                val boostResult = optimizer.runBoost(
                                    activity = null,
                                    tier = tier,
                                    targetHz = hz,
                                    enableDnd = config.enableDndOnBoost,
                                    lockBrightness = config.lockBrightnessOnBoost,
                                    wifiLowLatency = config.wifiLowLatencyOnBoost,
                                    keepScreenAwake = config.keepScreenAwakeOnBoost,
                                    lockRotation = config.lockRotationOnBoost,
                                    powerProfile = config.powerProfile,
                                    preferredResolution = config.preferredResolutionLabel,
                                    protectedPackages = trackedMap.keys
                                )

                                activeGamePkg = foregroundPkg
                                activeGameName = matchedGame.displayName
                                activeProfileLabel = if (matchedGame.isPrimaryRok) {
                                    "${config.activePlayMode.title} (${config.activeBattlePreset.shortLabel})"
                                } else {
                                    tier.title
                                }
                                sessionStartMs = now
                                sessionRamFreedMb = boostResult.ramFreedMb
                                sessionPeakTempC = telemetryMonitor.readSnapshot().batteryTempC
                                thermalAlertDispatched = false

                                repository.recordBoost(boostResult.ramFreedMb, now)
                                updateNotification(
                                    "Boost Active: ${matchedGame.displayName}",
                                    "$activeProfileLabel • Freed ${boostResult.ramFreedMb} MB"
                                )
                            } else {
                                // Still gaming: sample peak temp & Thermal Guardian
                                val snap = telemetryMonitor.readSnapshot()
                                if (snap.batteryTempC > sessionPeakTempC) {
                                    sessionPeakTempC = snap.batteryTempC
                                }
                                checkThermalGuardian(
                                    gameName = activeGameName ?: matchedGame.displayName,
                                    tempC = snap.batteryTempC,
                                    thermalLevel = snap.thermalStatusLevel,
                                    thresholdC = minOf(config.activeBattlePreset.thermalAlertC, config.thermalWarningThresholdC)
                                )
                            }
                        } else if (activeGamePkg != null && foregroundPkg != packageName) {
                            // User switched away from the game
                            nonGameTicks++
                            if (nonGameTicks >= 2) {
                                finalizeActiveSession(config.restoreOnExit)
                            }
                        }
                    } else if (activeGamePkg != null) {
                        // Sample peak temperature & Thermal Guardian even if no new resume event fired
                        val snap = telemetryMonitor.readSnapshot()
                        if (snap.batteryTempC > sessionPeakTempC) {
                            sessionPeakTempC = snap.batteryTempC
                        }
                        checkThermalGuardian(
                            gameName = activeGameName ?: "Game",
                            tempC = snap.batteryTempC,
                            thermalLevel = snap.thermalStatusLevel,
                            thresholdC = config.activeBattlePreset.thermalAlertC
                        )
                    }
                }
                delay(3_000L)
            }
        }
    }

    private suspend fun finalizeActiveSession(restoreSettings: Boolean) {
        val pkg = activeGamePkg ?: return
        val name = activeGameName ?: pkg
        val durationMin = (((System.currentTimeMillis() - sessionStartMs) / 60_000L).toInt())
            .coerceAtLeast(1)

        if (restoreSettings) {
            optimizer.restorePreviousSettings()
        }
        repository.setGamingModeActive(false)
        repository.logSession(
            GameSessionEntity(
                packageName = pkg,
                gameName = name,
                profileLabel = activeProfileLabel,
                startedAtMs = sessionStartMs,
                durationMinutes = durationMin,
                peakTempC = sessionPeakTempC,
                ramFreedMb = sessionRamFreedMb
            )
        )
        activeGamePkg = null
        activeGameName = null
        nonGameTicks = 0
        thermalAlertDispatched = false
        updateNotification(
            "Auto Game Mode Armed",
            "Previous settings restored • Ready for next game"
        )
    }

    private fun checkThermalGuardian(
        gameName: String,
        tempC: Float,
        thermalLevel: Int,
        thresholdC: Float
    ) {
        val isHot = tempC >= thresholdC ||
            (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
                thermalLevel >= PowerManager.THERMAL_STATUS_SEVERE)
        if (isHot && !thermalAlertDispatched) {
            thermalAlertDispatched = true
            updateNotification(
                "Thermal Alert ${String.format("%.1f", tempC)}°C • $gameName",
                "Step down to 60Hz or unplug charger to avoid frame throttling"
            )
        } else if (!isHot && thermalAlertDispatched && tempC <= thresholdC - 1.5f) {
            thermalAlertDispatched = false
            updateNotification(
                "Boost Active: $gameName",
                "$activeProfileLabel • Thermal stabilized (${String.format("%.1f", tempC)}°C)"
            )
        }
    }

    private fun detectLatestForegroundPackage(startMs: Long, endMs: Long): String? {
        val usm = getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager ?: return null
        return runCatching {
            val events = usm.queryEvents(startMs, endMs)
            val event = UsageEvents.Event()
            var latestPkg: String? = null
            var latestTime = 0L
            while (events.hasNextEvent()) {
                events.getNextEvent(event)
                if (event.eventType == UsageEvents.Event.ACTIVITY_RESUMED &&
                    event.timeStamp >= latestTime
                ) {
                    latestTime = event.timeStamp
                    latestPkg = event.packageName
                }
            }
            latestPkg
        }.getOrNull()
    }

    private fun stopMonitoringAndSelf() {
        monitorJob?.cancel()
        if (activeGamePkg != null) {
            optimizer.restorePreviousSettings()
            activeGamePkg = null
        } else {
            optimizer.releaseWifiLock()
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            stopForeground(STOP_FOREGROUND_REMOVE)
        } else {
            @Suppress("DEPRECATION")
            stopForeground(true)
        }
        stopSelf()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.monitor_channel_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = getString(R.string.monitor_channel_desc)
                setShowBadge(false)
            }
            nm.createNotificationChannel(channel)
        }
    }

    private fun updateNotification(title: String, text: String) {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(NOTIFICATION_ID, buildNotification(title, text))
    }

    private fun buildNotification(title: String, text: String): Notification {
        val openIntent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            openIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val trimIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, GameMonitorService::class.java).apply { action = ACTION_QUICK_TRIM },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val restoreIntent = PendingIntent.getService(
            this,
            2,
            Intent(this, GameMonitorService::class.java).apply { action = ACTION_RESTORE_NOW },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(text)
            .setOngoing(true)
            .setSilent(true)
            .setContentIntent(pendingIntent)
            .addAction(0, "Trim RAM", trimIntent)
            .addAction(0, "Restore", restoreIntent)
            .build()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }
}
