package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.i18n.AppLanguage
import com.example.core.i18n.Strings
import com.example.domain.catalog.WorldCatalog
import com.example.domain.model.AppScreen
import com.example.domain.model.PuzzleMechanic
import com.example.domain.model.TournamentBracket
import com.example.ui.components.GameBottomBar
import com.example.ui.components.GameTopBar
import com.example.ui.components.GlassCard
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.ObsidianBackdrop
import com.example.ui.components.VioletOutlinedButton
import com.example.ui.state.DuelState
import com.example.ui.state.MainUiState
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldChampagne
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletBright

@Composable
fun TournamentsScreen(
    state: MainUiState,
    onStartTournament: (TournamentBracket) -> Unit,
    onOpenMultiplayer: () -> Unit,
    onNavigate: (AppScreen) -> Unit,
    onOpenSettings: () -> Unit
) {
    val lang = state.settings.language
    Scaffold(
        containerColor = ObsidianDeep,
        bottomBar = {
            GameBottomBar(
                currentScreen = AppScreen.TOURNAMENTS,
                language = lang,
                onNavigate = onNavigate
            )
        }
    ) { innerPadding ->
        ObsidianBackdrop(
            backgroundRes = R.drawable.img_world_map_bg,
            modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                GameTopBar(
                    title = Strings.tournamentsTitle.get(lang),
                    subtitle = Strings.tournamentsSubtitle.get(lang),
                    onSettings = onOpenSettings
                )
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Featured Local Pass-and-Play Duel Banner
                    item {
                        GlassCard(
                            modifier = Modifier
                                .widthIn(max = 600.dp)
                                .fillMaxWidth()
                                .padding(bottom = 16.dp),
                            borderColor = ElectricBlue.copy(alpha = 0.7f),
                            backgroundColor = ElectricBlue.copy(alpha = 0.1f)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(ElectricBlue.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Groups, contentDescription = null, tint = ElectricBlue)
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(Strings.multiplayerTitle.get(lang), style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                    Text(Strings.multiplayerSubtitle.get(lang), style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            VioletOutlinedButton(
                                text = Strings.startDuelBtn.get(lang),
                                onClick = onOpenMultiplayer,
                                accent = ElectricBlue,
                                icon = Icons.Default.Groups,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "arena_open_duel_button"
                            )
                        }
                    }

                    items(WorldCatalog.tournaments, key = { it.id }) { bracket ->
                        val record = state.tournamentRecords.firstOrNull { it.tournamentId == bracket.id }
                        GlassCard(
                            modifier = Modifier
                                .widthIn(max = 600.dp)
                                .fillMaxWidth()
                                .padding(bottom = 12.dp),
                            borderColor = LuxuryGold.copy(alpha = 0.5f)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(LuxuryGold.copy(alpha = 0.18f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = GoldChampagne)
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(bracket.title.get(lang), style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                    Text(bracket.subtitle.get(lang), style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                            }
                            if (record != null) {
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = "${Strings.bestScoreLabel.get(lang)}: ${record.bestScore} • ${Strings.trialProgress.get(lang)}: ${record.completions}x",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldSuccess
                                )
                            }
                            Spacer(Modifier.height(12.dp))
                            GoldPrimaryButton(
                                text = Strings.startTrialBtn.get(lang),
                                onClick = { onStartTournament(bracket) },
                                icon = Icons.Default.PlayArrow,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "start_tourney_${bracket.id}"
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MultiplayerScreen(
    language: AppLanguage,
    duel: DuelState,
    onBack: () -> Unit,
    onStartDuel: (String, String) -> Unit,
    onSelectOption: (String) -> Unit,
    onToggleNode: (Int) -> Unit,
    onSubmitTurn: () -> Unit,
    onResetDuel: () -> Unit
) {
    BackHandler(onBack = onBack)
    var p1 by remember { mutableStateOf(Strings.playerOneName.get(language)) }
    var p2 by remember { mutableStateOf(Strings.playerTwoName.get(language)) }

    ObsidianBackdrop(backgroundRes = R.drawable.img_world_map_bg) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            GameTopBar(
                title = Strings.multiplayerTitle.get(language),
                subtitle = if (language == AppLanguage.ARABIC) "لعب ثنائي محلي دون إنترنت" else "Offline Pass-and-Play Duel",
                onBack = onBack
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth()) {
                    when {
                        !duel.isActive -> {
                            GlassCard(modifier = Modifier.fillMaxWidth(), borderColor = ElectricBlue.copy(alpha = 0.6f)) {
                                Text(
                                    text = Strings.multiplayerSubtitle.get(language),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextPrimary
                                )
                                Spacer(Modifier.height(16.dp))
                                OutlinedTextField(
                                    value = p1,
                                    onValueChange = { p1 = it },
                                    label = { Text(Strings.playerOneName.get(language)) },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = LuxuryGold,
                                        unfocusedBorderColor = ObsidianOutline,
                                        focusedTextColor = TextPrimary,
                                        unfocusedTextColor = TextPrimary
                                    )
                                )
                                Spacer(Modifier.height(10.dp))
                                OutlinedTextField(
                                    value = p2,
                                    onValueChange = { p2 = it },
                                    label = { Text(Strings.playerTwoName.get(language)) },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = ElectricBlue,
                                        unfocusedBorderColor = ObsidianOutline,
                                        focusedTextColor = TextPrimary,
                                        unfocusedTextColor = TextPrimary
                                    )
                                )
                                Spacer(Modifier.height(18.dp))
                                GoldPrimaryButton(
                                    text = Strings.startDuelBtn.get(language),
                                    onClick = { onStartDuel(p1, p2) },
                                    icon = Icons.Default.Groups,
                                    modifier = Modifier.fillMaxWidth(),
                                    testTag = "duel_start_button"
                                )
                            }
                        }

                        duel.isFinished -> {
                            val winnerText = when {
                                duel.playerOneScore > duel.playerTwoScore -> "${Strings.duelWinner.get(language)} ${duel.playerOneName}"
                                duel.playerTwoScore > duel.playerOneScore -> "${Strings.duelWinner.get(language)} ${duel.playerTwoName}"
                                else -> Strings.duelDraw.get(language)
                            }
                            GlassCard(modifier = Modifier.fillMaxWidth(), borderColor = LuxuryGold) {
                                Icon(
                                    imageVector = Icons.Default.EmojiEvents,
                                    contentDescription = null,
                                    tint = GoldChampagne,
                                    modifier = Modifier.size(56.dp).align(Alignment.CenterHorizontally)
                                )
                                Spacer(Modifier.height(12.dp))
                                Text(
                                    text = winnerText,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = GoldChampagne,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(Modifier.height(16.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    DuelScoreCard(duel.playerOneName, duel.playerOneScore, LuxuryGold, false, Modifier.weight(1f))
                                    DuelScoreCard(duel.playerTwoName, duel.playerTwoScore, ElectricBlue, false, Modifier.weight(1f))
                                }
                                Spacer(Modifier.height(18.dp))
                                GoldPrimaryButton(
                                    text = Strings.rematchBtn.get(language),
                                    onClick = onResetDuel,
                                    icon = Icons.Default.Refresh,
                                    modifier = Modifier.fillMaxWidth(),
                                    testTag = "duel_rematch_button"
                                )
                            }
                        }

                        else -> {
                            val puzzle = duel.currentPuzzle
                            val activeName = if (duel.activePlayerIndex == 0) duel.playerOneName else duel.playerTwoName
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                DuelScoreCard(duel.playerOneName, duel.playerOneScore, LuxuryGold, duel.activePlayerIndex == 0, Modifier.weight(1f))
                                DuelScoreCard(duel.playerTwoName, duel.playerTwoScore, ElectricBlue, duel.activePlayerIndex == 1, Modifier.weight(1f))
                            }
                            Spacer(Modifier.height(12.dp))
                            GlassCard(modifier = Modifier.fillMaxWidth(), borderColor = RoyalViolet) {
                                Text(
                                    text = "${Strings.trialProgress.get(language)} ${duel.currentRound} / ${duel.totalRounds} • ${Strings.duelTurnOf.get(language)} $activeName",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = GoldChampagne
                                )
                                if (puzzle != null) {
                                    Spacer(Modifier.height(8.dp))
                                    Text(puzzle.prompt.get(language), style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                                    Text(puzzle.lawClue.get(language), style = MaterialTheme.typography.bodySmall, color = ElectricBlue)
                                }
                            }
                            if (puzzle != null) {
                                Spacer(Modifier.height(12.dp))
                                if (puzzle.mechanic == PuzzleMechanic.MULTI_SUM_NODES) {
                                    val sum = duel.selectedNodeIndices.sumOf { puzzle.nodeValues.getOrElse(it) { 0 } }
                                    Text(
                                        text = "${Strings.targetSumLabel.get(language)} ${puzzle.targetSum}  •  ${Strings.currentSumLabel.get(language)} $sum",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = GoldChampagne,
                                        modifier = Modifier.padding(bottom = 8.dp)
                                    )
                                    puzzle.nodeValues.mapIndexed { i, v -> i to v }.chunked(4).forEach { row ->
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 8.dp)) {
                                            row.forEach { (idx, v) ->
                                                val sel = idx in duel.selectedNodeIndices
                                                Surface(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .aspectRatio(1f)
                                                        .clip(RoundedCornerShape(14.dp))
                                                        .clickable { onToggleNode(idx) },
                                                    shape = RoundedCornerShape(14.dp),
                                                    color = if (sel) RoyalViolet.copy(alpha = 0.45f) else ObsidianCard,
                                                    border = BorderStroke(if (sel) 2.dp else 1.dp, if (sel) LuxuryGold else ObsidianOutline)
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Text("$v", style = MaterialTheme.typography.titleLarge, color = if (sel) GoldChampagne else TextPrimary)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                } else {
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.padding(bottom = 12.dp)
                                    ) {
                                        puzzle.displayTokens.forEach { tok ->
                                            Surface(
                                                shape = RoundedCornerShape(12.dp),
                                                color = ObsidianElevated,
                                                border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.5f))
                                            ) {
                                                Text(tok, style = MaterialTheme.typography.titleMedium, color = TextPrimary, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
                                            }
                                        }
                                    }
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        puzzle.options.forEach { opt ->
                                            val sel = duel.selectedOptionId == opt.id
                                            Surface(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(14.dp))
                                                    .clickable { onSelectOption(opt.id) },
                                                shape = RoundedCornerShape(14.dp),
                                                color = if (sel) RoyalViolet.copy(alpha = 0.4f) else ObsidianCard,
                                                border = BorderStroke(if (sel) 2.dp else 1.dp, if (sel) LuxuryGold else ObsidianOutline)
                                            ) {
                                                Text(opt.label, style = MaterialTheme.typography.titleMedium, color = TextPrimary, modifier = Modifier.padding(14.dp))
                                            }
                                        }
                                    }
                                }
                                Spacer(Modifier.height(14.dp))
                                GoldPrimaryButton(
                                    text = Strings.submitProof.get(language),
                                    onClick = onSubmitTurn,
                                    icon = Icons.Default.Check,
                                    modifier = Modifier.fillMaxWidth(),
                                    testTag = "duel_submit_button"
                                )
                            }
                            if (duel.lastFeedback != null) {
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = duel.lastFeedback.get(language),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DuelScoreCard(
    name: String,
    score: Int,
    accent: Color,
    isActive: Boolean,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier,
        borderColor = if (isActive) accent else ObsidianOutline,
        backgroundColor = if (isActive) accent.copy(alpha = 0.16f) else ObsidianCard
    ) {
        Text(text = name, style = MaterialTheme.typography.labelMedium, color = if (isActive) accent else TextSecondary, maxLines = 1)
        Text(text = "$score", style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold), color = accent)
    }
}
