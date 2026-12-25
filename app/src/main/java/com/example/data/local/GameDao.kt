package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GameDao {
    @Query("SELECT * FROM player_profiles ORDER BY createdAt DESC")
    fun observeAllProfiles(): Flow<List<PlayerProfileEntity>>

    @Query("SELECT * FROM player_profiles WHERE id = :profileId LIMIT 1")
    fun observeProfile(profileId: String): Flow<PlayerProfileEntity?>

    @Query("SELECT * FROM player_profiles WHERE id = :profileId LIMIT 1")
    suspend fun getProfileById(profileId: String): PlayerProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: PlayerProfileEntity)

    @Query("SELECT * FROM stage_progress WHERE profileId = :profileId")
    fun observeStageProgress(profileId: String): Flow<List<StageProgressEntity>>

    @Query("SELECT * FROM stage_progress WHERE profileId = :profileId AND stageId = :stageId LIMIT 1")
    suspend fun getStageProgress(profileId: String, stageId: String): StageProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStageProgress(progress: StageProgressEntity)

    @Query("SELECT * FROM discoveries WHERE profileId = :profileId ORDER BY zoneNumber ASC")
    fun observeDiscoveries(profileId: String): Flow<List<DiscoveryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDiscovery(discovery: DiscoveryEntity)

    @Query("SELECT * FROM skill_metrics WHERE profileId = :profileId")
    fun observeSkills(profileId: String): Flow<List<SkillMetricEntity>>

    @Query("SELECT * FROM skill_metrics WHERE profileId = :profileId AND skillId = :skillId LIMIT 1")
    suspend fun getSkill(profileId: String, skillId: String): SkillMetricEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSkill(skill: SkillMetricEntity)

    @Query("SELECT * FROM achievements WHERE profileId = :profileId")
    fun observeAchievements(profileId: String): Flow<List<AchievementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAchievement(achievement: AchievementEntity)

    @Query("SELECT * FROM tournament_records WHERE profileId = :profileId")
    fun observeTournamentRecords(profileId: String): Flow<List<TournamentRecordEntity>>

    @Query("SELECT * FROM tournament_records WHERE profileId = :profileId AND tournamentId = :tournamentId LIMIT 1")
    suspend fun getTournamentRecord(profileId: String, tournamentId: String): TournamentRecordEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTournamentRecord(record: TournamentRecordEntity)

    @Query("DELETE FROM stage_progress WHERE profileId = :profileId")
    suspend fun clearStageProgress(profileId: String)

    @Query("DELETE FROM discoveries WHERE profileId = :profileId")
    suspend fun clearDiscoveries(profileId: String)

    @Query("DELETE FROM skill_metrics WHERE profileId = :profileId")
    suspend fun clearSkills(profileId: String)

    @Query("DELETE FROM achievements WHERE profileId = :profileId")
    suspend fun clearAchievements(profileId: String)

    @Query("DELETE FROM tournament_records WHERE profileId = :profileId")
    suspend fun clearTournaments(profileId: String)
}
