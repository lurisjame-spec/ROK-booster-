package com.example

import com.example.model.BattlePreset
import com.example.model.GpuHardwareInfo
import com.example.model.GraphicsTier
import com.example.model.HardwareTelemetry
import com.example.model.NetworkStabilityResult
import com.example.model.PowerProfile
import com.example.model.RokPlayMode
import com.example.model.RokProfileConfig
import com.example.model.SafScannedFile
import com.example.model.SafStorageScanResult
import com.example.model.StorageFileCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun rokProfileSwitchesBetweenNormalAndLargeBattle() {
        val config = RokProfileConfig(
            powerProfile = PowerProfile.GAMING_POWER,
            activePlayMode = RokPlayMode.NORMAL,
            normalTier = GraphicsTier.LOW,
            normalTargetHz = 60,
            battleTier = GraphicsTier.HIGH,
            battleTargetHz = 120,
            activeBattlePreset = BattlePreset.KVK
        )
        assertEquals(GraphicsTier.LOW, config.currentTier())
        assertEquals(60, config.currentTargetHz())

        val battleConfig = config.copy(activePlayMode = RokPlayMode.LARGE_BATTLE)
        assertEquals(GraphicsTier.HIGH, battleConfig.currentTier())
        assertEquals(120, battleConfig.currentTargetHz())
    }

    @Test
    fun powerProfileCapsTargetRefreshRate() {
        val batteryConfig = RokProfileConfig(
            powerProfile = PowerProfile.BATTERY_SAVER,
            activePlayMode = RokPlayMode.LARGE_BATTLE,
            battleTargetHz = 120
        )
        assertEquals(60, batteryConfig.currentTargetHz())

        val balancedConfig = batteryConfig.copy(powerProfile = PowerProfile.BALANCED)
        assertEquals(90, balancedConfig.currentTargetHz())

        val gamingConfig = batteryConfig.copy(powerProfile = PowerProfile.GAMING_POWER)
        assertEquals(120, gamingConfig.currentTargetHz())
    }

    @Test
    fun readinessScoreAndAdviceReflectTelemetryConditions() {
        val optimal = HardwareTelemetry(
            ramUsagePercent = 50,
            batteryTempC = 34.0f,
            thermalStatusLevel = 0,
            isPowerSaveMode = false,
            networkTypeLabel = "Wi-Fi 6",
            networkPingMs = 28
        )
        assertEquals(100, optimal.calculateReadinessScore())
        assertNull(optimal.readinessAdvice())

        val throttled = HardwareTelemetry(
            ramUsagePercent = 91,
            batteryTempC = 43.5f,
            thermalStatusLevel = 3,
            isPowerSaveMode = true,
            networkTypeLabel = "Wi-Fi 5",
            networkPingMs = 150
        )
        assertTrue(throttled.calculateReadinessScore() < 30)
        assertTrue(throttled.readinessAdvice()?.contains("Battery Saver") == true)
    }

    @Test
    fun gpuAndDiagnosticModelsHoldExpectedDefaultsAndValues() {
        val gpu = GpuHardwareInfo()
        assertFalse(gpu.eglChecked)
        assertEquals("OpenGL ES", gpu.glesVersion)

        val stability = NetworkStabilityResult(
            minPingMs = 22,
            avgPingMs = 31,
            maxPingMs = 48,
            jitterMs = 6,
            packetLossPercent = 0,
            sampleCount = 10,
            timestampMs = 1_700_000_000_000L
        )
        assertEquals(10, stability.sampleCount)
        assertEquals(0, stability.packetLossPercent)

        val junk = SafScannedFile(
            uriString = "content://downloads/temp.log",
            name = "temp.log",
            sizeBytes = 2048L,
            mimeType = "text/plain",
            category = StorageFileCategory.JUNK
        )
        val scan = SafStorageScanResult(
            folderName = "Downloads",
            totalFilesScanned = 12,
            junkFiles = listOf(junk),
            largeFiles = emptyList(),
            duplicateGroups = emptyList(),
            potentialReclaimBytes = 2048L
        )
        assertEquals(1, scan.junkFiles.size)
        assertEquals(2048L, scan.potentialReclaimBytes)
    }
}
