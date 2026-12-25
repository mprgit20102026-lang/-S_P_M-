package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "player_profiles")
data class PlayerProfileEntity(
    @PrimaryKey val id: String,
    val displayName: String,
    val handle: String,
    val ageGroupId: String,
    val isGuest: Boolean,
    val totalScore: Int = 0,
    val calmDays: Int = 1,
    val lastActiveEpochDay: Long = 0L,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "stage_progress", primaryKeys = ["profileId", "stageId"])
data class StageProgressEntity(
    val profileId: String,
    val stageId: String,
    val zoneNumber: Int,
    val completed: Boolean = false,
    val bestStars: Int = 0,
    val bestScore: Int = 0,
    val attemptsCount: Int = 0,
    val lastPlayedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "discoveries", primaryKeys = ["profileId", "zoneNumber"])
data class DiscoveryEntity(
    val profileId: String,
    val zoneNumber: Int,
    val unlocked: Boolean = false,
    val insightNote: String = "",
    val discoveredAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "skill_metrics", primaryKeys = ["profileId", "skillId"])
data class SkillMetricEntity(
    val profileId: String,
    val skillId: String,
    val correctCount: Int = 0,
    val errorCount: Int = 0,
    val hintsUsed: Int = 0,
    val masteryScore: Float = 0.5f, // 0.1f..1.0f adaptive proficiency
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "achievements", primaryKeys = ["profileId", "achievementId"])
data class AchievementEntity(
    val profileId: String,
    val achievementId: String,
    val unlocked: Boolean = false,
    val unlockedAt: Long = 0L
)

@Entity(tableName = "tournament_records", primaryKeys = ["profileId", "tournamentId"])
data class TournamentRecordEntity(
    val profileId: String,
    val tournamentId: String,
    val bestScore: Int = 0,
    val completions: Int = 0,
    val lastPlayedAt: Long = System.currentTimeMillis()
)
