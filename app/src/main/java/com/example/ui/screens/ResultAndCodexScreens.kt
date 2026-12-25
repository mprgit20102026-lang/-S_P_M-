package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.domain.model.StageResultSummary
import com.example.ui.components.AnimatedAstrolabeOrb
import com.example.ui.components.GameBottomBar
import com.example.ui.components.GameTopBar
import com.example.ui.components.GlassCard
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.LocalArtworkImage
import com.example.ui.components.ObsidianBackdrop
import com.example.ui.components.VioletOutlinedButton
import com.example.ui.state.MainUiState
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldChampagne
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletBright

@Composable
fun ResultsScreen(
    language: AppLanguage,
    result: StageResultSummary,
    onNextStage: (String) -> Unit,
    onRetry: (String) -> Unit,
    onOpenCodex: () -> Unit,
    onReturnMap: () -> Unit
) {
    BackHandler(onBack = onReturnMap)

    ObsidianBackdrop(backgroundRes = R.drawable.img_hero_cosmos) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier.widthIn(max = 520.dp).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                AnimatedAstrolabeOrb(
                    size = 136.dp,
                    accentPrimary = if (result.passed) EmeraldSuccess else RoyalViolet,
                    accentGold = if (result.passed) LuxuryGold else ElectricBlue
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    text = if (result.passed) Strings.resultVictory.get(language) else Strings.resultRetry.get(language),
                    style = MaterialTheme.typography.displayMedium,
                    color = if (result.passed) GoldChampagne else ElectricBlue,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = result.stageTitle.get(language),
                    style = MaterialTheme.typography.titleMedium,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    repeat(3) { idx ->
                        val earned = idx < result.stars
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = if (earned) LuxuryGold else ObsidianOutline,
                            modifier = Modifier.size(40.dp)
                        )
                    }
                }

                Spacer(Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ResultStatPill(Strings.scoreEarned.get(language), "+${result.scoreEarned}", LuxuryGold, Modifier.weight(1f))
                    ResultStatPill(Strings.accuracyLabel.get(language), "${result.accuracyPercent}%", ElectricBlue, Modifier.weight(1f))
                    ResultStatPill(Strings.hintsUsedLabel.get(language), "${result.hintsUsed}", VioletBright, Modifier.weight(1f))
                }

                Spacer(Modifier.height(16.dp))

                GlassCard(modifier = Modifier.fillMaxWidth(), borderColor = LuxuryGold.copy(alpha = 0.6f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = GoldChampagne)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = Strings.hiddenLaw.get(language),
                            style = MaterialTheme.typography.titleSmall,
                            color = GoldChampagne
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = result.discoveredLawText.get(language),
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary
                    )
                }

                Spacer(Modifier.height(12.dp))

                GlassCard(modifier = Modifier.fillMaxWidth(), borderColor = ElectricBlue.copy(alpha = 0.55f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Psychology, contentDescription = null, tint = ElectricBlue)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = Strings.adaptiveFeedbackTitle.get(language),
                            style = MaterialTheme.typography.titleSmall,
                            color = ElectricBlue
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = result.adaptiveFeedback.get(language),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }

                Spacer(Modifier.height(22.dp))

                if (result.passed && result.nextStageId != null) {
                    GoldPrimaryButton(
                        text = Strings.nextStageBtn.get(language),
                        onClick = { onNextStage(result.nextStageId) },
                        icon = Icons.Default.PlayArrow,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "result_next_button"
                    )
                    Spacer(Modifier.height(10.dp))
                } else if (!result.isTournamentRound) {
                    GoldPrimaryButton(
                        text = Strings.retryBtn.get(language),
                        onClick = { onRetry(result.stageId) },
                        icon = Icons.Default.Refresh,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "result_retry_button"
                    )
                    Spacer(Modifier.height(10.dp))
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    VioletOutlinedButton(
                        text = Strings.openCodexBtn.get(language),
                        onClick = onOpenCodex,
                        icon = Icons.Default.MenuBook,
                        accent = VioletBright,
                        modifier = Modifier.weight(1f),
                        testTag = "result_codex_button"
                    )
                    VioletOutlinedButton(
                        text = Strings.returnMapBtn.get(language),
                        onClick = onReturnMap,
                        icon = Icons.Default.Explore,
                        accent = ElectricBlue,
                        modifier = Modifier.weight(1f),
                        testTag = "result_map_button"
                    )
                }
            }
        }
    }
}

@Composable
private fun ResultStatPill(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    GlassCard(modifier = modifier, borderColor = color.copy(alpha = 0.45f), cornerRadius = 18.dp) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = color
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary
        )
    }
}

@Composable
fun CodexScreen(
    state: MainUiState,
    onQueryChange: (String) -> Unit,
    onFilterChange: (String) -> Unit,
    onNavigate: (AppScreen) -> Unit,
    onOpenSettings: () -> Unit
) {
    val lang = state.settings.language
    val unlockedZoneNums = state.discoveries.filter { it.unlocked }.map { it.zoneNumber }.toSet()
    val filtered = WorldCatalog.zones.filter { zone ->
        val isUnlocked = zone.number in unlockedZoneNums
        val matchesFilter = when (state.codexFilter) {
            "UNLOCKED" -> isUnlocked
            "LOCKED" -> !isUnlocked
            else -> true
        }
        val q = state.codexQuery.trim().lowercase()
        val matchesQuery = q.isEmpty() ||
            zone.title.get(lang).lowercase().contains(q) ||
            zone.lawTitle.get(lang).lowercase().contains(q) ||
            zone.lawSummary.get(lang).lowercase().contains(q)
        matchesFilter && matchesQuery
    }

    Scaffold(
        containerColor = ObsidianDeep,
        bottomBar = {
            GameBottomBar(
                currentScreen = AppScreen.CODEX,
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
                    title = Strings.codexTitle.get(lang),
                    subtitle = "${unlockedZoneNums.size} / 12 ${Strings.lawsFound.get(lang)}",
                    onSettings = onOpenSettings
                )

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    item {
                        Box(
                            modifier = Modifier
                                .widthIn(max = 600.dp)
                                .fillMaxWidth()
                                .aspectRatio(16f / 7.5f)
                                .clip(RoundedCornerShape(22.dp))
                        ) {
                            LocalArtworkImage(
                                resId = R.drawable.img_discovery_codex,
                                contentDescription = Strings.codexTitle.get(lang),
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                    }

                    item {
                        Column(modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth()) {
                            OutlinedTextField(
                                value = state.codexQuery,
                                onValueChange = onQueryChange,
                                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = ElectricBlue) },
                                placeholder = { Text(Strings.searchCodex.get(lang)) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("codex_search_input"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = LuxuryGold,
                                    unfocusedBorderColor = ObsidianOutline,
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary
                                )
                            )
                            Spacer(Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(
                                    "ALL" to Strings.filterAll,
                                    "UNLOCKED" to Strings.filterUnlocked,
                                    "LOCKED" to Strings.filterLocked
                                ).forEach { (key, label) ->
                                    FilterChip(
                                        selected = state.codexFilter == key,
                                        onClick = { onFilterChange(key) },
                                        label = { Text(label.get(lang)) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = RoyalViolet.copy(alpha = 0.4f),
                                            selectedLabelColor = GoldChampagne
                                        ),
                                        modifier = Modifier.testTag("codex_filter_${key.lowercase()}")
                                    )
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                        }
                    }

                    if (filtered.isEmpty()) {
                        item {
                            GlassCard(
                                modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth()
                            ) {
                                Text(
                                    text = Strings.emptyCodex.get(lang),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    } else {
                        items(filtered, key = { it.number }) { zone ->
                            val isUnlocked = zone.number in unlockedZoneNums
                            GlassCard(
                                modifier = Modifier
                                    .widthIn(max = 600.dp)
                                    .fillMaxWidth()
                                    .padding(bottom = 12.dp),
                                borderColor = if (isUnlocked) LuxuryGold.copy(alpha = 0.65f) else ObsidianOutline
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(46.dp)
                                            .clip(CircleShape)
                                            .background(if (isUnlocked) LuxuryGold.copy(alpha = 0.2f) else ObsidianOutline.copy(alpha = 0.35f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (isUnlocked) Icons.Default.AutoAwesome else Icons.Default.Lock,
                                            contentDescription = null,
                                            tint = if (isUnlocked) GoldChampagne else TextSecondary
                                        )
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${zone.number}. ${zone.lawTitle.get(lang)}",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = if (isUnlocked) GoldChampagne else TextSecondary
                                        )
                                        Text(
                                            text = zone.title.get(lang),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ElectricBlue
                                        )
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = if (isUnlocked) zone.lawSummary.get(lang)
                                    else (if (lang == AppLanguage.ARABIC) "استكشف المنطقة ${zone.number} لاكتشاف هذا القانون." else "Explore Zone ${zone.number} to uncover this Law."),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isUnlocked) TextPrimary else TextSecondary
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
fun AchievementsScreen(
    state: MainUiState,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val lang = state.settings.language
    val unlockedIds = state.achievements.filter { it.unlocked }.map { it.achievementId }.toSet()
    val mainStages = state.completedMainStagesCount
    val laws = state.unlockedLawsCount
    val stars = state.totalStars
    val score = state.activeProfile?.totalScore ?: 0
    val tourneyCount = state.tournamentRecords.sumOf { it.completions }

    ObsidianBackdrop(backgroundRes = R.drawable.img_world_map_bg) {
        Column(modifier = Modifier.fillMaxSize().navigationBarsPadding()) {
            GameTopBar(
                title = Strings.achievementsTitle.get(lang),
                subtitle = "${unlockedIds.size} / ${WorldCatalog.achievements.size} ${Strings.unlockedLabel.get(lang)}",
                onBack = onBack
            )
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                items(WorldCatalog.achievements, key = { it.id }) { def ->
                    val currentValue = when (def.category) {
                        "stages" -> mainStages
                        "laws" -> laws
                        "stars" -> stars
                        "score" -> score
                        "tournament" -> tourneyCount
                        else -> 0
                    }
                    val unlocked = def.id in unlockedIds || currentValue >= def.targetCount
                    val fraction = (currentValue.toFloat() / def.targetCount.coerceAtLeast(1)).coerceIn(0f, 1f)

                    GlassCard(
                        modifier = Modifier
                            .widthIn(max = 600.dp)
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        borderColor = if (unlocked) LuxuryGold else ObsidianOutline
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (unlocked) LuxuryGold.copy(alpha = 0.2f) else RoyalViolet.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (unlocked) Icons.Default.CheckCircle else Icons.Default.WorkspacePremium,
                                    contentDescription = null,
                                    tint = if (unlocked) LuxuryGold else VioletBright
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = def.title.get(lang),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (unlocked) GoldChampagne else TextPrimary
                                )
                                Text(
                                    text = def.description.get(lang),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { fraction },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(50.dp)),
                            color = if (unlocked) EmeraldSuccess else ElectricBlue,
                            trackColor = ObsidianOutline
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "${currentValue.coerceAtMost(def.targetCount)} / ${def.targetCount}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        }
    }
}
