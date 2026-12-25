package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.core.i18n.AppLanguage
import com.example.domain.catalog.WorldCatalog
import com.example.domain.model.AppScreen
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.AchievementsScreen
import com.example.ui.screens.AgeSelectScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CodexScreen
import com.example.ui.screens.GameplayScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MultiplayerScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ResultsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.TournamentsScreen
import com.example.ui.screens.WorldMapScreen
import com.example.ui.screens.ZoneStagesScreen
import com.example.ui.state.GameViewModel
import com.example.ui.theme.SmartPlayMahnTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: GameViewModel = viewModel()
            val state by viewModel.uiState.collectAsStateWithLifecycle()

            SmartPlayMahnTheme(
                isArabic = state.settings.language.isRtl,
                highContrast = state.settings.highContrast,
                largeText = state.settings.largeText
            ) {
                SmartPlayMahnApp(viewModel = viewModel, state = state)
            }
        }
    }
}

@Composable
private fun SmartPlayMahnApp(
    viewModel: GameViewModel,
    state: com.example.ui.state.MainUiState
) {
    val lang = state.settings.language
    AnimatedContent(
        targetState = state.currentScreen,
        transitionSpec = {
            fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(180))
        },
        label = "screen_transition"
    ) { screen ->
        when (screen) {
            AppScreen.SPLASH -> SplashScreen(
                language = lang,
                onToggleLanguage = {
                    val next = if (lang == AppLanguage.ARABIC) AppLanguage.ENGLISH else AppLanguage.ARABIC
                    viewModel.setLanguage(next)
                },
                onEnter = viewModel::onSplashEnter
            )

            AppScreen.AUTH -> AuthScreen(
                language = lang,
                existingProfiles = state.allProfiles,
                onContinueNew = viewModel::startAuthWithName,
                onSelectExisting = viewModel::signInExistingProfile
            )

            AppScreen.AGE_SELECT -> AgeSelectScreen(
                language = lang,
                initialAgeGroup = state.activeAgeGroup,
                onBack = viewModel::navigateBack,
                onConfirm = viewModel::confirmAgeGroup
            )

            AppScreen.HOME -> HomeScreen(
                state = state,
                onContinueStage = { viewModel.startStage(it) },
                onNavigate = { target -> viewModel.navigateTopTab(target) },
                onOpenSettings = { viewModel.navigateTo(AppScreen.SETTINGS) },
                onDismissBreakBanner = viewModel::dismissBreakBanner
            )

            AppScreen.WORLD_MAP -> WorldMapScreen(
                state = state,
                onOpenZone = viewModel::openZone,
                onNavigate = { target -> viewModel.navigateTopTab(target) },
                onOpenSettings = { viewModel.navigateTo(AppScreen.SETTINGS) }
            )

            AppScreen.ZONE_STAGES -> ZoneStagesScreen(
                state = state,
                onBack = viewModel::navigateBack,
                onStartStage = { viewModel.startStage(it) }
            )

            AppScreen.GAMEPLAY -> {
                val gp = state.gameplay
                if (gp != null) {
                    GameplayScreen(
                        language = lang,
                        hapticsEnabled = state.settings.hapticsEnabled,
                        gameplay = gp,
                        onBackConfirmed = viewModel::navigateBack,
                        onSelectOption = viewModel::selectChoiceOption,
                        onToggleNode = viewModel::toggleMultiNode,
                        onToggleCell = viewModel::toggleGridCell,
                        onReplayMemory = viewModel::replayMemoryFlash,
                        onRequestHint = viewModel::requestHint,
                        onClear = viewModel::clearGameplaySelection,
                        onSubmitProof = viewModel::submitGameplayProof
                    )
                } else {
                    HomeScreen(
                        state = state,
                        onContinueStage = { viewModel.startStage(it) },
                        onNavigate = { target -> viewModel.navigateTopTab(target) },
                        onOpenSettings = { viewModel.navigateTo(AppScreen.SETTINGS) },
                        onDismissBreakBanner = viewModel::dismissBreakBanner
                    )
                }
            }

            AppScreen.RESULTS -> {
                val res = state.lastResult
                if (res != null) {
                    ResultsScreen(
                        language = lang,
                        result = res,
                        onNextStage = { stageId ->
                            val next = WorldCatalog.stageById(stageId)
                            if (next != null) viewModel.startStage(next) else viewModel.navigateTopTab(AppScreen.WORLD_MAP)
                        },
                        onRetry = { stageId ->
                            val st = WorldCatalog.stageById(stageId)
                            if (st != null) viewModel.startStage(st) else viewModel.navigateTopTab(AppScreen.WORLD_MAP)
                        },
                        onOpenCodex = { viewModel.navigateTopTab(AppScreen.CODEX) },
                        onReturnMap = { viewModel.navigateTopTab(AppScreen.WORLD_MAP) }
                    )
                } else {
                    viewModel.navigateTopTab(AppScreen.HOME)
                }
            }

            AppScreen.CODEX -> CodexScreen(
                state = state,
                onQueryChange = viewModel::updateCodexQuery,
                onFilterChange = viewModel::updateCodexFilter,
                onNavigate = { target -> viewModel.navigateTopTab(target) },
                onOpenSettings = { viewModel.navigateTo(AppScreen.SETTINGS) }
            )

            AppScreen.ACHIEVEMENTS -> AchievementsScreen(
                state = state,
                onBack = viewModel::navigateBack
            )

            AppScreen.TOURNAMENTS -> TournamentsScreen(
                state = state,
                onStartTournament = viewModel::startTournament,
                onOpenMultiplayer = { viewModel.navigateTo(AppScreen.MULTIPLAYER) },
                onNavigate = { target -> viewModel.navigateTopTab(target) },
                onOpenSettings = { viewModel.navigateTo(AppScreen.SETTINGS) }
            )

            AppScreen.MULTIPLAYER -> MultiplayerScreen(
                language = lang,
                duel = state.duel,
                onBack = viewModel::navigateBack,
                onStartDuel = viewModel::startLocalDuel,
                onSelectOption = viewModel::duelSelectOption,
                onToggleNode = viewModel::duelToggleNode,
                onSubmitTurn = viewModel::duelSubmitTurn,
                onResetDuel = viewModel::resetDuel
            )

            AppScreen.PROFILE -> ProfileScreen(
                state = state,
                onEditName = viewModel::updateProfileName,
                onChangeAgeGroup = { viewModel.navigateTo(AppScreen.AGE_SELECT) },
                onSwitchProfile = viewModel::signOutToAuth,
                onNavigate = { target -> viewModel.navigateTopTab(target) },
                onOpenSettings = { viewModel.navigateTo(AppScreen.SETTINGS) }
            )

            AppScreen.SETTINGS -> SettingsScreen(
                state = state,
                onBack = viewModel::navigateBack,
                onLanguageChange = viewModel::setLanguage,
                onSoundChange = viewModel::setSoundEnabled,
                onHapticsChange = viewModel::setHapticsEnabled,
                onHighContrastChange = viewModel::setHighContrast,
                onLargeTextChange = viewModel::setLargeText,
                onMindfulReminderChange = viewModel::setMindfulReminder,
                onResetProgress = viewModel::resetCurrentProfileProgress,
                onOpenAbout = { viewModel.navigateTo(AppScreen.ABOUT) }
            )

            AppScreen.ABOUT -> AboutScreen(
                language = lang,
                onBack = viewModel::navigateBack
            )
        }
    }
}
