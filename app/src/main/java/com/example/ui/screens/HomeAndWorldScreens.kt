package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.i18n.AppLanguage
import com.example.core.i18n.Strings
import com.example.domain.catalog.WorldCatalog
import com.example.domain.model.AppScreen
import com.example.domain.model.StageDefinition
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
fun HomeScreen(
    state: MainUiState,
    onContinueStage: (StageDefinition) -> Unit,
    onNavigate: (AppScreen) -> Unit,
    onOpenSettings: () -> Unit,
    onDismissBreakBanner: () -> Unit
) {
    val lang = state.settings.language
    val profile = state.activeProfile
    val recommended = state.recommendedNextStage()
    val recZone = WorldCatalog.zoneByNumber(recommended.zoneNumber)
    val openZones = (1..12).count { state.isZoneUnlocked(it) }

    Scaffold(
        containerColor = ObsidianDeep,
        bottomBar = {
            GameBottomBar(
                currentScreen = AppScreen.HOME,
                language = lang,
                onNavigate = onNavigate
            )
        }
    ) { innerPadding ->
        ObsidianBackdrop(
            backgroundRes = R.drawable.img_hero_cosmos,
            modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                item {
                    GameTopBar(
                        title = "${Strings.welcomeBack.get(lang)} ${profile?.displayName ?: Strings.guestName.get(lang)}",
                        subtitle = "${Strings.worldName.get(lang)} • ${state.activeAgeGroup.label.get(lang)}",
                        onSettings = onOpenSettings
                    )
                }

                if (state.showBreakBanner) {
                    item {
                        GlassCard(
                            modifier = Modifier
                                .widthIn(max = 600.dp)
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp),
                            borderColor = EmeraldSuccess.copy(alpha = 0.7f),
                            backgroundColor = EmeraldSuccess.copy(alpha = 0.14f)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = Strings.healthyTip.get(lang),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(onClick = onDismissBreakBanner) {
                                    Icon(Icons.Default.Close, contentDescription = "Dismiss", tint = TextPrimary)
                                }
                            }
                        }
                    }
                }

                // Hero Continue Card
                item {
                    Box(
                        modifier = Modifier
                            .widthIn(max = 600.dp)
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            borderColor = LuxuryGold.copy(alpha = 0.6f),
                            backgroundColor = ObsidianCard.copy(alpha = 0.85f),
                            cornerRadius = 26.dp
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Surface(
                                        shape = RoundedCornerShape(50.dp),
                                        color = RoyalViolet.copy(alpha = 0.28f),
                                        border = BorderStroke(1.dp, VioletBright.copy(alpha = 0.4f))
                                    ) {
                                        Text(
                                            text = "${if (lang == AppLanguage.ARABIC) "المنطقة" else "Zone"} ${recZone.number} / 12",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = GoldChampagne,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    Text(
                                        text = recZone.title.get(lang),
                                        style = MaterialTheme.typography.headlineLarge,
                                        color = TextPrimary
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = recommended.title.get(lang),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = ElectricBlue
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = recZone.subtitle.get(lang),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                AnimatedAstrolabeOrb(size = 94.dp)
                            }
                            Spacer(Modifier.height(16.dp))
                            LinearProgressIndicator(
                                progress = { (state.completedMainStagesCount / 36f).coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(50.dp)),
                                color = LuxuryGold,
                                trackColor = ObsidianOutline
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "${state.completedMainStagesCount} / 36 ${if (lang == AppLanguage.ARABIC) "مرحلة مكتملة" else "chambers restored"}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                            Spacer(Modifier.height(14.dp))
                            GoldPrimaryButton(
                                text = Strings.continueJourney.get(lang),
                                onClick = { onContinueStage(recommended) },
                                icon = Icons.Default.PlayArrow,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "home_continue_button"
                            )
                        }
                    }
                }

                // 4 Live Stat Pills
                item {
                    Column(
                        modifier = Modifier
                            .widthIn(max = 600.dp)
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            StatTile(
                                label = Strings.totalScore.get(lang),
                                value = "${profile?.totalScore ?: 0}",
                                accent = LuxuryGold,
                                modifier = Modifier.weight(1f)
                            )
                            StatTile(
                                label = Strings.zonesRestored.get(lang),
                                value = "$openZones / 12",
                                accent = ElectricBlue,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            StatTile(
                                label = Strings.lawsFound.get(lang),
                                value = "${state.unlockedLawsCount} / 12",
                                accent = VioletBright,
                                modifier = Modifier.weight(1f)
                            )
                            StatTile(
                                label = Strings.starsEarned.get(lang),
                                value = "${state.totalStars}",
                                accent = EmeraldSuccess,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Adaptive Insight Card
                item {
                    val weakest = state.skills.minByOrNull { it.masteryScore }
                    val skillName = weakest?.let { w ->
                        WorldCatalog.zones.map { it.primarySkill }.firstOrNull { it.id == w.skillId }?.title?.get(lang)
                    } ?: (if (lang == AppLanguage.ARABIC) "اكتشاف الأنماط" else "Pattern Recognition")
                    GlassCard(
                        modifier = Modifier
                            .widthIn(max = 600.dp)
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        borderColor = ElectricBlue.copy(alpha = 0.45f)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(ElectricBlue.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Psychology, contentDescription = null, tint = ElectricBlue)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = Strings.adaptiveStatus.get(lang),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = ElectricBlue
                                )
                                Text(
                                    text = if (lang == AppLanguage.ARABIC) {
                                        "المهارة المقترحة للتركيز الآن: $skillName"
                                    } else {
                                        "Recommended focus area: $skillName"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextPrimary
                                )
                            }
                        }
                    }
                }

                // Quick Gateways (All live functional screens!)
                item {
                    Column(
                        modifier = Modifier
                            .widthIn(max = 600.dp)
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = Strings.quickActions.get(lang),
                            style = MaterialTheme.typography.titleMedium,
                            color = GoldChampagne,
                            modifier = Modifier.padding(bottom = 10.dp)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            GatewayButton(
                                title = Strings.multiplayerTitle.get(lang),
                                icon = Icons.Default.Groups,
                                accent = ElectricBlue,
                                onClick = { onNavigate(AppScreen.MULTIPLAYER) },
                                modifier = Modifier.weight(1f),
                                testTag = "home_multiplayer_card"
                            )
                            GatewayButton(
                                title = Strings.achievementsTitle.get(lang),
                                icon = Icons.Default.WorkspacePremium,
                                accent = LuxuryGold,
                                onClick = { onNavigate(AppScreen.ACHIEVEMENTS) },
                                modifier = Modifier.weight(1f),
                                testTag = "home_achievements_card"
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            GatewayButton(
                                title = Strings.tournamentsTitle.get(lang),
                                icon = Icons.Default.EmojiEvents,
                                accent = VioletBright,
                                onClick = { onNavigate(AppScreen.TOURNAMENTS) },
                                modifier = Modifier.weight(1f),
                                testTag = "home_tournaments_card"
                            )
                            GatewayButton(
                                title = Strings.codexTitle.get(lang),
                                icon = Icons.Default.MenuBook,
                                accent = EmeraldSuccess,
                                onClick = { onNavigate(AppScreen.CODEX) },
                                modifier = Modifier.weight(1f),
                                testTag = "home_codex_card"
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = Strings.healthyTip.get(lang),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier,
        borderColor = accent.copy(alpha = 0.35f),
        cornerRadius = 18.dp
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = accent
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun GatewayButton(
    title: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String
) {
    GlassCard(
        modifier = modifier.testTag(testTag),
        borderColor = accent.copy(alpha = 0.42f),
        cornerRadius = 18.dp,
        onClick = onClick
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(accent.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = TextPrimary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun WorldMapScreen(
    state: MainUiState,
    onOpenZone: (Int) -> Unit,
    onNavigate: (AppScreen) -> Unit,
    onOpenSettings: () -> Unit
) {
    val lang = state.settings.language
    Scaffold(
        containerColor = ObsidianDeep,
        bottomBar = {
            GameBottomBar(
                currentScreen = AppScreen.WORLD_MAP,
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
                    title = Strings.mapTitle.get(lang),
                    subtitle = Strings.mapSubtitle.get(lang),
                    onSettings = onOpenSettings
                )

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    items(WorldCatalog.zones, key = { it.number }) { zone ->
                        val unlocked = state.isZoneUnlocked(zone.number)
                        val completedCount = state.stageProgress.count {
                            it.zoneNumber == zone.number && it.completed && !it.stageId.endsWith("_adaptive")
                        }
                        val accent = Color(zone.accentHex)
                        val lawUnlocked = state.discoveries.any { it.zoneNumber == zone.number && it.unlocked }

                        Box(
                            modifier = Modifier
                                .widthIn(max = 600.dp)
                                .fillMaxWidth()
                        ) {
                            // Subtle vertical constellation connector line between zones
                            if (zone.number < 12) {
                                Canvas(
                                    modifier = Modifier
                                        .padding(start = 34.dp)
                                        .width(4.dp)
                                        .height(108.dp)
                                        .offset(y = 26.dp)
                                ) {
                                    drawLine(
                                        brush = Brush.verticalGradient(
                                            colors = listOf(
                                                if (unlocked) accent.copy(alpha = 0.8f) else ObsidianOutline,
                                                if (state.isZoneUnlocked(zone.number + 1)) LuxuryGold.copy(alpha = 0.7f) else ObsidianOutline
                                            )
                                        ),
                                        start = Offset(size.width / 2f, 0f),
                                        end = Offset(size.width / 2f, size.height),
                                        strokeWidth = 4f,
                                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))
                                    )
                                }
                            }

                            GlassCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 14.dp)
                                    .testTag("zone_node_${zone.number}"),
                                borderColor = when {
                                    completedCount >= 3 -> LuxuryGold
                                    unlocked -> accent.copy(alpha = 0.7f)
                                    else -> ObsidianOutline.copy(alpha = 0.6f)
                                },
                                backgroundColor = if (unlocked) ObsidianCard.copy(alpha = 0.9f) else ObsidianDeep.copy(alpha = 0.75f),
                                onClick = { if (unlocked) onOpenZone(zone.number) }
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(54.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (unlocked) accent.copy(alpha = 0.22f)
                                                else ObsidianOutline.copy(alpha = 0.3f)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (unlocked) {
                                            Text(
                                                text = "${zone.number}",
                                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                                                color = if (completedCount >= 3) GoldChampagne else accent
                                            )
                                        } else {
                                            Icon(Icons.Default.Lock, contentDescription = "Locked", tint = TextSecondary)
                                        }
                                    }
                                    Spacer(Modifier.width(14.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = zone.title.get(lang),
                                                style = MaterialTheme.typography.titleMedium,
                                                color = if (unlocked) TextPrimary else TextSecondary,
                                                modifier = Modifier.weight(1f)
                                            )
                                            if (lawUnlocked) {
                                                Icon(
                                                    imageVector = Icons.Default.AutoAwesome,
                                                    contentDescription = "Law Discovered",
                                                    tint = LuxuryGold,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            text = if (unlocked) zone.subtitle.get(lang) else Strings.lockedZone.get(lang),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary,
                                            maxLines = 2
                                        )
                                        if (unlocked) {
                                            Spacer(Modifier.height(6.dp))
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                repeat(3) { idx ->
                                                    val done = idx < completedCount
                                                    Icon(
                                                        imageVector = Icons.Default.Star,
                                                        contentDescription = null,
                                                        tint = if (done) LuxuryGold else ObsidianOutline,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                                Spacer(Modifier.width(8.dp))
                                                Text(
                                                    text = "$completedCount / 3",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = GoldChampagne
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ZoneStagesScreen(
    state: MainUiState,
    onBack: () -> Unit,
    onStartStage: (StageDefinition) -> Unit
) {
    BackHandler(onBack = onBack)
    val lang = state.settings.language
    val zone = WorldCatalog.zoneByNumber(state.selectedZoneNumber)
    val stages = WorldCatalog.stagesForZone(zone.number)
    val accent = Color(zone.accentHex)
    val lawUnlocked = state.discoveries.any { it.zoneNumber == zone.number && it.unlocked }

    ObsidianBackdrop(backgroundRes = R.drawable.img_world_map_bg) {
        Column(modifier = Modifier.fillMaxSize()) {
            GameTopBar(
                title = "${zone.number}. ${zone.title.get(lang)}",
                subtitle = zone.subtitle.get(lang),
                onBack = onBack
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Zone Lore Banner
                item {
                    GlassCard(
                        modifier = Modifier
                            .widthIn(max = 600.dp)
                            .fillMaxWidth()
                            .padding(bottom = 14.dp),
                        borderColor = accent.copy(alpha = 0.65f)
                    ) {
                        Text(
                            text = zone.storyIntro.get(lang),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary
                        )
                        Spacer(Modifier.height(12.dp))
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (lawUnlocked) LuxuryGold.copy(alpha = 0.16f) else RoyalViolet.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, if (lawUnlocked) LuxuryGold.copy(alpha = 0.6f) else VioletBright.copy(alpha = 0.4f))
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (lawUnlocked) Icons.Default.AutoAwesome else Icons.Default.Psychology,
                                    contentDescription = null,
                                    tint = if (lawUnlocked) GoldChampagne else VioletBright
                                )
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "${Strings.hiddenLaw.get(lang)}: ${zone.lawTitle.get(lang)}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (lawUnlocked) GoldChampagne else VioletBright
                                    )
                                    Text(
                                        text = if (lawUnlocked) zone.lawSummary.get(lang)
                                        else (if (lang == AppLanguage.ARABIC) "أكمل بوابات هذه المنطقة لكشف القانون كاملاً." else "Complete this zone's chambers to reveal the full law."),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }
                    }
                }

                // Main Story Stages + Adaptive Chamber
                items(stages, key = { it.stageId }) { stage ->
                    val progress = state.stageProgress.firstOrNull { it.stageId == stage.stageId }
                    val isDone = progress?.completed == true
                    val stars = progress?.bestStars ?: 0

                    GlassCard(
                        modifier = Modifier
                            .widthIn(max = 600.dp)
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                            .testTag("stage_card_${stage.stageId}"),
                        borderColor = if (stage.isAdaptive) ElectricBlue.copy(alpha = 0.65f) else if (isDone) LuxuryGold else accent.copy(alpha = 0.5f)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stage.title.get(lang),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (stage.isAdaptive) ElectricBlue else TextPrimary
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = stage.storyRole.get(lang),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                                if (!stage.isAdaptive) {
                                    Spacer(Modifier.height(8.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        repeat(3) { idx ->
                                            Icon(
                                                imageVector = Icons.Default.Star,
                                                contentDescription = null,
                                                tint = if (idx < stars) LuxuryGold else ObsidianOutline,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        if (isDone) {
                                            Spacer(Modifier.width(8.dp))
                                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        if (stage.isAdaptive) {
                            VioletOutlinedButton(
                                text = Strings.startStage.get(lang),
                                onClick = { onStartStage(stage) },
                                accent = ElectricBlue,
                                icon = Icons.Default.Psychology,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "start_${stage.stageId}"
                            )
                        } else {
                            GoldPrimaryButton(
                                text = if (isDone) Strings.replayStage.get(lang) else Strings.startStage.get(lang),
                                onClick = { onStartStage(stage) },
                                icon = Icons.Default.PlayArrow,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "start_${stage.stageId}"
                            )
                        }
                    }
                }
            }
        }
    }
}
