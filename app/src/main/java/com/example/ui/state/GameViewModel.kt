package com.example.ui.state

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.audio.SoundEngine
import com.example.core.i18n.AppLanguage
import com.example.core.i18n.BiText
import com.example.core.i18n.Strings
import com.example.data.local.AchievementEntity
import com.example.data.local.AppDatabase
import com.example.data.local.DiscoveryEntity
import com.example.data.local.PlayerProfileEntity
import com.example.data.local.SettingsDataStore
import com.example.data.local.SkillMetricEntity
import com.example.data.local.StageProgressEntity
import com.example.data.local.TournamentRecordEntity
import com.example.data.repository.GameRepository
import com.example.domain.catalog.WorldCatalog
import com.example.domain.engine.AdaptiveRuleEngine
import com.example.domain.engine.PuzzleVerifier
import com.example.domain.model.AgeGroup
import com.example.domain.model.AppScreen
import com.example.domain.model.GameSettings
import com.example.domain.model.PuzzleInstance
import com.example.domain.model.PuzzleMechanic
import com.example.domain.model.StageDefinition
import com.example.domain.model.StageResultSummary
import com.example.domain.model.TournamentBracket
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ActiveGameplayState(
    val puzzle: PuzzleInstance,
    val stage: StageDefinition,
    val selectedOptionId: String? = null,
    val selectedCells: Set<Int> = emptySet(),
    val selectedNodeIndices: Set<Int> = emptySet(),
    val ruleShiftPhase: Int = 1, // 1 or 2
    val memoryShowing: Boolean = true,
    val attemptsLeft: Int = 3,
    val maxAttempts: Int = 3,
    val wrongAttempts: Int = 0,
    val hintsUsed: Int = 0,
    val showHint: Boolean = false,
    val feedbackText: BiText? = null,
    val isFeedbackPositive: Boolean = false,
    val isTournamentRound: Boolean = false,
    val isCompleted: Boolean = false
)

data class ActiveTournamentState(
    val bracket: TournamentBracket,
    val currentRoundIndex: Int = 0,
    val cumulativeScore: Int = 0,
    val finished: Boolean = false
)

data class DuelState(
    val isActive: Boolean = false,
    val isFinished: Boolean = false,
    val playerOneName: String = "Player 1",
    val playerTwoName: String = "Player 2",
    val totalRounds: Int = 5,
    val currentRound: Int = 1,
    val activePlayerIndex: Int = 0, // 0 or 1
    val playerOneScore: Int = 0,
    val playerTwoScore: Int = 0,
    val currentPuzzle: PuzzleInstance? = null,
    val selectedOptionId: String? = null,
    val selectedNodeIndices: Set<Int> = emptySet(),
    val lastFeedback: BiText? = null
)

data class MainUiState(
    val currentScreen: AppScreen = AppScreen.SPLASH,
    val backStack: List<AppScreen> = emptyList(),
    val settings: GameSettings = GameSettings(),
    val allProfiles: List<PlayerProfileEntity> = emptyList(),
    val activeProfile: PlayerProfileEntity? = null,
    val stageProgress: List<StageProgressEntity> = emptyList(),
    val discoveries: List<DiscoveryEntity> = emptyList(),
    val skills: List<SkillMetricEntity> = emptyList(),
    val achievements: List<AchievementEntity> = emptyList(),
    val tournamentRecords: List<TournamentRecordEntity> = emptyList(),
    val pendingAuthName: String = "",
    val pendingAuthHandle: String = "",
    val pendingIsGuest: Boolean = false,
    val selectedZoneNumber: Int = 1,
    val gameplay: ActiveGameplayState? = null,
    val lastResult: StageResultSummary? = null,
    val activeTournament: ActiveTournamentState? = null,
    val duel: DuelState = DuelState(),
    val codexQuery: String = "",
    val codexFilter: String = "ALL", // ALL, UNLOCKED, LOCKED
    val sessionMinutesElapsed: Int = 0,
    val showBreakBanner: Boolean = false
) {
    val activeAgeGroup: AgeGroup
        get() = AgeGroup.fromId(activeProfile?.ageGroupId ?: AgeGroup.ADULTS.id)

    val completedMainStagesCount: Int
        get() = stageProgress.count { it.completed && !it.stageId.endsWith("_adaptive") }

    val totalStars: Int
        get() = stageProgress.sumOf { it.bestStars }

    val unlockedLawsCount: Int
        get() = discoveries.count { it.unlocked }

    fun isZoneUnlocked(zoneNumber: Int): Boolean {
        if (zoneNumber <= 1) return true
        return stageProgress.any { it.zoneNumber == zoneNumber - 1 && it.completed }
    }

    fun recommendedNextStage(): StageDefinition {
        val main = WorldCatalog.stages.filter { !it.isAdaptive }
        val completedIds = stageProgress.filter { it.completed }.map { it.stageId }.toSet()
        return main.firstOrNull { it.stageId !in completedIds && isZoneUnlocked(it.zoneNumber) }
            ?: main.first()
    }
}

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application)
    private val settingsStore = SettingsDataStore(application)
    private val repository = GameRepository(db.gameDao(), settingsStore)
    val soundEngine = SoundEngine()

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.settingsFlow.collectLatest { settings ->
                soundEngine.enabled = settings.soundEnabled
                _uiState.update { it.copy(settings = settings) }
                if (settings.activeProfileId.isNotBlank()) {
                    observeProfileData(settings.activeProfileId)
                } else {
                    _uiState.update {
                        it.copy(
                            activeProfile = null,
                            stageProgress = emptyList(),
                            discoveries = emptyList(),
                            skills = emptyList(),
                            achievements = emptyList(),
                            tournamentRecords = emptyList()
                        )
                    }
                }
            }
        }

        viewModelScope.launch {
            repository.allProfilesFlow.collectLatest { profiles ->
                _uiState.update { it.copy(allProfiles = profiles) }
            }
        }

        // Gentle non-addictive mindful break timer
        viewModelScope.launch {
            var minutes = 0
            while (true) {
                delay(60_000L)
                minutes++
                _uiState.update { state ->
                    state.copy(
                        sessionMinutesElapsed = minutes,
                        showBreakBanner = state.settings.mindfulReminderEnabled && minutes > 0 && minutes % 20 == 0
                    )
                }
            }
        }
    }

    private var profileJob: kotlinx.coroutines.Job? = null
    private fun observeProfileData(profileId: String) {
        profileJob?.cancel()
        profileJob = viewModelScope.launch {
            combine(
                repository.observeProfile(profileId),
                repository.observeStageProgress(profileId),
                repository.observeDiscoveries(profileId),
                repository.observeSkills(profileId),
                repository.observeAchievements(profileId)
            ) { profile, progress, discoveries, skills, achievements ->
                ProfileBundle(profile, progress, discoveries, skills, achievements)
            }.combine(repository.observeTournamentRecords(profileId)) { bundle, tournaments ->
                bundle to tournaments
            }.collectLatest { (bundle, tournaments) ->
                _uiState.update {
                    it.copy(
                        activeProfile = bundle.profile,
                        stageProgress = bundle.progress,
                        discoveries = bundle.discoveries,
                        skills = bundle.skills,
                        achievements = bundle.achievements,
                        tournamentRecords = tournaments
                    )
                }
                checkAndUnlockAchievements(profileId, bundle.profile, bundle.progress, bundle.discoveries, tournaments)
            }
        }
    }

    private suspend fun checkAndUnlockAchievements(
        profileId: String,
        profile: PlayerProfileEntity?,
        progress: List<StageProgressEntity>,
        discoveries: List<DiscoveryEntity>,
        tournaments: List<TournamentRecordEntity>
    ) {
        if (profile == null) return
        val existingIds = _uiState.value.achievements.filter { it.unlocked }.map { it.achievementId }.toSet()
        val mainCompleted = progress.count { it.completed && !it.stageId.endsWith("_adaptive") }
        val laws = discoveries.count { it.unlocked }
        val stars = progress.sumOf { it.bestStars }
        val tourneyCount = tournaments.sumOf { it.completions }

        WorldCatalog.achievements.forEach { def ->
            if (def.id in existingIds) return@forEach
            val met = when (def.category) {
                "stages" -> mainCompleted >= def.targetCount
                "laws" -> laws >= def.targetCount
                "stars" -> stars >= def.targetCount
                "score" -> profile.totalScore >= def.targetCount
                "tournament" -> tourneyCount >= def.targetCount
                else -> false
            }
            if (met) {
                repository.unlockAchievement(profileId, def.id)
            }
        }
    }

    // Navigation helpers
    fun navigateTo(screen: AppScreen, pushToBackStack: Boolean = true) {
        soundEngine.playTap()
        _uiState.update { state ->
            if (state.currentScreen == screen) return@update state
            val stack = if (pushToBackStack && state.currentScreen !in setOf(AppScreen.SPLASH, AppScreen.AUTH)) {
                state.backStack + state.currentScreen
            } else state.backStack
            state.copy(currentScreen = screen, backStack = stack)
        }
    }

    fun navigateTopTab(screen: AppScreen) {
        soundEngine.playTap()
        _uiState.update { it.copy(currentScreen = screen, backStack = emptyList()) }
    }

    fun navigateBack() {
        soundEngine.playTap()
        _uiState.update { state ->
            val prev = state.backStack.lastOrNull()
            if (prev != null) {
                state.copy(currentScreen = prev, backStack = state.backStack.dropLast(1))
            } else {
                when (state.currentScreen) {
                    AppScreen.HOME, AppScreen.SPLASH, AppScreen.AUTH -> state
                    else -> state.copy(currentScreen = AppScreen.HOME, backStack = emptyList())
                }
            }
        }
    }

    fun onSplashEnter() {
        val hasProfile = _uiState.value.activeProfile != null
        navigateTo(if (hasProfile) AppScreen.HOME else AppScreen.AUTH, pushToBackStack = false)
    }

    // Auth & Profile flows
    fun startAuthWithName(name: String, handle: String, isGuest: Boolean) {
        soundEngine.playTap()
        _uiState.update {
            it.copy(
                pendingAuthName = name.trim().ifBlank { Strings.guestName.get(it.settings.language) },
                pendingAuthHandle = handle.trim(),
                pendingIsGuest = isGuest
            )
        }
        navigateTo(AppScreen.AGE_SELECT, pushToBackStack = true)
    }

    fun signInExistingProfile(profileId: String) {
        soundEngine.playSuccess()
        viewModelScope.launch {
            repository.selectExistingProfile(profileId)
            _uiState.update { it.copy(currentScreen = AppScreen.HOME, backStack = emptyList()) }
        }
    }

    fun confirmAgeGroup(ageGroup: AgeGroup) {
        soundEngine.playDiscovery()
        val state = _uiState.value
        val existing = state.activeProfile
        viewModelScope.launch {
            if (existing != null && state.backStack.contains(AppScreen.PROFILE)) {
                repository.updateProfileAgeGroup(existing.id, ageGroup)
                _uiState.update { it.copy(currentScreen = AppScreen.PROFILE, backStack = emptyList()) }
            } else {
                repository.createOrSignInProfile(
                    displayName = state.pendingAuthName.ifBlank { Strings.guestName.get(state.settings.language) },
                    handle = state.pendingAuthHandle,
                    ageGroup = ageGroup,
                    isGuest = state.pendingIsGuest
                )
                _uiState.update { it.copy(currentScreen = AppScreen.HOME, backStack = emptyList()) }
            }
        }
    }

    fun updateProfileName(newName: String) {
        val id = _uiState.value.activeProfile?.id ?: return
        viewModelScope.launch { repository.updateProfileName(id, newName) }
    }

    fun signOutToAuth() {
        soundEngine.playTap()
        viewModelScope.launch {
            repository.clearActiveProfile()
            _uiState.update { it.copy(currentScreen = AppScreen.AUTH, backStack = emptyList()) }
        }
    }

    fun openZone(zoneNumber: Int) {
        if (!_uiState.value.isZoneUnlocked(zoneNumber)) {
            soundEngine.playError()
            return
        }
        _uiState.update { it.copy(selectedZoneNumber = zoneNumber) }
        navigateTo(AppScreen.ZONE_STAGES)
    }

    fun dismissBreakBanner() {
        _uiState.update { it.copy(showBreakBanner = false) }
    }

    // Gameplay flow
    fun startStage(stage: StageDefinition, isTournamentRound: Boolean = false, seedOffset: Long = 0L) {
        val state = _uiState.value
        val ageGroup = state.activeAgeGroup
        val puzzle = AdaptiveRuleEngine.generatePuzzleForStage(
            stage = stage,
            ageGroup = ageGroup,
            skillMetrics = state.skills,
            seed = stage.stageId.hashCode().toLong() + seedOffset
        )
        val initialCells = if (puzzle.mechanic == PuzzleMechanic.PATH_SWITCH_GRID) {
            setOf(puzzle.startCell, puzzle.endCell)
        } else {
            emptySet()
        }
        _uiState.update {
            it.copy(
                selectedZoneNumber = stage.zoneNumber,
                gameplay = ActiveGameplayState(
                    puzzle = puzzle,
                    stage = stage,
                    selectedCells = initialCells,
                    memoryShowing = puzzle.mechanic == PuzzleMechanic.MEMORY_CONSTELLATION,
                    attemptsLeft = ageGroup.baseAttempts,
                    maxAttempts = ageGroup.baseAttempts,
                    isTournamentRound = isTournamentRound
                ),
                currentScreen = AppScreen.GAMEPLAY,
                backStack = it.backStack + it.currentScreen
            )
        }

        if (puzzle.mechanic == PuzzleMechanic.MEMORY_CONSTELLATION) {
            scheduleMemoryHide(puzzle.previewDurationMs)
        }
    }

    fun replayMemoryFlash() {
        val gp = _uiState.value.gameplay ?: return
        if (gp.puzzle.mechanic != PuzzleMechanic.MEMORY_CONSTELLATION) return
        soundEngine.playHint()
        _uiState.update { state ->
            val current = state.gameplay ?: return@update state
            state.copy(gameplay = current.copy(memoryShowing = true, hintsUsed = current.hintsUsed + 1))
        }
        scheduleMemoryHide(gp.puzzle.previewDurationMs)
    }

    private fun scheduleMemoryHide(durationMs: Long) {
        viewModelScope.launch {
            delay(durationMs)
            _uiState.update { state ->
                val gp = state.gameplay ?: return@update state
                if (gp.puzzle.mechanic == PuzzleMechanic.MEMORY_CONSTELLATION && gp.memoryShowing) {
                    state.copy(gameplay = gp.copy(memoryShowing = false))
                } else state
            }
        }
    }

    fun selectChoiceOption(optionId: String) {
        soundEngine.playTap()
        _uiState.update { state ->
            val gp = state.gameplay ?: return@update state
            state.copy(gameplay = gp.copy(selectedOptionId = optionId, feedbackText = null))
        }
    }

    fun toggleMultiNode(index: Int) {
        soundEngine.playToggle(active = true)
        _uiState.update { state ->
            val gp = state.gameplay ?: return@update state
            val next = if (index in gp.selectedNodeIndices) gp.selectedNodeIndices - index else gp.selectedNodeIndices + index
            state.copy(gameplay = gp.copy(selectedNodeIndices = next, feedbackText = null))
        }
    }

    fun toggleGridCell(index: Int) {
        val gp = _uiState.value.gameplay ?: return
        if (gp.puzzle.mechanic == PuzzleMechanic.MEMORY_CONSTELLATION && gp.memoryShowing) return
        if (gp.puzzle.mechanic == PuzzleMechanic.MIRROR_MATRIX && index in gp.puzzle.seedCells) return
        if (gp.puzzle.mechanic == PuzzleMechanic.PATH_SWITCH_GRID &&
            (index in gp.puzzle.blockedCells || index == gp.puzzle.startCell || index == gp.puzzle.endCell)
        ) return

        val willActivate = index !in gp.selectedCells
        soundEngine.playToggle(willActivate)
        _uiState.update { state ->
            val current = state.gameplay ?: return@update state
            val next = if (willActivate) current.selectedCells + index else current.selectedCells - index
            state.copy(gameplay = current.copy(selectedCells = next, feedbackText = null))
        }
    }

    fun clearGameplaySelection() {
        soundEngine.playTap()
        _uiState.update { state ->
            val gp = state.gameplay ?: return@update state
            val resetCells = if (gp.puzzle.mechanic == PuzzleMechanic.PATH_SWITCH_GRID) {
                setOf(gp.puzzle.startCell, gp.puzzle.endCell)
            } else emptySet()
            state.copy(
                gameplay = gp.copy(
                    selectedOptionId = null,
                    selectedCells = resetCells,
                    selectedNodeIndices = emptySet(),
                    feedbackText = null
                )
            )
        }
    }

    fun requestHint() {
        soundEngine.playHint()
        _uiState.update { state ->
            val gp = state.gameplay ?: return@update state
            val nextHints = if (gp.showHint) gp.hintsUsed else gp.hintsUsed + 1
            state.copy(gameplay = gp.copy(showHint = true, hintsUsed = nextHints))
        }
    }

    fun submitGameplayProof() {
        val state = _uiState.value
        val gp = state.gameplay ?: return
        val p = gp.puzzle

        val isCorrect = when (p.mechanic) {
            PuzzleMechanic.CHOICE_RULE -> gp.selectedOptionId != null && gp.selectedOptionId in p.correctOptionIds
            PuzzleMechanic.RULE_SHIFT_CHOICE -> {
                if (gp.ruleShiftPhase == 1) {
                    gp.selectedOptionId != null && gp.selectedOptionId in p.correctOptionIds
                } else {
                    gp.selectedOptionId != null && gp.selectedOptionId in p.phaseTwoCorrectOptionIds
                }
            }
            PuzzleMechanic.MULTI_SUM_NODES -> PuzzleVerifier.isMultiSumSelectionValid(p, gp.selectedNodeIndices)
            PuzzleMechanic.MIRROR_MATRIX -> gp.selectedCells == p.targetCells
            PuzzleMechanic.MEMORY_CONSTELLATION -> gp.selectedCells == p.targetCells
            PuzzleMechanic.PATH_SWITCH_GRID -> PuzzleVerifier.isConnected(
                start = p.startCell,
                end = p.endCell,
                activeCells = gp.selectedCells,
                rows = p.gridRows,
                cols = p.gridCols
            )
        }

        if (isCorrect && p.mechanic == PuzzleMechanic.RULE_SHIFT_CHOICE && gp.ruleShiftPhase == 1) {
            soundEngine.playDiscovery()
            _uiState.update { curr ->
                val c = curr.gameplay ?: return@update curr
                curr.copy(
                    gameplay = c.copy(
                        ruleShiftPhase = 2,
                        selectedOptionId = null,
                        feedbackText = Strings.ruleShiftBanner,
                        isFeedbackPositive = true
                    )
                )
            }
            return
        }

        if (isCorrect) {
            soundEngine.playDiscovery()
            completeGameplayStage(gp, passed = true)
        } else {
            soundEngine.playError()
            val newWrong = gp.wrongAttempts + 1
            val newAttemptsLeft = (gp.attemptsLeft - 1).coerceAtLeast(0)
            if (newAttemptsLeft <= 0) {
                completeGameplayStage(gp.copy(wrongAttempts = newWrong, attemptsLeft = 0), passed = false)
            } else {
                _uiState.update { curr ->
                    val c = curr.gameplay ?: return@update curr
                    curr.copy(
                        gameplay = c.copy(
                            wrongAttempts = newWrong,
                            attemptsLeft = newAttemptsLeft,
                            feedbackText = Strings.wrongFeedback,
                            isFeedbackPositive = false
                        )
                    )
                }
            }
        }
    }

    private fun completeGameplayStage(gp: ActiveGameplayState, passed: Boolean) {
        val state = _uiState.value
        val p = gp.puzzle
        val stars = when {
            !passed -> 0
            gp.wrongAttempts == 0 && gp.hintsUsed == 0 -> 3
            gp.wrongAttempts <= 1 -> 2
            else -> 1
        }
        val baseScore = 80 + p.difficultyLevel * 35
        val scoreEarned = if (passed) {
            (baseScore - gp.wrongAttempts * 15 - gp.hintsUsed * 10).coerceAtLeast(40)
        } else {
            15 // participation insight for effort
        }
        val totalChecks = (gp.wrongAttempts + if (passed) 1 else 0).coerceAtLeast(1)
        val accuracy = if (passed) ((100f / totalChecks).toInt()).coerceIn(25, 100) else 20

        val adaptiveFeedback = AdaptiveRuleEngine.buildAdaptiveInsight(
            passed = passed,
            skill = p.skill,
            wrongAttempts = gp.wrongAttempts,
            hintsUsed = gp.hintsUsed,
            difficulty = p.difficultyLevel
        )

        val zone = WorldCatalog.zoneByNumber(p.zoneNumber)
        val unlockDiscovery = passed && (gp.stage.stageIndex == 3 || state.discoveries.none { it.zoneNumber == p.zoneNumber && it.unlocked })
        val nextStageId = if (!gp.stage.isAdaptive && !gp.isTournamentRound) WorldCatalog.nextMainStageId(gp.stage.stageId) else null

        val profileId = state.activeProfile?.id
        if (profileId != null) {
            viewModelScope.launch {
                if (!gp.isTournamentRound) {
                    repository.recordStageOutcome(
                        profileId = profileId,
                        stageId = gp.stage.stageId,
                        zoneNumber = gp.stage.zoneNumber,
                        skill = p.skill,
                        passed = passed,
                        stars = stars,
                        scoreEarned = scoreEarned,
                        wrongAttempts = gp.wrongAttempts,
                        hintsUsed = gp.hintsUsed,
                        lawNote = zone.lawSummary.ar,
                        unlockDiscovery = unlockDiscovery
                    )
                }
            }
        }

        // Handle tournament progression
        val activeT = state.activeTournament
        if (gp.isTournamentRound && activeT != null) {
            val newTotal = activeT.cumulativeScore + scoreEarned
            val nextRound = activeT.currentRoundIndex + 1
            if (nextRound >= activeT.bracket.rounds) {
                if (profileId != null) {
                    viewModelScope.launch {
                        repository.recordTournamentResult(profileId, activeT.bracket.id, newTotal)
                    }
                }
                _uiState.update {
                    it.copy(
                        activeTournament = activeT.copy(cumulativeScore = newTotal, finished = true),
                        lastResult = StageResultSummary(
                            stageId = gp.stage.stageId,
                            zoneNumber = p.zoneNumber,
                            stageTitle = activeT.bracket.title,
                            passed = passed,
                            stars = stars,
                            scoreEarned = newTotal,
                            accuracyPercent = accuracy,
                            hintsUsed = gp.hintsUsed,
                            wrongAttempts = gp.wrongAttempts,
                            discoveredLawText = BiText(
                                "أكملت جميع جولات ${activeT.bracket.title.ar} بنجاح!",
                                "Completed all rounds of ${activeT.bracket.title.en}!"
                            ),
                            adaptiveFeedback = adaptiveFeedback,
                            nextStageId = null,
                            isTournamentRound = true
                        ),
                        currentScreen = AppScreen.RESULTS
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        activeTournament = activeT.copy(currentRoundIndex = nextRound, cumulativeScore = newTotal)
                    )
                }
                launchTournamentRound(activeT.bracket, nextRound)
            }
            return
        }

        _uiState.update {
            it.copy(
                lastResult = StageResultSummary(
                    stageId = gp.stage.stageId,
                    zoneNumber = p.zoneNumber,
                    stageTitle = gp.stage.title,
                    passed = passed,
                    stars = stars,
                    scoreEarned = scoreEarned,
                    accuracyPercent = accuracy,
                    hintsUsed = gp.hintsUsed,
                    wrongAttempts = gp.wrongAttempts,
                    discoveredLawText = p.discoveredRuleText,
                    adaptiveFeedback = adaptiveFeedback,
                    nextStageId = nextStageId,
                    isAdaptiveReplay = gp.stage.isAdaptive
                ),
                currentScreen = AppScreen.RESULTS
            )
        }
    }

    // Tournament Runner
    fun startTournament(bracket: TournamentBracket) {
        soundEngine.playDiscovery()
        _uiState.update {
            it.copy(activeTournament = ActiveTournamentState(bracket = bracket, currentRoundIndex = 0, cumulativeScore = 0))
        }
        launchTournamentRound(bracket, 0)
    }

    private fun launchTournamentRound(bracket: TournamentBracket, roundIndex: Int) {
        val zoneNum = bracket.zones[roundIndex % bracket.zones.size]
        val zone = WorldCatalog.zoneByNumber(zoneNum)
        val stage = StageDefinition(
            stageId = "tourney_${bracket.id}_r${roundIndex + 1}",
            zoneNumber = zoneNum,
            stageIndex = 0,
            title = BiText("${bracket.title.ar} • جولة ${roundIndex + 1}/${bracket.rounds}", "${bracket.title.en} • Round ${roundIndex + 1}/${bracket.rounds}"),
            storyRole = zone.storyIntro,
            mechanic = zone.primaryMechanic,
            skill = zone.primarySkill,
            isAdaptive = true
        )
        startStage(stage, isTournamentRound = true, seedOffset = (roundIndex + 1) * 555L + System.currentTimeMillis() / 1000L)
    }

    // Local 2-Player Pass-and-Play Duel
    fun startLocalDuel(p1: String, p2: String) {
        soundEngine.playDiscovery()
        val puzzle = generateDuelPuzzle(1)
        _uiState.update {
            it.copy(
                duel = DuelState(
                    isActive = true,
                    isFinished = false,
                    playerOneName = p1.trim().ifBlank { Strings.playerOneName.get(it.settings.language) },
                    playerTwoName = p2.trim().ifBlank { Strings.playerTwoName.get(it.settings.language) },
                    totalRounds = 5,
                    currentRound = 1,
                    activePlayerIndex = 0,
                    playerOneScore = 0,
                    playerTwoScore = 0,
                    currentPuzzle = puzzle
                )
            )
        }
    }

    private fun generateDuelPuzzle(round: Int): PuzzleInstance {
        val zoneNum = listOf(1, 4, 5, 6, 10)[(round - 1) % 5]
        val zone = WorldCatalog.zoneByNumber(zoneNum)
        val mechanic = if (zoneNum == 5) PuzzleMechanic.MULTI_SUM_NODES else PuzzleMechanic.CHOICE_RULE
        val stage = StageDefinition(
            stageId = "duel_r$round",
            zoneNumber = zoneNum,
            stageIndex = 0,
            title = BiText("جولة المواجهة $round", "Duel Round $round"),
            storyRole = zone.storyIntro,
            mechanic = mechanic,
            skill = zone.primarySkill,
            isAdaptive = true
        )
        return AdaptiveRuleEngine.generatePuzzleForStage(stage, AgeGroup.ADULTS, emptyList(), seed = System.nanoTime())
    }

    fun duelSelectOption(optionId: String) {
        soundEngine.playTap()
        _uiState.update { it.copy(duel = it.duel.copy(selectedOptionId = optionId, lastFeedback = null)) }
    }

    fun duelToggleNode(index: Int) {
        soundEngine.playToggle(true)
        _uiState.update { state ->
            val d = state.duel
            val next = if (index in d.selectedNodeIndices) d.selectedNodeIndices - index else d.selectedNodeIndices + index
            state.copy(duel = d.copy(selectedNodeIndices = next, lastFeedback = null))
        }
    }

    fun duelSubmitTurn() {
        val d = _uiState.value.duel
        val p = d.currentPuzzle ?: return
        val correct = when (p.mechanic) {
            PuzzleMechanic.MULTI_SUM_NODES -> PuzzleVerifier.isMultiSumSelectionValid(p, d.selectedNodeIndices)
            else -> d.selectedOptionId != null && d.selectedOptionId in p.correctOptionIds
        }
        if (correct) soundEngine.playSuccess() else soundEngine.playError()
        val p1Gain = if (correct && d.activePlayerIndex == 0) 100 else 0
        val p2Gain = if (correct && d.activePlayerIndex == 1) 100 else 0

        val nextPlayer = if (d.activePlayerIndex == 0) 1 else 0
        val nextRound = if (nextPlayer == 0) d.currentRound + 1 else d.currentRound
        val finished = nextRound > d.totalRounds

        _uiState.update { state ->
            state.copy(
                duel = d.copy(
                    playerOneScore = d.playerOneScore + p1Gain,
                    playerTwoScore = d.playerTwoScore + p2Gain,
                    activePlayerIndex = nextPlayer,
                    currentRound = if (finished) d.totalRounds else nextRound,
                    isFinished = finished,
                    currentPuzzle = if (finished) null else generateDuelPuzzle(nextRound),
                    selectedOptionId = null,
                    selectedNodeIndices = emptySet(),
                    lastFeedback = if (correct) Strings.rightFeedback else Strings.wrongFeedback
                )
            )
        }
    }

    fun resetDuel() {
        _uiState.update { it.copy(duel = DuelState()) }
    }

    // Codex search & filter
    fun updateCodexQuery(query: String) {
        _uiState.update { it.copy(codexQuery = query) }
    }

    fun updateCodexFilter(filter: String) {
        soundEngine.playTap()
        _uiState.update { it.copy(codexFilter = filter) }
    }

    // Settings persistence
    fun setLanguage(language: AppLanguage) {
        soundEngine.playTap()
        viewModelScope.launch { repository.setLanguage(language) }
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setSoundEnabled(enabled) }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setHapticsEnabled(enabled) }
    }

    fun setHighContrast(enabled: Boolean) {
        viewModelScope.launch { repository.setHighContrast(enabled) }
    }

    fun setLargeText(enabled: Boolean) {
        viewModelScope.launch { repository.setLargeText(enabled) }
    }

    fun setMindfulReminder(enabled: Boolean) {
        viewModelScope.launch { repository.setMindfulReminder(enabled) }
    }

    fun resetCurrentProfileProgress() {
        val id = _uiState.value.activeProfile?.id ?: return
        soundEngine.playTap()
        viewModelScope.launch { repository.resetProfileProgress(id) }
    }

    private data class ProfileBundle(
        val profile: PlayerProfileEntity?,
        val progress: List<StageProgressEntity>,
        val discoveries: List<DiscoveryEntity>,
        val skills: List<SkillMetricEntity>,
        val achievements: List<AchievementEntity>
    )
}
