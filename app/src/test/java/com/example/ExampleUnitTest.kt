package com.example

import com.example.model.BattlePreset
import com.example.model.GraphicsTier
import com.example.model.RokPlayMode
import com.example.model.RokProfileConfig
import org.junit.Assert.assertEquals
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
}
