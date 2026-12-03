package com.example.data

import com.example.model.BattlePreset
import com.example.model.GameSessionRecord
import com.example.model.GraphicsTier
import com.example.model.RokProfileConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class BoosterRepository(
    private val database: BoosterDatabase,
    private val prefsStore: BoosterPreferencesStore
) {
    private val profileDao = database.gameProfileDao()
    private val sessionDao = database.gameSessionDao()

    val rokConfigFlow: Flow<RokProfileConfig> = prefsStore.rokConfigFlow
    val globalStatsFlow: Flow<GlobalBoostStats> = prefsStore.globalStatsFlow
    val customProfilesFlow: Flow<List<GameProfileEntity>> = profileDao.observeAllProfiles()
    val recentSessionsFlow: Flow<List<GameSessionRecord>> =
        sessionDao.observeRecentSessions().map { list -> list.map { it.toRecord() } }

    suspend fun updateRokConfig(transform: (RokProfileConfig) -> RokProfileConfig) =
        prefsStore.updateRokConfig(transform)

    suspend fun setGamingModeActive(active: Boolean) =
        prefsStore.setGamingModeActive(active)

    suspend fun recordBoost(ramFreedMb: Long, timestampMs: Long) =
        prefsStore.recordBoost(ramFreedMb, timestampMs)

    suspend fun saveGameProfile(
        packageName: String,
        displayName: String,
        tier: GraphicsTier,
        preferredHz: Int,
        battlePreset: BattlePreset,
        isUserAdded: Boolean
    ) {
        profileDao.upsertProfile(
            GameProfileEntity(
                packageName = packageName,
                displayName = displayName,
                graphicsTierName = tier.name,
                preferredHz = preferredHz,
                battlePresetName = battlePreset.name,
                isUserAdded = isUserAdded
            )
        )
    }

    suspend fun removeGameProfile(packageName: String) {
        profileDao.deleteProfile(packageName)
    }

    suspend fun logSession(session: GameSessionEntity) {
        sessionDao.insertSession(session)
    }

    suspend fun clearSessions() {
        sessionDao.clearSessions()
    }
}
