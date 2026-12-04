package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.BattlePreset
import com.example.model.GraphicsTier
import com.example.model.RokPlayMode
import com.example.model.RokProfileConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.boosterDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "rok_booster_prefs"
)

data class GlobalBoostStats(
    val gamingModeActive: Boolean = false,
    val totalBoostCount: Int = 0,
    val totalRamFreedMb: Long = 0L,
    val lastBoostTimestampMs: Long = 0L
)

class BoosterPreferencesStore(private val context: Context) {

    private object Keys {
        val GAMING_MODE_ACTIVE = booleanPreferencesKey("gaming_mode_active")
        val ACTIVE_PLAY_MODE = stringPreferencesKey("active_play_mode")
        val NORMAL_TIER = stringPreferencesKey("normal_tier")
        val NORMAL_TARGET_HZ = intPreferencesKey("normal_target_hz")
        val BATTLE_TIER = stringPreferencesKey("battle_tier")
        val BATTLE_TARGET_HZ = intPreferencesKey("battle_target_hz")
        val ACTIVE_BATTLE_PRESET = stringPreferencesKey("active_battle_preset")
        val ENABLE_DND_ON_BOOST = booleanPreferencesKey("enable_dnd_on_boost")
        val LOCK_BRIGHTNESS_ON_BOOST = booleanPreferencesKey("lock_brightness_on_boost")
        val WIFI_LOW_LATENCY_ON_BOOST = booleanPreferencesKey("wifi_low_latency_on_boost")
        val KEEP_SCREEN_AWAKE_ON_BOOST = booleanPreferencesKey("keep_screen_awake_on_boost")
        val LOCK_ROTATION_ON_BOOST = booleanPreferencesKey("lock_rotation_on_boost")
        val RESTORE_ON_EXIT = booleanPreferencesKey("restore_on_exit")
        val AUTO_GAME_MODE_ENABLED = booleanPreferencesKey("auto_game_mode_enabled")
        val TOTAL_BOOST_COUNT = intPreferencesKey("total_boost_count")
        val TOTAL_RAM_FREED_MB = longPreferencesKey("total_ram_freed_mb")
        val LAST_BOOST_TIMESTAMP_MS = longPreferencesKey("last_boost_timestamp_ms")
    }

    val rokConfigFlow: Flow<RokProfileConfig> = context.boosterDataStore.data.map { prefs ->
        RokProfileConfig(
            activePlayMode = prefs[Keys.ACTIVE_PLAY_MODE]?.let {
                runCatching { RokPlayMode.valueOf(it) }.getOrNull()
            } ?: RokPlayMode.LARGE_BATTLE,
            normalTier = prefs[Keys.NORMAL_TIER]?.let {
                runCatching { GraphicsTier.valueOf(it) }.getOrNull()
            } ?: GraphicsTier.BALANCED,
            normalTargetHz = prefs[Keys.NORMAL_TARGET_HZ] ?: 90,
            battleTier = prefs[Keys.BATTLE_TIER]?.let {
                runCatching { GraphicsTier.valueOf(it) }.getOrNull()
            } ?: GraphicsTier.HIGH,
            battleTargetHz = prefs[Keys.BATTLE_TARGET_HZ] ?: 120,
            activeBattlePreset = prefs[Keys.ACTIVE_BATTLE_PRESET]?.let {
                runCatching { BattlePreset.valueOf(it) }.getOrNull()
            } ?: BattlePreset.KVK,
            enableDndOnBoost = prefs[Keys.ENABLE_DND_ON_BOOST] ?: true,
            lockBrightnessOnBoost = prefs[Keys.LOCK_BRIGHTNESS_ON_BOOST] ?: false,
            wifiLowLatencyOnBoost = prefs[Keys.WIFI_LOW_LATENCY_ON_BOOST] ?: true,
            keepScreenAwakeOnBoost = prefs[Keys.KEEP_SCREEN_AWAKE_ON_BOOST] ?: true,
            lockRotationOnBoost = prefs[Keys.LOCK_ROTATION_ON_BOOST] ?: false,
            restoreOnExit = prefs[Keys.RESTORE_ON_EXIT] ?: true,
            autoGameModeEnabled = prefs[Keys.AUTO_GAME_MODE_ENABLED] ?: false
        )
    }

    val globalStatsFlow: Flow<GlobalBoostStats> = context.boosterDataStore.data.map { prefs ->
        GlobalBoostStats(
            gamingModeActive = prefs[Keys.GAMING_MODE_ACTIVE] ?: false,
            totalBoostCount = prefs[Keys.TOTAL_BOOST_COUNT] ?: 0,
            totalRamFreedMb = prefs[Keys.TOTAL_RAM_FREED_MB] ?: 0L,
            lastBoostTimestampMs = prefs[Keys.LAST_BOOST_TIMESTAMP_MS] ?: 0L
        )
    }

    suspend fun updateRokConfig(transform: (RokProfileConfig) -> RokProfileConfig) {
        context.boosterDataStore.edit { prefs ->
            val current = RokProfileConfig(
                activePlayMode = prefs[Keys.ACTIVE_PLAY_MODE]?.let {
                    runCatching { RokPlayMode.valueOf(it) }.getOrNull()
                } ?: RokPlayMode.LARGE_BATTLE,
                normalTier = prefs[Keys.NORMAL_TIER]?.let {
                    runCatching { GraphicsTier.valueOf(it) }.getOrNull()
                } ?: GraphicsTier.BALANCED,
                normalTargetHz = prefs[Keys.NORMAL_TARGET_HZ] ?: 90,
                battleTier = prefs[Keys.BATTLE_TIER]?.let {
                    runCatching { GraphicsTier.valueOf(it) }.getOrNull()
                } ?: GraphicsTier.HIGH,
                battleTargetHz = prefs[Keys.BATTLE_TARGET_HZ] ?: 120,
                activeBattlePreset = prefs[Keys.ACTIVE_BATTLE_PRESET]?.let {
                    runCatching { BattlePreset.valueOf(it) }.getOrNull()
                } ?: BattlePreset.KVK,
                enableDndOnBoost = prefs[Keys.ENABLE_DND_ON_BOOST] ?: true,
                lockBrightnessOnBoost = prefs[Keys.LOCK_BRIGHTNESS_ON_BOOST] ?: false,
                wifiLowLatencyOnBoost = prefs[Keys.WIFI_LOW_LATENCY_ON_BOOST] ?: true,
                keepScreenAwakeOnBoost = prefs[Keys.KEEP_SCREEN_AWAKE_ON_BOOST] ?: true,
                lockRotationOnBoost = prefs[Keys.LOCK_ROTATION_ON_BOOST] ?: false,
                restoreOnExit = prefs[Keys.RESTORE_ON_EXIT] ?: true,
                autoGameModeEnabled = prefs[Keys.AUTO_GAME_MODE_ENABLED] ?: false
            )
            val updated = transform(current)
            prefs[Keys.ACTIVE_PLAY_MODE] = updated.activePlayMode.name
            prefs[Keys.NORMAL_TIER] = updated.normalTier.name
            prefs[Keys.NORMAL_TARGET_HZ] = updated.normalTargetHz
            prefs[Keys.BATTLE_TIER] = updated.battleTier.name
            prefs[Keys.BATTLE_TARGET_HZ] = updated.battleTargetHz
            prefs[Keys.ACTIVE_BATTLE_PRESET] = updated.activeBattlePreset.name
            prefs[Keys.ENABLE_DND_ON_BOOST] = updated.enableDndOnBoost
            prefs[Keys.LOCK_BRIGHTNESS_ON_BOOST] = updated.lockBrightnessOnBoost
            prefs[Keys.WIFI_LOW_LATENCY_ON_BOOST] = updated.wifiLowLatencyOnBoost
            prefs[Keys.KEEP_SCREEN_AWAKE_ON_BOOST] = updated.keepScreenAwakeOnBoost
            prefs[Keys.LOCK_ROTATION_ON_BOOST] = updated.lockRotationOnBoost
            prefs[Keys.RESTORE_ON_EXIT] = updated.restoreOnExit
            prefs[Keys.AUTO_GAME_MODE_ENABLED] = updated.autoGameModeEnabled
        }
    }

    suspend fun setGamingModeActive(active: Boolean) {
        context.boosterDataStore.edit { prefs ->
            prefs[Keys.GAMING_MODE_ACTIVE] = active
        }
    }

    suspend fun recordBoost(ramFreedMb: Long, timestampMs: Long) {
        context.boosterDataStore.edit { prefs ->
            prefs[Keys.GAMING_MODE_ACTIVE] = true
            prefs[Keys.TOTAL_BOOST_COUNT] = (prefs[Keys.TOTAL_BOOST_COUNT] ?: 0) + 1
            prefs[Keys.TOTAL_RAM_FREED_MB] = (prefs[Keys.TOTAL_RAM_FREED_MB] ?: 0L) + ramFreedMb
            prefs[Keys.LAST_BOOST_TIMESTAMP_MS] = timestampMs
        }
    }
}
