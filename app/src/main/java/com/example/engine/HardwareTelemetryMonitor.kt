package com.example.engine

import android.app.Activity
import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.display.DisplayManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.TrafficStats
import android.net.wifi.WifiInfo
import android.net.wifi.WifiManager
import android.opengl.EGL14
import android.opengl.EGLConfig
import android.opengl.GLES20
import android.os.BatteryManager
import android.os.Build
import android.os.PerformanceHintManager
import android.os.PowerManager
import android.os.Process
import android.view.Choreographer
import android.view.Display
import com.example.model.DisplayModeInfo
import com.example.model.GpuHardwareInfo
import com.example.model.HardwareTelemetry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.InetSocketAddress
import java.net.Socket
import kotlin.math.roundToInt

class HardwareTelemetryMonitor(private val context: Context) {

    private val activityManager =
        context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
    private val powerManager =
        context.getSystemService(Context.POWER_SERVICE) as PowerManager
    private val batteryManager =
        context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
    private val displayManager =
        context.getSystemService(Context.DISPLAY_SERVICE) as DisplayManager
    private val connectivityManager =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    private val wifiManager =
        context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager

    private var prevCpuTotal: Long = 0L
    private var prevCpuIdle: Long = 0L

    @Volatile
    private var latestPingMs: Int? = null

    @Volatile
    var isWifiLowLatencyHeld: Boolean = false

    @Volatile
    private var cachedGpuInfo: GpuHardwareInfo? = null

    private var hintSession: PerformanceHintManager.Session? = null

    // Real Choreographer frame-pacing tracker
    @Volatile
    private var measuredFps: Int = 0

    @Volatile
    private var measuredFrameTimeMs: Float = 0f

    @Volatile
    private var jankCounter: Int = 0

    private var frameCount = 0
    private var windowStartNs = 0L
    private var lastFrameNs = 0L
    private var isChoreographerRunning = false

    private val frameCallback = object : Choreographer.FrameCallback {
        override fun doFrame(frameTimeNanos: Long) {
            if (!isChoreographerRunning) return
            if (windowStartNs == 0L) {
                windowStartNs = frameTimeNanos
                lastFrameNs = frameTimeNanos
                frameCount = 0
            } else {
                val frameDeltaNs = frameTimeNanos - lastFrameNs
                if (frameDeltaNs > 0L) {
                    val frameMs = frameDeltaNs / 1_000_000f
                    measuredFrameTimeMs = frameMs
                    val targetIntervalMs = 1000f / getCurrentDisplayRefreshRate().coerceAtLeast(60)
                    if (frameMs > targetIntervalMs * 1.6f) {
                        jankCounter++
                    }
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        runCatching { hintSession?.reportActualWorkDuration(frameDeltaNs) }
                    }
                }
                lastFrameNs = frameTimeNanos
                frameCount++
                val windowElapsedNs = frameTimeNanos - windowStartNs
                if (windowElapsedNs >= 1_000_000_000L) {
                    measuredFps = ((frameCount * 1_000_000_000.0) / windowElapsedNs).roundToInt()
                    frameCount = 0
                    windowStartNs = frameTimeNanos
                }
            }
            Choreographer.getInstance().postFrameCallback(this)
        }
    }

    fun startFrameMonitoring() {
        if (!isChoreographerRunning) {
            isChoreographerRunning = true
            windowStartNs = 0L
            lastFrameNs = 0L
            frameCount = 0
            initPerformanceHintSession(getCurrentDisplayRefreshRate())
            Choreographer.getInstance().postFrameCallback(frameCallback)
        }
    }

    fun stopFrameMonitoring() {
        isChoreographerRunning = false
        Choreographer.getInstance().removeFrameCallback(frameCallback)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            runCatching { hintSession?.close() }
            hintSession = null
        }
    }

    private fun initPerformanceHintSession(targetHz: Int) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
        runCatching {
            val phm = context.getSystemService(PerformanceHintManager::class.java) ?: return
            val targetDurationNs = 1_000_000_000L / targetHz.coerceAtLeast(60)
            hintSession?.close()
            hintSession = phm.createHintSession(intArrayOf(Process.myTid()), targetDurationNs)
        }
    }

    suspend fun probeNetworkPingMs(): Int? = withContext(Dispatchers.IO) {
        val activeNetwork = connectivityManager.activeNetwork
        val caps = connectivityManager.getNetworkCapabilities(activeNetwork)
        if (caps == null || !caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)) {
            latestPingMs = null
            return@withContext null
        }
        val measured = runCatching {
            val startNs = System.nanoTime()
            Socket().use { socket ->
                socket.connect(InetSocketAddress("1.1.1.1", 443), 1200)
            }
            ((System.nanoTime() - startNs) / 1_000_000L).toInt().coerceIn(1, 999)
        }.getOrNull() ?: runCatching {
            val startNs = System.nanoTime()
            Socket().use { socket ->
                socket.connect(InetSocketAddress("8.8.8.8", 53), 1200)
            }
            ((System.nanoTime() - startNs) / 1_000_000L).toInt().coerceIn(1, 999)
        }.getOrNull()
        latestPingMs = measured
        measured
    }

    private data class WifiNetworkDetails(
        val label: String,
        val rssi: Int?,
        val linkMbps: Int?,
        val frequencyMhz: Int?,
        val bandLabel: String
    )

    private fun readNetworkSummary(): WifiNetworkDetails {
        val activeNetwork = connectivityManager.activeNetwork
        val caps = connectivityManager.getNetworkCapabilities(activeNetwork)
            ?: return WifiNetworkDetails("Offline", null, null, null, "--")

        return when {
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> {
                val wifiInfo: WifiInfo? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    (caps.transportInfo as? WifiInfo) ?: runCatching {
                        @Suppress("DEPRECATION")
                        wifiManager?.connectionInfo
                    }.getOrNull()
                } else {
                    runCatching {
                        @Suppress("DEPRECATION")
                        wifiManager?.connectionInfo
                    }.getOrNull()
                }
                val rssi = wifiInfo?.rssi?.takeIf { it in -120..-10 }
                val linkMbps = wifiInfo?.linkSpeed?.takeIf { it > 0 }
                val freqMhz = wifiInfo?.frequency?.takeIf { it > 1000 }
                val band = when {
                    freqMhz == null -> "--"
                    freqMhz >= 5925 -> "6 GHz"
                    freqMhz >= 4900 -> "5 GHz"
                    else -> "2.4 GHz"
                }
                val label = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    when (wifiInfo?.wifiStandard) {
                        android.net.wifi.ScanResult.WIFI_STANDARD_11BE -> "Wi-Fi 7"
                        android.net.wifi.ScanResult.WIFI_STANDARD_11AX -> "Wi-Fi 6"
                        android.net.wifi.ScanResult.WIFI_STANDARD_11AC -> "Wi-Fi 5"
                        else -> "Wi-Fi"
                    }
                } else {
                    "Wi-Fi"
                }
                WifiNetworkDetails(label, rssi, linkMbps, freqMhz, band)
            }
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ->
                WifiNetworkDetails("Cellular 5G/LTE", null, null, null, "Mobile")
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) ->
                WifiNetworkDetails("Ethernet", null, null, null, "Wired")
            else -> WifiNetworkDetails("Connected", null, null, null, "--")
        }
    }

    fun readGpuInfo(): GpuHardwareInfo {
        cachedGpuInfo?.let { return it }
        val info = queryEglGpuInfo()
        cachedGpuInfo = info
        return info
    }

    private fun queryEglGpuInfo(): GpuHardwareInfo {
        val fallbackGles = runCatching {
            "OpenGL ES ${activityManager.deviceConfigurationInfo.glEsVersion}"
        }.getOrDefault("OpenGL ES")

        return runCatching {
            val display = EGL14.eglGetDisplay(EGL14.EGL_DEFAULT_DISPLAY)
            if (display == EGL14.EGL_NO_DISPLAY) {
                return GpuHardwareInfo("System GPU", "EGL Unavailable", fallbackGles, false)
            }
            val vers = IntArray(2)
            if (!EGL14.eglInitialize(display, vers, 0, vers, 1)) {
                return GpuHardwareInfo("System GPU", "EGL Init Skipped", fallbackGles, false)
            }
            try {
                val configAttr = intArrayOf(
                    EGL14.EGL_RENDERABLE_TYPE, EGL14.EGL_OPENGL_ES2_BIT,
                    EGL14.EGL_SURFACE_TYPE, EGL14.EGL_PBUFFER_BIT,
                    EGL14.EGL_RED_SIZE, 8,
                    EGL14.EGL_GREEN_SIZE, 8,
                    EGL14.EGL_BLUE_SIZE, 8,
                    EGL14.EGL_NONE
                )
                val configs = arrayOfNulls<EGLConfig>(1)
                val numConfigs = IntArray(1)
                if (!EGL14.eglChooseConfig(display, configAttr, 0, configs, 0, 1, numConfigs, 0) ||
                    numConfigs[0] <= 0 || configs[0] == null
                ) {
                    return GpuHardwareInfo("System GPU", "Unknown Renderer", fallbackGles, false)
                }
                val surfAttr = intArrayOf(EGL14.EGL_WIDTH, 1, EGL14.EGL_HEIGHT, 1, EGL14.EGL_NONE)
                val surface = EGL14.eglCreatePbufferSurface(display, configs[0], surfAttr, 0)
                val ctxAttr = intArrayOf(EGL14.EGL_CONTEXT_CLIENT_VERSION, 2, EGL14.EGL_NONE)
                val eglContext = EGL14.eglCreateContext(display, configs[0], EGL14.EGL_NO_CONTEXT, ctxAttr, 0)
                try {
                    EGL14.eglMakeCurrent(display, surface, surface, eglContext)
                    val vendor = GLES20.glGetString(GLES20.GL_VENDOR)?.takeIf { it.isNotBlank() } ?: "System GPU"
                    val renderer = GLES20.glGetString(GLES20.GL_RENDERER)?.takeIf { it.isNotBlank() } ?: "Standard GLES"
                    val version = GLES20.glGetString(GLES20.GL_VERSION)?.takeIf { it.isNotBlank() } ?: fallbackGles
                    GpuHardwareInfo(
                        vendor = vendor,
                        renderer = renderer,
                        glesVersion = version,
                        eglChecked = true
                    )
                } finally {
                    EGL14.eglMakeCurrent(display, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_CONTEXT)
                    EGL14.eglDestroyContext(display, eglContext)
                    EGL14.eglDestroySurface(display, surface)
                }
            } finally {
                EGL14.eglTerminate(display)
            }
        }.getOrElse {
            GpuHardwareInfo("System GPU", Build.HARDWARE.ifBlank { "Standard SoC" }, fallbackGles, false)
        }
    }

    fun readSnapshot(): HardwareTelemetry {
        val memInfo = ActivityManager.MemoryInfo()
        activityManager.getMemoryInfo(memInfo)
        val totalMb = memInfo.totalMem / (1024L * 1024L)
        val availMb = memInfo.availMem / (1024L * 1024L)
        val usedMb = (totalMb - availMb).coerceAtLeast(0L)
        val ramPct = if (totalMb > 0L) ((usedMb * 100.0) / totalMb).roundToInt() else 0

        val batteryIntent = context.registerReceiver(
            null,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        )
        val tempTenths = batteryIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0
        val batteryTempC = tempTenths / 10f
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: 0
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val batteryPct = if (scale > 0 && level >= 0) (level * 100) / scale else 0
        val voltageMv = batteryIntent?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0) ?: 0
        val healthCode = batteryIntent?.getIntExtra(BatteryManager.EXTRA_HEALTH, BatteryManager.BATTERY_HEALTH_GOOD)
            ?: BatteryManager.BATTERY_HEALTH_GOOD
        val batteryHealthLabel = when (healthCode) {
            BatteryManager.BATTERY_HEALTH_OVERHEAT -> "Overheat"
            BatteryManager.BATTERY_HEALTH_DEAD -> "Degraded"
            BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> "Over Voltage"
            BatteryManager.BATTERY_HEALTH_COLD -> "Cold"
            else -> "Good"
        }
        val plugged = batteryIntent?.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) ?: 0
        val chargeSourceLabel = when (plugged) {
            BatteryManager.BATTERY_PLUGGED_AC -> "AC Fast"
            BatteryManager.BATTERY_PLUGGED_USB -> "USB"
            BatteryManager.BATTERY_PLUGGED_WIRELESS -> "Wireless"
            else -> "Battery"
        }
        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL

        val currentUa = runCatching {
            batteryManager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW)
        }.getOrNull()
        val currentMa = if (currentUa != null && currentUa != Int.MIN_VALUE) {
            currentUa / 1000
        } else null

        val thermalLevel = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            powerManager.currentThermalStatus
        } else {
            0
        }
        val thermalLabel = when (thermalLevel) {
            PowerManager.THERMAL_STATUS_NONE -> "Nominal"
            PowerManager.THERMAL_STATUS_LIGHT -> "Light Warmth"
            PowerManager.THERMAL_STATUS_MODERATE -> "Moderate Load"
            PowerManager.THERMAL_STATUS_SEVERE -> "Severe Thermal"
            PowerManager.THERMAL_STATUS_CRITICAL -> "Critical Heat"
            PowerManager.THERMAL_STATUS_EMERGENCY -> "Emergency"
            PowerManager.THERMAL_STATUS_SHUTDOWN -> "Shutdown Risk"
            else -> "Nominal"
        }

        val headroom = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            runCatching {
                val h = powerManager.getThermalHeadroom(10)
                if (h.isNaN()) null else h
            }.getOrNull()
        } else null

        val (cpuPct, cpuSource) = readRealCpuLoad()
        val coreFreqs = readCpuCoreFrequenciesMhz()
        val (cpuTemp, cpuTempSrc) = readRealCpuTemperature()

        val displayModes = getSupportedDisplayModes()
        val currentMode = displayModes.firstOrNull { it.isCurrent }
        val currentHz = currentMode?.refreshRateHz ?: getCurrentDisplayRefreshRate()
        val maxHz = displayModes.maxOfOrNull { it.refreshRateHz } ?: currentHz
        val netDetails = readNetworkSummary()

        val mobileRx = TrafficStats.getMobileRxBytes().takeIf { it >= 0L } ?: 0L
        val mobileTx = TrafficStats.getMobileTxBytes().takeIf { it >= 0L } ?: 0L
        val totalRx = TrafficStats.getTotalRxBytes().takeIf { it >= 0L } ?: 0L
        val totalTx = TrafficStats.getTotalTxBytes().takeIf { it >= 0L } ?: 0L

        val manufacturer = Build.MANUFACTURER.orEmpty()
        val isXiaomi = manufacturer.equals("Xiaomi", ignoreCase = true) ||
            manufacturer.equals("Redmi", ignoreCase = true) ||
            manufacturer.equals("POCO", ignoreCase = true) ||
            Build.BRAND.equals("Xiaomi", ignoreCase = true) ||
            Build.BRAND.equals("Redmi", ignoreCase = true) ||
            Build.BRAND.equals("POCO", ignoreCase = true)

        val osSkinVersion = if (isXiaomi) readXiaomiOsVersion() else null

        return HardwareTelemetry(
            ramTotalMb = totalMb,
            ramAvailMb = availMb,
            ramUsedMb = usedMb,
            ramUsagePercent = ramPct,
            isLowMemory = memInfo.lowMemory,
            cpuUsagePercent = cpuPct,
            cpuSourceLabel = cpuSource,
            cpuCoreFreqsMhz = coreFreqs,
            cpuCoreCount = Runtime.getRuntime().availableProcessors(),
            cpuAbiLabel = Build.SUPPORTED_ABIS.firstOrNull().orEmpty(),
            cpuTempC = cpuTemp,
            cpuTempSource = cpuTempSrc,
            gpuInfo = readGpuInfo(),
            batteryTempC = batteryTempC,
            batteryLevel = batteryPct,
            batteryVoltageMv = voltageMv,
            batteryHealthLabel = batteryHealthLabel,
            chargeSourceLabel = chargeSourceLabel,
            isCharging = isCharging,
            batteryCurrentMa = currentMa,
            thermalStatusLevel = thermalLevel,
            thermalStatusLabel = thermalLabel,
            thermalHeadroom = headroom,
            renderFps = if (measuredFps > 0) measuredFps else currentHz,
            frameTimeMs = measuredFrameTimeMs,
            jankCount = jankCounter,
            currentDisplayHz = currentHz,
            maxSupportedHz = maxHz,
            currentResolutionLabel = currentMode?.resolutionLabel.orEmpty(),
            isPowerSaveMode = powerManager.isPowerSaveMode,
            isSustainedPerformanceSupported = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                powerManager.isSustainedPerformanceModeSupported
            } else false,
            networkTypeLabel = netDetails.label,
            networkPingMs = latestPingMs,
            wifiRssiDbm = netDetails.rssi,
            wifiLinkSpeedMbps = netDetails.linkMbps,
            wifiFrequencyMhz = netDetails.frequencyMhz,
            wifiBandLabel = netDetails.bandLabel,
            wifiLowLatencyActive = isWifiLowLatencyHeld,
            mobileRxBytes = mobileRx,
            mobileTxBytes = mobileTx,
            totalRxBytes = totalRx,
            totalTxBytes = totalTx,
            deviceManufacturer = manufacturer,
            deviceModel = Build.MODEL.orEmpty(),
            androidVersionLabel = "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})",
            isXiaomiDevice = isXiaomi,
            miuiOrHyperOsVersion = osSkinVersion
        )
    }

    private fun readRealCpuLoad(): Pair<Int?, String> {
        // Attempt /proc/stat first (works on some OEM/API configs, blocked by SELinux on stock Android 8+)
        val procStatResult = runCatching {
            val line = File("/proc/stat").bufferedReader().use { it.readLine() }
            if (line != null && line.startsWith("cpu ")) {
                val parts = line.trim().split(Regex("\\s+")).drop(1).mapNotNull { it.toLongOrNull() }
                if (parts.size >= 4) {
                    val idle = parts[3] + (parts.getOrNull(4) ?: 0L)
                    val total = parts.sum()
                    val deltaTotal = total - prevCpuTotal
                    val deltaIdle = idle - prevCpuIdle
                    prevCpuTotal = total
                    prevCpuIdle = idle
                    if (deltaTotal > 0L) {
                        val usage = (((deltaTotal - deltaIdle).toDouble() / deltaTotal) * 100.0)
                            .roundToInt().coerceIn(0, 100)
                        usage to "/proc/stat"
                    } else {
                        0 to "/proc/stat"
                    }
                } else null
            } else null
        }.getOrNull()
        if (procStatResult != null) return procStatResult

        // Fallback: compute real frequency-scaling ratio across readable sysfs CPU cores
        val coreCount = Runtime.getRuntime().availableProcessors().coerceAtLeast(1)
        val ratios = mutableListOf<Double>()
        for (i in 0 until coreCount) {
            val cur = readLongFile("/sys/devices/system/cpu/cpu$i/cpufreq/scaling_cur_freq")
            val max = readLongFile("/sys/devices/system/cpu/cpu$i/cpufreq/cpuinfo_max_freq")
            if (cur != null && max != null && max > 0L) {
                ratios.add((cur.toDouble() / max.toDouble()).coerceIn(0.0, 1.0))
            }
        }
        return if (ratios.isNotEmpty()) {
            val pct = (ratios.average() * 100.0).roundToInt().coerceIn(0, 100)
            pct to "Sysfs Core Freq"
        } else {
            null to "Restricted by SELinux"
        }
    }

    private fun readCpuCoreFrequenciesMhz(): List<Int> {
        val coreCount = Runtime.getRuntime().availableProcessors().coerceAtMost(12)
        val freqs = mutableListOf<Int>()
        for (i in 0 until coreCount) {
            val curKhz = readLongFile("/sys/devices/system/cpu/cpu$i/cpufreq/scaling_cur_freq")
            if (curKhz != null && curKhz > 0L) {
                freqs.add((curKhz / 1000L).toInt())
            }
        }
        return freqs
    }

    private fun readLongFile(path: String): Long? = runCatching {
        val file = File(path)
        if (file.canRead()) file.readText().trim().toLongOrNull() else null
    }.getOrNull()

    private fun readRealCpuTemperature(): Pair<Float?, String> {
        // Attempt reading Android sysfs thermal zones (accessible on some devices; restricted by SELinux on others)
        for (zone in 0..18) {
            val typeFile = File("/sys/class/thermal/thermal_zone$zone/type")
            val tempFile = File("/sys/class/thermal/thermal_zone$zone/temp")
            val result = runCatching {
                if (tempFile.canRead()) {
                    val zoneType = if (typeFile.canRead()) typeFile.readText().trim().lowercase() else ""
                    val isCpuZone = zoneType.contains("cpu") ||
                        zoneType.contains("soc") ||
                        zoneType.contains("tsens") ||
                        zoneType.contains("ap") ||
                        zoneType.isEmpty()
                    if (isCpuZone) {
                        val raw = tempFile.readText().trim().toFloatOrNull()
                        if (raw != null && raw > 0f) {
                            val celsius = if (raw > 1000f) raw / 1000f else if (raw > 150f) raw / 10f else raw
                            if (celsius in 15f..110f) {
                                celsius to (zoneType.ifBlank { "thermal_zone$zone" })
                            } else null
                        } else null
                    } else null
                } else null
            }.getOrNull()
            if (result != null) return result
        }
        return null to "SELinux Restricted (Using Battery/Thermal API)"
    }

    fun getSupportedDisplayModes(): List<DisplayModeInfo> {
        val display: Display = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            displayManager.getDisplay(Display.DEFAULT_DISPLAY)
        } else {
            @Suppress("DEPRECATION")
            displayManager.getDisplay(Display.DEFAULT_DISPLAY)
        } ?: return emptyList()

        val activeModeId = display.mode.modeId
        return display.supportedModes
            .map { mode ->
                DisplayModeInfo(
                    modeId = mode.modeId,
                    width = mode.physicalWidth,
                    height = mode.physicalHeight,
                    refreshRateHz = mode.refreshRate.roundToInt(),
                    rawRefreshRate = mode.refreshRate,
                    isCurrent = mode.modeId == activeModeId
                )
            }
            .sortedWith(
                compareByDescending<DisplayModeInfo> { it.refreshRateHz }
                    .thenByDescending { it.width * it.height }
            )
    }

    fun getCurrentDisplayRefreshRate(): Int {
        val display = displayManager.getDisplay(Display.DEFAULT_DISPLAY) ?: return 60
        return display.mode.refreshRate.roundToInt()
    }

    fun applyDisplayRefreshRate(
        activity: Activity?,
        targetHz: Int,
        preferredResolution: String? = null
    ): Int {
        if (activity == null) return getCurrentDisplayRefreshRate()
        val modes = getSupportedDisplayModes()
        if (modes.isEmpty()) return getCurrentDisplayRefreshRate()

        val currentResolution = modes.firstOrNull { it.isCurrent } ?: modes.first()
        val matchingResModes = if (!preferredResolution.isNullOrBlank()) {
            modes.filter { it.resolutionLabel == preferredResolution }
        } else {
            modes.filter {
                it.width == currentResolution.width && it.height == currentResolution.height
            }
        }.ifEmpty { modes }

        val chosen = matchingResModes.minByOrNull { kotlin.math.abs(it.refreshRateHz - targetHz) }
            ?: modes.first()

        val params = activity.window.attributes
        params.preferredDisplayModeId = chosen.modeId
        activity.window.attributes = params
        return chosen.refreshRateHz
    }

    private fun readXiaomiOsVersion(): String? {
        return runCatching {
            val spClass = Class.forName("android.os.SystemProperties")
            val getMethod = spClass.getMethod("get", String::class.java, String::class.java)
            val hyperOs = getMethod.invoke(null, "ro.mi.os.version.name", "") as? String
            val miui = getMethod.invoke(null, "ro.miui.ui.version.name", "") as? String
            when {
                !hyperOs.isNullOrBlank() -> "HyperOS $hyperOs"
                !miui.isNullOrBlank() -> "MIUI $miui"
                else -> "Xiaomi HyperOS/MIUI"
            }
        }.getOrNull()
    }
}
