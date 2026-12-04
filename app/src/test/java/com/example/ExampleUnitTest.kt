package com.example

import com.example.model.BattlePreset
import com.example.model.GraphicsTier
import com.example.model.HardwareTelemetry
import com.example.model.RokPlayMode
import com.example.model.RokProfileConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun rokProfileSwitchesBetweenNormalAndLargeBattle() {
        val config = RokProfileConfig(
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
}
