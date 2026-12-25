package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.i18n.AppLanguage
import com.example.core.i18n.Strings
import com.example.domain.catalog.WorldCatalog
import com.example.domain.model.PuzzleInstance
import com.example.domain.model.PuzzleMechanic
import com.example.ui.components.GameTopBar
import com.example.ui.components.GlassCard
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.ObsidianBackdrop
import com.example.ui.components.VioletOutlinedButton
import com.example.ui.state.ActiveGameplayState
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldChampagne
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.RoseAlert
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletBright

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GameplayScreen(
    language: AppLanguage,
    hapticsEnabled: Boolean,
    gameplay: ActiveGameplayState,
    onBackConfirmed: () -> Unit,
    onSelectOption: (String) -> Unit,
    onToggleNode: (Int) -> Unit,
    onToggleCell: (Int) -> Unit,
    onReplayMemory: () -> Unit,
    onRequestHint: () -> Unit,
    onClear: () -> Unit,
    onSubmitProof: () -> Unit
) {
    var showExitDialog by remember { mutableStateOf(false) }
    val haptics = LocalHapticFeedback.current
    val p = gameplay.puzzle
    val zone = WorldCatalog.zoneByNumber(p.zoneNumber)

    BackHandler { showExitDialog = true }

    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            containerColor = ObsidianCard,
            title = { Text(Strings.exitConfirmTitle.get(language), color = GoldChampagne) },
            text = { Text(Strings.exitConfirmBody.get(language), color = TextSecondary) },
            confirmButton = {
                TextButton(onClick = {
                    showExitDialog = false
                    onBackConfirmed()
                }) {
                    Text(Strings.leaveBtn.get(language), color = RoseAlert)
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitDialog = false }) {
                    Text(Strings.stayBtn.get(language), color = ElectricBlue)
                }
            }
        )
    }

    ObsidianBackdrop(backgroundRes = R.drawable.img_world_map_bg) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            GameTopBar(
                title = zone.title.get(language),
                subtitle = p.title.get(language),
                onBack = { showExitDialog = true },
                trailing = {
                    Row(
                        modifier = Modifier.padding(end = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(gameplay.maxAttempts) { idx ->
                            Icon(
                                imageVector = if (idx < gameplay.attemptsLeft) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = null,
                                tint = if (idx < gameplay.attemptsLeft) RoseAlert else ObsidianOutline,
                                modifier = Modifier.size(18.dp).padding(horizontal = 1.dp)
                            )
                        }
                    }
                }
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(modifier = Modifier.widthIn(max = 580.dp).fillMaxWidth()) {
                    // Header Badges: Difficulty, Skill, Multi-Solution
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BadgeChip("Lv ${p.difficultyLevel}", LuxuryGold)
                        BadgeChip(p.skill.title.get(language), VioletBright)
                        if (p.isMultiSolution) {
                            BadgeChip(
                                if (language == AppLanguage.ARABIC) "متعدد الحلول" else "Multi-Solution",
                                ElectricBlue
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    // Unified Rule Prompt Card
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = Color(zone.accentHex).copy(alpha = 0.6f)
                    ) {
                        val activePrompt = if (p.mechanic == PuzzleMechanic.RULE_SHIFT_CHOICE && gameplay.ruleShiftPhase == 2) {
                            p.phaseTwoPrompt ?: p.prompt
                        } else p.prompt
                        Text(
                            text = activePrompt.get(language),
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = p.lawClue.get(language),
                            style = MaterialTheme.typography.bodySmall,
                            color = ElectricBlue
                        )
                    }

                    Spacer(Modifier.height(16.dp))

                    // Interactive Rule Core Board
                    when (p.mechanic) {
                        PuzzleMechanic.CHOICE_RULE, PuzzleMechanic.RULE_SHIFT_CHOICE -> {
                            ChoiceRuleBoard(
                                puzzle = p,
                                phase = gameplay.ruleShiftPhase,
                                selectedOptionId = gameplay.selectedOptionId,
                                onSelect = {
                                    if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelectOption(it)
                                }
                            )
                        }
                        PuzzleMechanic.MULTI_SUM_NODES -> {
                            MultiSumBoard(
                                language = language,
                                puzzle = p,
                                selectedIndices = gameplay.selectedNodeIndices,
                                onToggle = {
                                    if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onToggleNode(it)
                                }
                            )
                        }
                        PuzzleMechanic.MIRROR_MATRIX -> {
                            MirrorMatrixBoard(
                                language = language,
                                puzzle = p,
                                selectedCells = gameplay.selectedCells,
                                onToggle = {
                                    if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onToggleCell(it)
                                }
                            )
                        }
                        PuzzleMechanic.MEMORY_CONSTELLATION -> {
                            MemoryConstellationBoard(
                                language = language,
                                puzzle = p,
                                showing = gameplay.memoryShowing,
                                selectedCells = gameplay.selectedCells,
                                onToggle = {
                                    if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onToggleCell(it)
                                },
                                onReplayFlash = onReplayMemory
                            )
                        }
                        PuzzleMechanic.PATH_SWITCH_GRID -> {
                            PathSwitchBoard(
                                language = language,
                                puzzle = p,
                                activeCells = gameplay.selectedCells,
                                onToggle = {
                                    if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onToggleCell(it)
                                }
                            )
                        }
                    }

                    // Smart Hint Reveal
                    AnimatedVisibility(visible = gameplay.showHint) {
                        GlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 14.dp),
                            borderColor = LuxuryGold.copy(alpha = 0.7f),
                            backgroundColor = LuxuryGold.copy(alpha = 0.12f)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Lightbulb, contentDescription = null, tint = GoldChampagne)
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = p.hintText.get(language),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = GoldChampagne
                                )
                            }
                        }
                    }

                    // Instant Feedback Banner
                    AnimatedVisibility(visible = gameplay.feedbackText != null) {
                        val positive = gameplay.isFeedbackPositive
                        GlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp),
                            borderColor = if (positive) EmeraldSuccess else RoseAlert,
                            backgroundColor = if (positive) EmeraldSuccess.copy(alpha = 0.15f) else RoseAlert.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = gameplay.feedbackText?.get(language) ?: "",
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (positive) EmeraldSuccess else RoseAlert
                            )
                        }
                    }

                    Spacer(Modifier.height(16.dp))
                }
            }

            // Bottom Action Dock
            Surface(
                color = ObsidianDeep.copy(alpha = 0.95f),
                border = BorderStroke(1.dp, ObsidianOutline.copy(alpha = 0.6f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.widthIn(max = 580.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        VioletOutlinedButton(
                            text = Strings.hintBtn.get(language),
                            onClick = onRequestHint,
                            icon = Icons.Default.Lightbulb,
                            accent = GoldChampagne,
                            modifier = Modifier.weight(1f),
                            testTag = "gameplay_hint_button"
                        )
                        VioletOutlinedButton(
                            text = Strings.clearSelection.get(language),
                            onClick = onClear,
                            icon = Icons.Default.Refresh,
                            accent = ElectricBlue,
                            modifier = Modifier.weight(1f),
                            testTag = "gameplay_clear_button"
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    GoldPrimaryButton(
                        text = Strings.submitProof.get(language),
                        onClick = {
                            if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onSubmitProof()
                        },
                        icon = Icons.Default.Check,
                        modifier = Modifier.widthIn(max = 580.dp).fillMaxWidth(),
                        testTag = "gameplay_submit_button"
                    )
                }
            }
        }
    }
}

@Composable
private fun BadgeChip(text: String, color: Color) {
    Surface(
        shape = RoundedCornerShape(50.dp),
        color = color.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.5f))
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = color,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChoiceRuleBoard(
    puzzle: PuzzleInstance,
    phase: Int,
    selectedOptionId: String?,
    onSelect: (String) -> Unit
) {
    val tokens = if (phase == 2 && puzzle.phaseTwoTokens.isNotEmpty()) puzzle.phaseTwoTokens else puzzle.displayTokens
    val options = if (phase == 2 && puzzle.phaseTwoOptions.isNotEmpty()) puzzle.phaseTwoOptions else puzzle.options

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        borderColor = RoyalViolet.copy(alpha = 0.55f)
    ) {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            tokens.forEach { token ->
                val isUnknown = token.contains("?")
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isUnknown) LuxuryGold.copy(alpha = 0.2f) else ObsidianElevated,
                    border = BorderStroke(
                        width = if (isUnknown) 2.dp else 1.dp,
                        color = if (isUnknown) LuxuryGold else ElectricBlue.copy(alpha = 0.45f)
                    )
                ) {
                    Text(
                        text = token,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (isUnknown) GoldChampagne else TextPrimary,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }

    Spacer(Modifier.height(14.dp))

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        options.forEach { opt ->
            val selected = selectedOptionId == opt.id
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onSelect(opt.id) }
                    .testTag("choice_option_${opt.id}"),
                shape = RoundedCornerShape(16.dp),
                color = if (selected) RoyalViolet.copy(alpha = 0.34f) else ObsidianCard,
                border = BorderStroke(
                    width = if (selected) 2.dp else 1.dp,
                    color = if (selected) LuxuryGold else ObsidianOutline
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .border(2.dp, if (selected) LuxuryGold else TextSecondary, CircleShape)
                            .background(if (selected) LuxuryGold else Color.Transparent)
                    )
                    Spacer(Modifier.width(14.dp))
                    Text(
                        text = opt.label,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = if (selected) GoldChampagne else TextPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun MultiSumBoard(
    language: AppLanguage,
    puzzle: PuzzleInstance,
    selectedIndices: Set<Int>,
    onToggle: (Int) -> Unit
) {
    val currentSum = selectedIndices.sumOf { puzzle.nodeValues.getOrElse(it) { 0 } }
    val exact = currentSum == puzzle.targetSum &&
        (puzzle.requiredNodeCount == 0 || selectedIndices.size == puzzle.requiredNodeCount)

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        borderColor = if (exact) EmeraldSuccess else LuxuryGold.copy(alpha = 0.6f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(Strings.targetSumLabel.get(language), style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                Text("${puzzle.targetSum}", style = MaterialTheme.typography.displayMedium, color = GoldChampagne)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(Strings.currentSumLabel.get(language), style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                Text(
                    "$currentSum",
                    style = MaterialTheme.typography.displayMedium,
                    color = if (exact) EmeraldSuccess else ElectricBlue
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = Strings.multiSolutionNote.get(language),
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary
        )
    }

    Spacer(Modifier.height(16.dp))

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        val chunked = puzzle.nodeValues.mapIndexed { idx, v -> idx to v }.chunked(4)
        chunked.forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowItems.forEach { (idx, value) ->
                    val selected = idx in selectedIndices
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onToggle(idx) }
                            .testTag("multi_node_$idx"),
                        shape = RoundedCornerShape(18.dp),
                        color = if (selected) RoyalViolet.copy(alpha = 0.45f) else ObsidianCard,
                        border = BorderStroke(
                            width = if (selected) 2.5.dp else 1.2.dp,
                            color = if (selected) LuxuryGold else ObsidianOutline
                        )
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "$value",
                                style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                                color = if (selected) GoldChampagne else TextPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MirrorMatrixBoard(
    language: AppLanguage,
    puzzle: PuzzleInstance,
    selectedCells: Set<Int>,
    onToggle: (Int) -> Unit
) {
    GlassCard(modifier = Modifier.fillMaxWidth(), borderColor = ElectricBlue.copy(alpha = 0.55f)) {
        Text(
            text = if (puzzle.mirrorAxis == "VERTICAL") {
                if (language == AppLanguage.ARABIC) "الخلايا البنفسجية ثابتة — ارسم انعكاسها الذهبي عبر المحور العمودي"
                else "Violet tiles are fixed — tap their Gold mirror across the vertical axis"
            } else {
                if (language == AppLanguage.ARABIC) "الخلايا البنفسجية ثابتة — ارسم انعكاسها الذهبي عبر المحور الأفقي"
                else "Violet tiles are fixed — tap their Gold mirror across the horizontal axis"
            },
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(14.dp))
        InteractiveGrid(
            rows = puzzle.gridRows,
            cols = puzzle.gridCols,
            cellContent = { idx ->
                val isSeed = idx in puzzle.seedCells
                val isSelected = idx in selectedCells
                val bg = when {
                    isSeed -> RoyalViolet.copy(alpha = 0.65f)
                    isSelected -> LuxuryGold.copy(alpha = 0.85f)
                    else -> ObsidianElevated
                }
                val border = when {
                    isSeed -> VioletBright
                    isSelected -> GoldChampagne
                    else -> ObsidianOutline
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(12.dp))
                        .background(bg)
                        .border(1.5.dp, border, RoundedCornerShape(12.dp))
                        .clickable(enabled = !isSeed) { onToggle(idx) }
                        .testTag("grid_cell_$idx"),
                    contentAlignment = Alignment.Center
                ) {
                    if (isSeed || isSelected) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = if (isSeed) TextPrimary else ObsidianDeep,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        )
    }
}

@Composable
private fun MemoryConstellationBoard(
    language: AppLanguage,
    puzzle: PuzzleInstance,
    showing: Boolean,
    selectedCells: Set<Int>,
    onToggle: (Int) -> Unit,
    onReplayFlash: () -> Unit
) {
    GlassCard(modifier = Modifier.fillMaxWidth(), borderColor = VioletBright.copy(alpha = 0.6f)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (showing) Strings.memoryPhaseShow.get(language) else Strings.memoryPhaseRecall.get(language),
                style = MaterialTheme.typography.titleSmall,
                color = if (showing) GoldChampagne else ElectricBlue
            )
            if (!showing) {
                Surface(
                    shape = RoundedCornerShape(50.dp),
                    color = ElectricBlue.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50.dp))
                        .clickable(onClick = onReplayFlash)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Visibility, contentDescription = null, tint = ElectricBlue, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(Strings.memoryStart.get(language), style = MaterialTheme.typography.labelSmall, color = ElectricBlue)
                    }
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        InteractiveGrid(
            rows = puzzle.gridRows,
            cols = puzzle.gridCols,
            cellContent = { idx ->
                val isTargetShown = showing && idx in puzzle.targetCells
                val isSelected = !showing && idx in selectedCells
                val bg = when {
                    isTargetShown -> ElectricBlue.copy(alpha = 0.85f)
                    isSelected -> LuxuryGold.copy(alpha = 0.85f)
                    else -> ObsidianElevated
                }
                val border = when {
                    isTargetShown -> Color.White
                    isSelected -> GoldChampagne
                    else -> ObsidianOutline
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(14.dp))
                        .background(bg)
                        .border(1.5.dp, border, RoundedCornerShape(14.dp))
                        .clickable(enabled = !showing) { onToggle(idx) }
                        .testTag("grid_cell_$idx"),
                    contentAlignment = Alignment.Center
                ) {
                    if (isTargetShown || isSelected) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = ObsidianDeep,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        )
    }
}

@Composable
private fun PathSwitchBoard(
    language: AppLanguage,
    puzzle: PuzzleInstance,
    activeCells: Set<Int>,
    onToggle: (Int) -> Unit
) {
    GlassCard(modifier = Modifier.fillMaxWidth(), borderColor = ElectricBlue.copy(alpha = 0.6f)) {
        Text(
            text = if (language == AppLanguage.ARABIC) {
                "اضغط على الخلايا لإضاءة جسر متصل من الذهبي (S) إلى الأزرق (E)"
            } else {
                "Tap tiles to light a connected bridge from Gold (S) to Blue (E)"
            },
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(14.dp))
        InteractiveGrid(
            rows = puzzle.gridRows,
            cols = puzzle.gridCols,
            cellContent = { idx ->
                val isStart = idx == puzzle.startCell
                val isEnd = idx == puzzle.endCell
                val isBlocked = idx in puzzle.blockedCells
                val isOn = idx in activeCells
                val bg = when {
                    isBlocked -> Color(0xFF0A0A14)
                    isStart -> LuxuryGold
                    isEnd -> ElectricBlue
                    isOn -> RoyalViolet.copy(alpha = 0.78f)
                    else -> ObsidianElevated
                }
                val border = when {
                    isBlocked -> RoseAlert.copy(alpha = 0.35f)
                    isStart -> GoldChampagne
                    isEnd -> Color.White
                    isOn -> ElectricBlue
                    else -> ObsidianOutline
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(14.dp))
                        .background(bg)
                        .border(1.8.dp, border, RoundedCornerShape(14.dp))
                        .clickable(enabled = !isBlocked && !isStart && !isEnd) { onToggle(idx) }
                        .testTag("grid_cell_$idx"),
                    contentAlignment = Alignment.Center
                ) {
                    when {
                        isStart -> Text("S", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = ObsidianDeep)
                        isEnd -> Text("E", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = ObsidianDeep)
                        isBlocked -> Text("×", style = MaterialTheme.typography.titleLarge, color = RoseAlert.copy(alpha = 0.7f))
                        isOn -> Box(Modifier.size(12.dp).clip(CircleShape).background(GoldChampagne))
                    }
                }
            }
        )
    }
}

@Composable
private fun InteractiveGrid(
    rows: Int,
    cols: Int,
    cellContent: @Composable (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        for (r in 0 until rows) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (c in 0 until cols) {
                    val idx = r * cols + c
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                    ) {
                        cellContent(idx)
                    }
                }
            }
        }
    }
}
