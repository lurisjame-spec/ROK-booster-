package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.model.BattlePreset
import com.example.model.GameSessionRecord
import com.example.model.GraphicsTier
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "game_profiles")
data class GameProfileEntity(
    @PrimaryKey val packageName: String,
    val displayName: String,
    val graphicsTierName: String = GraphicsTier.BALANCED.name,
    val preferredHz: Int = 90,
    val battlePresetName: String = BattlePreset.KVK.name,
    val isUserAdded: Boolean = false
)

@Entity(tableName = "game_sessions")
data class GameSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val packageName: String,
    val gameName: String,
    val profileLabel: String,
    val startedAtMs: Long,
    val durationMinutes: Int,
    val peakTempC: Float,
    val ramFreedMb: Long
) {
    fun toRecord(): GameSessionRecord = GameSessionRecord(
        id = id,
        packageName = packageName,
        gameName = gameName,
        profileLabel = profileLabel,
        startedAtMs = startedAtMs,
        durationMinutes = durationMinutes,
        peakTempC = peakTempC,
        ramFreedMb = ramFreedMb
    )
}

@Dao
interface GameProfileDao {
    @Query("SELECT * FROM game_profiles")
    fun observeAllProfiles(): Flow<List<GameProfileEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: GameProfileEntity)

    @Query("DELETE FROM game_profiles WHERE packageName = :packageName")
    suspend fun deleteProfile(packageName: String)
}

@Dao
interface GameSessionDao {
    @Query("SELECT * FROM game_sessions ORDER BY startedAtMs DESC LIMIT 30")
    fun observeRecentSessions(): Flow<List<GameSessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: GameSessionEntity)

    @Query("DELETE FROM game_sessions")
    suspend fun clearSessions()
}

@Database(
    entities = [GameProfileEntity::class, GameSessionEntity::class],
    version = 1,
    exportSchema = false
)
abstract class BoosterDatabase : RoomDatabase() {
    abstract fun gameProfileDao(): GameProfileDao
    abstract fun gameSessionDao(): GameSessionDao

    companion object {
        @Volatile
        private var INSTANCE: BoosterDatabase? = null

        fun getInstance(context: Context): BoosterDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    BoosterDatabase::class.java,
                    "rok_booster.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
