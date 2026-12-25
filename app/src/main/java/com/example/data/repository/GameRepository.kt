package com.example.data.repository

import com.example.core.i18n.AppLanguage
import com.example.data.local.AchievementEntity
import com.example.data.local.DiscoveryEntity
import com.example.data.local.GameDao
import com.example.data.local.PlayerProfileEntity
import com.example.data.local.SettingsDataStore
import com.example.data.local.SkillMetricEntity
import com.example.data.local.StageProgressEntity
import com.example.data.local.TournamentRecordEntity
import com.example.domain.model.AgeGroup
import com.example.domain.model.GameSettings
import com.example.domain.model.SkillDomain
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class GameRepository(
    private val dao: GameDao,
    private val settingsDataStore: SettingsDataStore
) {
    val settingsFlow: Flow<GameSettings> = settingsDataStore.settingsFlow
    val allProfilesFlow: Flow<List<PlayerProfileEntity>> = dao.observeAllProfiles()

    fun observeProfile(profileId: String): Flow<PlayerProfileEntity?> = dao.observeProfile(profileId)
    fun observeStageProgress(profileId: String): Flow<List<StageProgressEntity>> = dao.observeStageProgress(profileId)
    fun observeDiscoveries(profileId: String): Flow<List<DiscoveryEntity>> = dao.observeDiscoveries(profileId)
    fun observeSkills(profileId: String): Flow<List<SkillMetricEntity>> = dao.observeSkills(profileId)
    fun observeAchievements(profileId: String): Flow<List<AchievementEntity>> = dao.observeAchievements(profileId)
    fun observeTournamentRecords(profileId: String): Flow<List<TournamentRecordEntity>> = dao.observeTournamentRecords(profileId)

    suspend fun createOrSignInProfile(
        displayName: String,
        handle: String,
        ageGroup: AgeGroup,
        isGuest: Boolean
    ): PlayerProfileEntity {
        val today = System.currentTimeMillis() / 86_400_000L
        val profile = PlayerProfileEntity(
            id = if (isGuest) "guest_${UUID.randomUUID().toString().take(8)}" else "user_${handle.ifBlank { displayName }.lowercase().replace(" ", "_").take(16)}_${UUID.randomUUID().toString().take(6)}",
            displayName = displayName.trim().ifBlank { "Mind Seeker" },
            handle = handle.trim().ifBlank { "local" },
            ageGroupId = ageGroup.id,
            isGuest = isGuest,
            totalScore = 0,
            calmDays = 1,
            lastActiveEpochDay = today
        )
        dao.upsertProfile(profile)
        SkillDomain.entries.forEach { domain ->
            dao.upsertSkill(
                SkillMetricEntity(
                    profileId = profile.id,
                    skillId = domain.id,
                    masteryScore = 0.45f
                )
            )
        }
        settingsDataStore.setActiveProfileId(profile.id)
        return profile
    }

    suspend fun selectExistingProfile(profileId: String) {
        val profile = dao.getProfileById(profileId) ?: return
        val today = System.currentTimeMillis() / 86_400_000L
        val updatedDays = if (profile.lastActiveEpochDay == today - 1L) profile.calmDays + 1 else profile.calmDays.coerceAtLeast(1)
        dao.upsertProfile(profile.copy(calmDays = updatedDays, lastActiveEpochDay = today))
        settingsDataStore.setActiveProfileId(profileId)
    }

    suspend fun updateProfileName(profileId: String, newName: String) {
        val profile = dao.getProfileById(profileId) ?: return
        dao.upsertProfile(profile.copy(displayName = newName.trim().ifBlank { profile.displayName }))
    }

    suspend fun updateProfileAgeGroup(profileId: String, ageGroup: AgeGroup) {
        val profile = dao.getProfileById(profileId) ?: return
        dao.upsertProfile(profile.copy(ageGroupId = ageGroup.id))
    }

    suspend fun recordStageOutcome(
        profileId: String,
        stageId: String,
        zoneNumber: Int,
        skill: SkillDomain,
        passed: Boolean,
        stars: Int,
        scoreEarned: Int,
        wrongAttempts: Int,
        hintsUsed: Int,
        lawNote: String,
        unlockDiscovery: Boolean
    ) {
        val existing = dao.getStageProgress(profileId, stageId)
        val newAttempts = (existing?.attemptsCount ?: 0) + 1
        dao.upsertStageProgress(
            StageProgressEntity(
                profileId = profileId,
                stageId = stageId,
                zoneNumber = zoneNumber,
                completed = passed || (existing?.completed == true),
                bestStars = maxOf(existing?.bestStars ?: 0, stars),
                bestScore = maxOf(existing?.bestScore ?: 0, scoreEarned),
                attemptsCount = newAttempts,
                lastPlayedAt = System.currentTimeMillis()
            )
        )

        if (scoreEarned > 0) {
            dao.getProfileById(profileId)?.let { profile ->
                dao.upsertProfile(profile.copy(totalScore = profile.totalScore + scoreEarned))
            }
        }

        if (passed && unlockDiscovery) {
            dao.upsertDiscovery(
                DiscoveryEntity(
                    profileId = profileId,
                    zoneNumber = zoneNumber,
                    unlocked = true,
                    insightNote = lawNote,
                    discoveredAt = System.currentTimeMillis()
                )
            )
        }

        // Update adaptive cognitive skill metric
        val currentSkill = dao.getSkill(profileId, skill.id) ?: SkillMetricEntity(profileId, skill.id)
        val delta = when {
            passed && wrongAttempts == 0 && hintsUsed == 0 -> 0.12f
            passed && wrongAttempts <= 1 -> 0.06f
            passed -> 0.02f
            else -> -0.04f
        }
        val nextMastery = (currentSkill.masteryScore + delta).coerceIn(0.15f, 1.0f)
        dao.upsertSkill(
            currentSkill.copy(
                correctCount = currentSkill.correctCount + if (passed) 1 else 0,
                errorCount = currentSkill.errorCount + wrongAttempts,
                hintsUsed = currentSkill.hintsUsed + hintsUsed,
                masteryScore = nextMastery,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun unlockAchievement(profileId: String, achievementId: String) {
        dao.upsertAchievement(
            AchievementEntity(
                profileId = profileId,
                achievementId = achievementId,
                unlocked = true,
                unlockedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun recordTournamentResult(profileId: String, tournamentId: String, score: Int) {
        val existing = dao.getTournamentRecord(profileId, tournamentId)
        dao.upsertTournamentRecord(
            TournamentRecordEntity(
                profileId = profileId,
                tournamentId = tournamentId,
                bestScore = maxOf(existing?.bestScore ?: 0, score),
                completions = (existing?.completions ?: 0) + 1,
                lastPlayedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun resetProfileProgress(profileId: String) {
        dao.clearStageProgress(profileId)
        dao.clearDiscoveries(profileId)
        dao.clearSkills(profileId)
        dao.clearAchievements(profileId)
        dao.clearTournaments(profileId)
        dao.getProfileById(profileId)?.let {
            dao.upsertProfile(it.copy(totalScore = 0, calmDays = 1))
        }
        SkillDomain.entries.forEach { domain ->
            dao.upsertSkill(SkillMetricEntity(profileId = profileId, skillId = domain.id, masteryScore = 0.45f))
        }
    }

    suspend fun setLanguage(language: AppLanguage) = settingsDataStore.setLanguage(language)
    suspend fun setSoundEnabled(enabled: Boolean) = settingsDataStore.setSoundEnabled(enabled)
    suspend fun setHapticsEnabled(enabled: Boolean) = settingsDataStore.setHapticsEnabled(enabled)
    suspend fun setHighContrast(enabled: Boolean) = settingsDataStore.setHighContrast(enabled)
    suspend fun setLargeText(enabled: Boolean) = settingsDataStore.setLargeText(enabled)
    suspend fun setMindfulReminder(enabled: Boolean) = settingsDataStore.setMindfulReminder(enabled)
    suspend fun clearActiveProfile() = settingsDataStore.setActiveProfileId("")
}
