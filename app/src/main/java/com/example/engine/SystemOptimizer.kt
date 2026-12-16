package com.example.engine

import android.app.Activity
import android.app.ActivityManager
import android.app.AppOpsManager
import android.app.NotificationManager
import android.app.usage.StorageStatsManager
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.net.wifi.WifiManager
import android.os.Build
import android.os.Environment
import android.os.PowerManager
import android.os.Process
import android.os.StatFs
import android.os.storage.StorageManager
import android.provider.Settings
import com.example.model.BackgroundAppInfo
import com.example.model.BoostResult
import com.example.model.CacheScanReport
import com.example.model.GraphicsTier
import com.example.model.OemGuideInfo
import com.example.model.PermissionStatus
import com.example.model.PowerProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.File

class SystemOptimizer(
    private val context: Context,
    private val telemetryMonitor: HardwareTelemetryMonitor,
    private val gameDetector: GameDetector
) {
    private val activityManager =
        context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
    private val notificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    private val powerManager =
        context.getSystemService(Context.POWER_SERVICE) as PowerManager
    private val wifiManager =
        context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager

    private var savedInterruptionFilter: Int? = null
    private var savedBrightnessMode: Int? = null
    private var savedBrightnessValue: Int? = null
    private var savedScreenOffTimeout: Int? = null
    private var savedAutoRotate: Int? = null
    private var wifiLock: WifiManager.WifiLock? = null

    fun checkPermissions(): PermissionStatus {
        val hasUsage = hasUsageStatsPermission()
        val hasDnd = notificationManager.isNotificationPolicyAccessGranted
        val hasWriteSettings = Settings.System.canWrite(context)
        val hasNotif = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
        } else true
        return PermissionStatus(
            hasUsageAccess = hasUsage,
            hasDndAccess = hasDnd,
            hasWriteSettings = hasWriteSettings,
            hasPostNotifications = hasNotif
        )
    }

    fun hasUsageStatsPermission(): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            appOps.unsafeCheckOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName
            )
        } else {
            @Suppress("DEPRECATION")
            appOps.checkOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName
            )
        }
        return mode == AppOpsManager.MODE_ALLOWED
    }

    suspend fun getEligibleBackgroundApps(protectedPackages: Set<String>): List<BackgroundAppInfo> =
        withContext(Dispatchers.IO) {
            val pm = context.packageManager
            val myPkg = context.packageName
            val launchables = gameDetector.getAllLaunchableApps().associateBy { it.packageName }

            if (hasUsageStatsPermission()) {
                val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager
                val now = System.currentTimeMillis()
                val windowStart = now - 6L * 60L * 60L * 1000L // last 6 hours
                val stats = runCatching {
                    usm?.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, windowStart, now)
                }.getOrNull().orEmpty()

                stats
                    .filter {
                        it.packageName != myPkg &&
                            !protectedPackages.contains(it.packageName) &&
                            it.lastTimeUsed > windowStart &&
                            launchables.containsKey(it.packageName)
                    }
                    .sortedByDescending { it.lastTimeUsed }
                    .distinctBy { it.packageName }
                    .take(25)
                    .map { stat ->
                        val entry = launchables[stat.packageName]
                        BackgroundAppInfo(
                            packageName = stat.packageName,
                            appName = entry?.displayName ?: stat.packageName,
                            lastUsedTimestampMs = stat.lastTimeUsed,
                            cacheBytes = queryAppCacheSizeBytes(stat.packageName),
                            isGame = entry?.isDetectedGame ?: false
                        )
                    }
            } else {
                // Without Usage Access, list non-game installed launchable apps for user inspection
                launchables.values
                    .filter { !it.isDetectedGame && !protectedPackages.contains(it.packageName) }
                    .take(20)
                    .map { entry ->
                        BackgroundAppInfo(
                            packageName = entry.packageName,
                            appName = entry.displayName,
                            lastUsedTimestampMs = 0L,
                            cacheBytes = null,
                            isGame = false
                        )
                    }
            }
        }

    suspend fun closeBackgroundApp(packageName: String): Long = withContext(Dispatchers.IO) {
        val before = currentAvailRamMb()
        runCatching { activityManager.killBackgroundProcesses(packageName) }
        delay(150L)
        val after = currentAvailRamMb()
        (after - before).coerceAtLeast(0L)
    }

    suspend fun trimAllBackgroundApps(protectedPackages: Set<String>): Pair<Int, Long> =
        withContext(Dispatchers.IO) {
            val beforeAvailMb = currentAvailRamMb()
            val myPkg = context.packageName
            val launchableTargets = gameDetector.getAllLaunchableApps()
                .filter { !it.isDetectedGame && it.packageName != myPkg && !protectedPackages.contains(it.packageName) }
                .map { it.packageName }
            val recentTargets = getEligibleBackgroundApps(protectedPackages)
                .filter { !it.isGame }
                .map { it.packageName }
            val allTargets = (recentTargets + launchableTargets).distinct()

            var trimmedCount = 0
            repeat(2) { pass ->
                for (pkg in allTargets) {
                    runCatching {
                        activityManager.killBackgroundProcesses(pkg)
                        if (pass == 0) trimmedCount++
                    }
                }
                if (pass == 0) delay(110L)
            }
            Runtime.getRuntime().gc()
            delay(180L)
            val afterAvailMb = currentAvailRamMb()
            val freedMb = (afterAvailMb - beforeAvailMb).coerceAtLeast(0L)
            trimmedCount to freedMb
        }

    suspend fun runBoost(
        activity: Activity?,
        tier: GraphicsTier,
        targetHz: Int,
        enableDnd: Boolean,
        lockBrightness: Boolean,
        wifiLowLatency: Boolean = true,
        keepScreenAwake: Boolean = true,
        lockRotation: Boolean = false,
        powerProfile: PowerProfile = PowerProfile.GAMING_POWER,
        preferredResolution: String? = null,
        protectedPackages: Set<String>
    ): BoostResult = withContext(Dispatchers.IO) {
        val summary = mutableListOf<String>()
        val beforeAvailMb = currentAvailRamMb()

        val candidates = getEligibleBackgroundApps(protectedPackages)
            .filter { !it.isGame }

        var trimmedCount = 0
        val passes = if (tier.aggressiveMemoryTrim && powerProfile.aggressiveTrim) 2 else 1
        repeat(passes) { pass ->
            for (app in candidates) {
                runCatching {
                    activityManager.killBackgroundProcesses(app.packageName)
                    if (pass == 0) trimmedCount++
                }
            }
            if (pass == 0 && passes > 1) delay(110L)
        }
        Runtime.getRuntime().gc()
        delay(180L)

        val afterAvailMb = currentAvailRamMb()
        val freedMb = (afterAvailMb - beforeAvailMb).coerceAtLeast(0L)
        summary.add(
            if (freedMb > 0L) {
                "Reclaimed $freedMb MB RAM across $trimmedCount background process requests"
            } else {
                "Sent memory trim to $trimmedCount eligible background apps (Android 10+ protects active cached services)"
            }
        )

        // Wi-Fi Low-Latency Lock (API 29+)
        var wifiLowLatencyApplied = false
        if (wifiLowLatency && powerProfile.enableLowLatencyWifi) {
            runCatching {
                val wm = wifiManager ?: return@runCatching
                if (wifiLock == null) {
                    val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        WifiManager.WIFI_MODE_FULL_LOW_LATENCY
                    } else {
                        @Suppress("DEPRECATION")
                        WifiManager.WIFI_MODE_FULL_HIGH_PERF
                    }
                    wifiLock = wm.createWifiLock(mode, "RoKBooster:LowLatencyLock").apply {
                        setReferenceCounted(false)
                    }
                }
                if (wifiLock?.isHeld == false) {
                    wifiLock?.acquire()
                }
                wifiLowLatencyApplied = wifiLock?.isHeld == true
                telemetryMonitor.isWifiLowLatencyHeld = wifiLowLatencyApplied
                if (wifiLowLatencyApplied) {
                    summary.add("Wi-Fi Low-Latency radio lock engaged for steady ping")
                }
            }
        } else {
            releaseWifiLock()
        }

        // Sustained Performance Mode (API 24+)
        var sustainedPerfApplied = false
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N &&
            powerManager.isSustainedPerformanceModeSupported &&
            activity != null
        ) {
            sustainedPerfApplied = withContext(Dispatchers.Main) {
                runCatching {
                    activity.window.setSustainedPerformanceMode(true)
                    true
                }.getOrDefault(false)
            }
            if (sustainedPerfApplied) {
                summary.add("Android Sustained Performance mode enabled for thermal consistency")
            }
        }

        // DND focus mode
        var dndApplied = false
        if (enableDnd) {
            if (notificationManager.isNotificationPolicyAccessGranted) {
                runCatching {
                    if (savedInterruptionFilter == null) {
                        savedInterruptionFilter = notificationManager.currentInterruptionFilter
                    }
                    notificationManager.setInterruptionFilter(
                        NotificationManager.INTERRUPTION_FILTER_PRIORITY
                    )
                    dndApplied = true
                    summary.add("Do Not Disturb (Priority Gaming Focus) enabled")
                }
            } else {
                summary.add("DND skipped — grant Notification Policy Access to silence battle alerts")
            }
        }

        // Brightness lock
        var brightnessApplied = false
        if (lockBrightness) {
            if (Settings.System.canWrite(context)) {
                runCatching {
                    if (savedBrightnessMode == null) {
                        savedBrightnessMode = Settings.System.getInt(
                            context.contentResolver,
                            Settings.System.SCREEN_BRIGHTNESS_MODE
                        )
                        savedBrightnessValue = Settings.System.getInt(
                            context.contentResolver,
                            Settings.System.SCREEN_BRIGHTNESS
                        )
                    }
                    Settings.System.putInt(
                        context.contentResolver,
                        Settings.System.SCREEN_BRIGHTNESS_MODE,
                        Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL
                    )
                    val target255 = ((tier.targetBrightnessPercent / 100f) * 255f).toInt()
                        .coerceIn(20, 255)
                    Settings.System.putInt(
                        context.contentResolver,
                        Settings.System.SCREEN_BRIGHTNESS,
                        target255
                    )
                    brightnessApplied = true
                    summary.add("Screen brightness locked to ${tier.targetBrightnessPercent}%")
                }
            } else {
                summary.add("Brightness lock skipped — grant Modify System Settings permission")
            }
        }

        // Screen Timeout (30 min Keep-Awake) & Rotation Lock
        var screenTimeoutApplied = false
        if (keepScreenAwake && Settings.System.canWrite(context)) {
            runCatching {
                if (savedScreenOffTimeout == null) {
                    savedScreenOffTimeout = Settings.System.getInt(
                        context.contentResolver,
                        Settings.System.SCREEN_OFF_TIMEOUT
                    )
                }
                Settings.System.putInt(
                    context.contentResolver,
                    Settings.System.SCREEN_OFF_TIMEOUT,
                    1_800_000
                )
                screenTimeoutApplied = true
                summary.add("Screen sleep timeout extended to 30 min during match")
            }
        }

        if (lockRotation && Settings.System.canWrite(context)) {
            runCatching {
                if (savedAutoRotate == null) {
                    savedAutoRotate = Settings.System.getInt(
                        context.contentResolver,
                        Settings.System.ACCELEROMETER_ROTATION
                    )
                }
                Settings.System.putInt(
                    context.contentResolver,
                    Settings.System.ACCELEROMETER_ROTATION,
                    0
                )
                summary.add("Screen orientation locked to prevent accidental flips")
            }
        }

        // Display refresh rate & resolution (in-app window mode)
        val effectiveHz = targetHz.coerceAtMost(powerProfile.targetHzCap)
        val appliedHz = withContext(Dispatchers.Main) {
            telemetryMonitor.applyDisplayRefreshRate(activity, effectiveHz, preferredResolution)
        }
        summary.add("Power Profile: ${powerProfile.title} • Window target ${appliedHz}Hz (${tier.title})")

        // Refresh ping sample so UI shows live latency after boost
        telemetryMonitor.probeNetworkPingMs()

        BoostResult(
            timestampMs = System.currentTimeMillis(),
            ramFreedMb = freedMb,
            trimmedProcessCount = trimmedCount,
            dndApplied = dndApplied,
            brightnessApplied = brightnessApplied,
            wifiLowLatencyApplied = wifiLowLatencyApplied,
            sustainedPerfApplied = sustainedPerfApplied,
            screenTimeoutApplied = screenTimeoutApplied,
            targetHzApplied = appliedHz,
            summaryLines = summary
        )
    }

    fun applyManualBrightnessPercent(percent: Int): Boolean {
        if (!Settings.System.canWrite(context)) return false
        return runCatching {
            if (savedBrightnessMode == null) {
                savedBrightnessMode = Settings.System.getInt(
                    context.contentResolver,
                    Settings.System.SCREEN_BRIGHTNESS_MODE
                )
                savedBrightnessValue = Settings.System.getInt(
                    context.contentResolver,
                    Settings.System.SCREEN_BRIGHTNESS
                )
            }
            Settings.System.putInt(
                context.contentResolver,
                Settings.System.SCREEN_BRIGHTNESS_MODE,
                Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL
            )
            val target255 = ((percent.coerceIn(10, 100) / 100f) * 255f).toInt().coerceIn(20, 255)
            Settings.System.putInt(
                context.contentResolver,
                Settings.System.SCREEN_BRIGHTNESS,
                target255
            )
            true
        }.getOrDefault(false)
    }

    fun releaseWifiLock() {
        runCatching {
            if (wifiLock?.isHeld == true) {
                wifiLock?.release()
            }
        }
        telemetryMonitor.isWifiLowLatencyHeld = false
    }

    fun restorePreviousSettings(activity: Activity? = null): Boolean {
        var restored = false
        if (wifiLock?.isHeld == true) {
            releaseWifiLock()
            restored = true
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N && activity != null) {
            runCatching {
                activity.runOnUiThread {
                    runCatching { activity.window.setSustainedPerformanceMode(false) }
                }
            }
        }
        savedInterruptionFilter?.let { prev ->
            if (notificationManager.isNotificationPolicyAccessGranted) {
                runCatching {
                    notificationManager.setInterruptionFilter(prev)
                    restored = true
                }
            }
            savedInterruptionFilter = null
        }
        if (Settings.System.canWrite(context)) {
            savedBrightnessMode?.let { mode ->
                runCatching {
                    Settings.System.putInt(
                        context.contentResolver,
                        Settings.System.SCREEN_BRIGHTNESS_MODE,
                        mode
                    )
                    restored = true
                }
            }
            savedBrightnessValue?.let { value ->
                runCatching {
                    Settings.System.putInt(
                        context.contentResolver,
                        Settings.System.SCREEN_BRIGHTNESS,
                        value
                    )
                    restored = true
                }
            }
            savedScreenOffTimeout?.let { timeout ->
                runCatching {
                    Settings.System.putInt(
                        context.contentResolver,
                        Settings.System.SCREEN_OFF_TIMEOUT,
                        timeout
                    )
                    restored = true
                }
            }
            savedAutoRotate?.let { rotate ->
                runCatching {
                    Settings.System.putInt(
                        context.contentResolver,
                        Settings.System.ACCELEROMETER_ROTATION,
                        rotate
                    )
                    restored = true
                }
            }
        }
        savedBrightnessMode = null
        savedBrightnessValue = null
        savedScreenOffTimeout = null
        savedAutoRotate = null
        return restored
    }

    suspend fun scanCacheAndStorage(): CacheScanReport = withContext(Dispatchers.IO) {
        val ownCache = dirSizeBytes(context.cacheDir) +
            dirSizeBytes(context.codeCacheDir) +
            (context.externalCacheDir?.let { dirSizeBytes(it) } ?: 0L)

        val statFs = StatFs(Environment.getDataDirectory().path)
        val totalBytes = statFs.totalBytes
        val freeBytes = statFs.availableBytes

        val apps = if (hasUsageStatsPermission() && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            gameDetector.getAllLaunchableApps()
                .take(30)
                .mapNotNull { entry ->
                    val cache = queryAppCacheSizeBytes(entry.packageName) ?: return@mapNotNull null
                    if (cache <= 0L) return@mapNotNull null
                    BackgroundAppInfo(
                        packageName = entry.packageName,
                        appName = entry.displayName,
                        lastUsedTimestampMs = 0L,
                        cacheBytes = cache,
                        isGame = entry.isDetectedGame
                    )
                }
                .sortedByDescending { it.cacheBytes ?: 0L }
                .take(12)
        } else {
            emptyList()
        }

        CacheScanReport(
            ownAppCacheBytes = ownCache,
            internalTotalBytes = totalBytes,
            internalFreeBytes = freeBytes,
            appCacheInspectList = apps
        )
    }

    suspend fun cleanSafeLocalCache(): Long = withContext(Dispatchers.IO) {
        val before = dirSizeBytes(context.cacheDir) +
            dirSizeBytes(context.codeCacheDir) +
            (context.externalCacheDir?.let { dirSizeBytes(it) } ?: 0L)

        deleteDirChildren(context.cacheDir)
        deleteDirChildren(context.codeCacheDir)
        context.externalCacheDir?.let { deleteDirChildren(it) }

        val after = dirSizeBytes(context.cacheDir) +
            dirSizeBytes(context.codeCacheDir) +
            (context.externalCacheDir?.let { dirSizeBytes(it) } ?: 0L)

        (before - after).coerceAtLeast(0L)
    }

    private fun queryAppCacheSizeBytes(packageName: String): Long? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return null
        return runCatching {
            val ssm = context.getSystemService(Context.STORAGE_STATS_SERVICE) as StorageStatsManager
            val appInfo: ApplicationInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.getApplicationInfo(
                    packageName,
                    PackageManager.ApplicationInfoFlags.of(0L)
                )
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getApplicationInfo(packageName, 0)
            }
            val stats = ssm.queryStatsForPackage(
                appInfo.storageUuid,
                packageName,
                Process.myUserHandle()
            )
            stats.cacheBytes
        }.getOrNull()
    }

    private fun currentAvailRamMb(): Long {
        val memInfo = ActivityManager.MemoryInfo()
        activityManager.getMemoryInfo(memInfo)
        return memInfo.availMem / (1024L * 1024L)
    }

    private fun dirSizeBytes(dir: File?): Long {
        if (dir == null || !dir.exists()) return 0L
        var sum = 0L
        dir.listFiles()?.forEach { child ->
            sum += if (child.isDirectory) dirSizeBytes(child) else child.length()
        }
        return sum
    }

    private fun deleteDirChildren(dir: File?) {
        if (dir == null || !dir.exists()) return
        dir.listFiles()?.forEach { child ->
            if (child.isDirectory) {
                deleteDirChildren(child)
                child.delete()
            } else {
                child.delete()
            }
        }
    }

    // System Intent Builders (safe, zero-root)
    fun launchGameIntent(packageName: String): Intent? =
        context.packageManager.getLaunchIntentForPackage(packageName)?.apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

    fun openAppDetailsIntent(packageName: String): Intent =
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

    fun openUsageAccessIntent(): Intent =
        Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

    fun openDndAccessIntent(): Intent =
        Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

    fun openWriteSettingsIntent(): Intent =
        Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS).apply {
            data = Uri.fromParts("package", context.packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

    fun openDisplaySettingsIntent(): Intent =
        Intent(Settings.ACTION_DISPLAY_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

    fun openBatterySaverSettingsIntent(): Intent =
        Intent(Settings.ACTION_BATTERY_SAVER_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

    fun openDnsSettingsIntent(): Intent =
        Intent(Settings.ACTION_WIRELESS_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

    fun openWifiSettingsIntent(): Intent =
        Intent(Settings.ACTION_WIFI_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

    fun openDataUsageIntent(): Intent =
        Intent(Settings.ACTION_DATA_USAGE_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

    fun openNotificationSettingsIntent(): Intent =
        Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
            putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

    fun openScreenRecorderIntentOrNull(): Intent? {
        val candidates = listOf(
            "com.miui.screenrecorder",
            "com.samsung.android.app.smartcapture",
            "com.oplus.screenrecorder",
            "com.coloros.screenrecorder"
        )
        for (pkg in candidates) {
            val launch = context.packageManager.getLaunchIntentForPackage(pkg)
            if (launch != null) return launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return null
    }

    fun openOemGameSuiteIntent(): Intent {
        val miuiIntent = Intent().apply {
            setClassName(
                "com.miui.securitycenter",
                "com.miui.gamebooster.ui.GameBoosterMainActivity"
            )
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (context.packageManager.resolveActivity(miuiIntent, 0) != null) return miuiIntent

        val oemPkgs = listOf(
            "com.samsung.android.game.gamehome",
            "com.oplus.games",
            "com.coloros.gamespace",
            "com.vivo.gamecube",
            "com.miui.securitycenter"
        )
        for (pkg in oemPkgs) {
            val intent = context.packageManager.getLaunchIntentForPackage(pkg)
            if (intent != null) return intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return openDisplaySettingsIntent()
    }

    fun openXiaomiGameTurboIntentOrFallback(): Intent = openOemGameSuiteIntent()

    fun buildOemGuide(): OemGuideInfo {
        val brand = "${Build.MANUFACTURER} ${Build.BRAND}".lowercase()
        return when {
            brand.contains("xiaomi") || brand.contains("redmi") || brand.contains("poco") -> OemGuideInfo(
                manufacturerName = "Xiaomi / Redmi / POCO",
                osSkin = "HyperOS / MIUI",
                gameSuiteName = "Game Turbo",
                tips = listOf(
                    "Set Battery Saver -> 'No restrictions' for RoK Booster & your games.",
                    "Display -> Refresh Rate -> Custom -> Max Hz and enable inside Game Turbo.",
                    "Turn off Memory Extension if free physical RAM > 6 GB to reduce I/O stutter."
                )
            )
            brand.contains("samsung") -> OemGuideInfo(
                manufacturerName = "Samsung Galaxy",
                osSkin = "One UI",
                gameSuiteName = "Gaming Hub / Game Booster",
                tips = listOf(
                    "Open Game Booster -> Labs -> enable Alternate Game Performance Management.",
                    "Set Motion Smoothness to Adaptive (120Hz) and disable Adaptive Battery throttling for games.",
                    "Keep Thermal Guardian threshold around 41–42°C for long sessions."
                )
            )
            brand.contains("oneplus") || brand.contains("oppo") || brand.contains("realme") -> OemGuideInfo(
                manufacturerName = "OnePlus / OPPO / realme",
                osSkin = "OxygenOS / ColorOS / realme UI",
                gameSuiteName = "HyperBoost Games",
                tips = listOf(
                    "Launch games through HyperBoost / Games app and select Pro Gamer mode.",
                    "Battery -> More Battery Settings -> enable High Performance Mode only when plugged off or cool.",
                    "Allow background activity for RoK Booster so Auto Game Mode stays active."
                )
            )
            brand.contains("vivo") || brand.contains("iqoo") -> OemGuideInfo(
                manufacturerName = "vivo / iQOO",
                osSkin = "Funtouch OS / OriginOS",
                gameSuiteName = "Ultra Game Mode",
                tips = listOf(
                    "Enable Ultra Game Mode -> Esports Mode & 4D Vibration/Touch tuning.",
                    "Set High Background Power Consumption allowed for RoK Booster."
                )
            )
            brand.contains("google") -> OemGuideInfo(
                manufacturerName = "Google Pixel",
                osSkin = "Pixel UI (Android)",
                gameSuiteName = "Game Dashboard",
                tips = listOf(
                    "Swipe from screen edge during games to open Pixel Game Dashboard Optimization.",
                    "Disable Battery Saver & Adaptive Charging heat during active play."
                )
            )
            else -> OemGuideInfo(
                manufacturerName = Build.MANUFACTURER.ifBlank { "Android Device" },
                osSkin = "Android ${Build.VERSION.RELEASE}",
                gameSuiteName = "System Display & Battery",
                tips = listOf(
                    "Disable Battery Saver and set app battery optimization to Unrestricted.",
                    "Lock Display Refresh Rate to the highest stable Hz your thermals allow."
                )
            )
        }
    }
}
