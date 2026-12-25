package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.i18n.AppLanguage
import com.example.core.i18n.Strings
import com.example.domain.model.AppScreen
import com.example.domain.model.SkillDomain
import com.example.ui.components.GameBottomBar
import com.example.ui.components.GameTopBar
import com.example.ui.components.GlassCard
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
import com.example.ui.theme.RoseAlert
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletBright

@Composable
fun ProfileScreen(
    state: MainUiState,
    onEditName: (String) -> Unit,
    onChangeAgeGroup: () -> Unit,
    onSwitchProfile: () -> Unit,
    onNavigate: (AppScreen) -> Unit,
    onOpenSettings: () -> Unit
) {
    val lang = state.settings.language
    val profile = state.activeProfile
    var showEditDialog by remember { mutableStateOf(false) }
    var editedName by remember(profile?.displayName) { mutableStateOf(profile?.displayName ?: "") }

    if (showEditDialog) {
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            containerColor = ObsidianCard,
            title = { Text(Strings.editName.get(lang), color = GoldChampagne) },
            text = {
                OutlinedTextField(
                    value = editedName,
                    onValueChange = { editedName = it },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onEditName(editedName)
                    showEditDialog = false
                }) {
                    Text(Strings.saveBtn.get(lang), color = LuxuryGold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text(Strings.cancelBtn.get(lang), color = TextSecondary)
                }
            }
        )
    }

    Scaffold(
        containerColor = ObsidianDeep,
        bottomBar = {
            GameBottomBar(
                currentScreen = AppScreen.PROFILE,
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
                    title = Strings.profileTitle.get(lang),
                    onSettings = onOpenSettings
                )
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    item {
                        GlassCard(
                            modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth().padding(bottom = 14.dp),
                            borderColor = LuxuryGold.copy(alpha = 0.6f)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                LocalArtworkImage(
                                    resId = R.drawable.img_seeker_avatar,
                                    contentDescription = profile?.displayName ?: "Seeker",
                                    modifier = Modifier.size(72.dp).clip(CircleShape)
                                )
                                Spacer(Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = profile?.displayName ?: Strings.guestName.get(lang),
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = GoldChampagne
                                    )
                                    Text(
                                        text = "${state.activeAgeGroup.label.get(lang)} (${state.activeAgeGroup.ageRange})",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ElectricBlue
                                    )
                                    Text(
                                        text = "${Strings.totalScore.get(lang)}: ${profile?.totalScore ?: 0}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = TextSecondary
                                    )
                                }
                            }
                            Spacer(Modifier.height(14.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                VioletOutlinedButton(
                                    text = Strings.editName.get(lang),
                                    onClick = { showEditDialog = true },
                                    icon = Icons.Default.Edit,
                                    accent = GoldChampagne,
                                    modifier = Modifier.weight(1f),
                                    testTag = "profile_edit_name_button"
                                )
                                VioletOutlinedButton(
                                    text = Strings.changeAgeGroup.get(lang),
                                    onClick = onChangeAgeGroup,
                                    icon = Icons.Default.Tune,
                                    accent = ElectricBlue,
                                    modifier = Modifier.weight(1f),
                                    testTag = "profile_age_button"
                                )
                            }
                        }
                    }

                    // 6-Domain Adaptive Cognitive Skill Matrix
                    item {
                        GlassCard(
                            modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth().padding(bottom = 14.dp),
                            borderColor = RoyalViolet.copy(alpha = 0.6f)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Psychology, contentDescription = null, tint = VioletBright)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = Strings.skillMatrix.get(lang),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )
                            }
                            Spacer(Modifier.height(14.dp))
                            SkillDomain.entries.forEach { domain ->
                                val metric = state.skills.firstOrNull { it.skillId == domain.id }
                                val mastery = metric?.masteryScore ?: 0.45f
                                val pct = (mastery * 100).toInt()
                                Column(modifier = Modifier.padding(bottom = 12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(domain.title.get(lang), style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                                        Text("$pct%", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = GoldChampagne)
                                    }
                                    Spacer(Modifier.height(5.dp))
                                    LinearProgressIndicator(
                                        progress = { mastery.coerceIn(0f, 1f) },
                                        modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(50.dp)),
                                        color = when {
                                            mastery >= 0.75f -> EmeraldSuccess
                                            mastery >= 0.5f -> ElectricBlue
                                            else -> VioletBright
                                        },
                                        trackColor = ObsidianOutline
                                    )
                                }
                            }
                        }
                    }

                    item {
                        VioletOutlinedButton(
                            text = Strings.switchProfile.get(lang),
                            onClick = onSwitchProfile,
                            icon = Icons.AutoMirrored.Filled.Logout,
                            accent = RoseAlert,
                            modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth(),
                            testTag = "profile_switch_button"
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(
    state: MainUiState,
    onBack: () -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onSoundChange: (Boolean) -> Unit,
    onHapticsChange: (Boolean) -> Unit,
    onHighContrastChange: (Boolean) -> Unit,
    onLargeTextChange: (Boolean) -> Unit,
    onMindfulReminderChange: (Boolean) -> Unit,
    onResetProgress: () -> Unit,
    onOpenAbout: () -> Unit
) {
    BackHandler(onBack = onBack)
    val s = state.settings
    val lang = s.language
    var showResetDialog by remember { mutableStateOf(false) }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            containerColor = ObsidianCard,
            title = { Text(Strings.resetConfirmTitle.get(lang), color = RoseAlert) },
            text = { Text(Strings.resetConfirmBody.get(lang), color = TextSecondary) },
            confirmButton = {
                TextButton(onClick = {
                    onResetProgress()
                    showResetDialog = false
                }) {
                    Text(Strings.confirmBtn.get(lang), color = RoseAlert)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text(Strings.cancelBtn.get(lang), color = ElectricBlue)
                }
            }
        )
    }

    ObsidianBackdrop(backgroundRes = R.drawable.img_world_map_bg) {
        Column(modifier = Modifier.fillMaxSize().navigationBarsPadding()) {
            GameTopBar(title = Strings.settingsTitle.get(lang), onBack = onBack)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(modifier = Modifier.widthIn(max = 580.dp).fillMaxWidth()) {
                    // Language & RTL/LTR Card
                    GlassCard(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp), borderColor = LuxuryGold.copy(alpha = 0.5f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Language, contentDescription = null, tint = GoldChampagne)
                            Spacer(Modifier.width(10.dp))
                            Text(Strings.languageSetting.get(lang), style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            listOf(
                                AppLanguage.ARABIC to "العربية (RTL)",
                                AppLanguage.ENGLISH to "English (LTR)"
                            ).forEach { (option, label) ->
                                val selected = lang == option
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { onLanguageChange(option) }
                                        .testTag("settings_lang_${option.code}"),
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (selected) RoyalViolet.copy(alpha = 0.4f) else ObsidianCard,
                                    border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) LuxuryGold else ObsidianOutline)
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) GoldChampagne else TextSecondary,
                                        modifier = Modifier.padding(vertical = 12.dp, horizontal = 10.dp)
                                    )
                                }
                            }
                        }
                    }

                    GlassCard(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
                        SettingSwitchRow(Strings.soundSetting.get(lang), s.soundEnabled, onSoundChange, "switch_sound")
                        SettingSwitchRow(Strings.hapticSetting.get(lang), s.hapticsEnabled, onHapticsChange, "switch_haptics")
                        SettingSwitchRow(Strings.highContrastSetting.get(lang), s.highContrast, onHighContrastChange, "switch_contrast")
                        SettingSwitchRow(Strings.largeTextSetting.get(lang), s.largeText, onLargeTextChange, "switch_large_text")
                        SettingSwitchRow(Strings.calmReminderSetting.get(lang), s.mindfulReminderEnabled, onMindfulReminderChange, "switch_reminder")
                    }

                    VioletOutlinedButton(
                        text = Strings.aboutGameNav.get(lang),
                        onClick = onOpenAbout,
                        icon = Icons.Default.Info,
                        accent = ElectricBlue,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "settings_about_button"
                    )
                    Spacer(Modifier.height(10.dp))
                    VioletOutlinedButton(
                        text = Strings.resetProgress.get(lang),
                        onClick = { showResetDialog = true },
                        icon = Icons.Default.DeleteOutline,
                        accent = RoseAlert,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "settings_reset_button"
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            color = TextPrimary,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = ObsidianDeep,
                checkedTrackColor = LuxuryGold,
                uncheckedThumbColor = TextSecondary,
                uncheckedTrackColor = ObsidianOutline
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
fun AboutScreen(
    language: AppLanguage,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    ObsidianBackdrop(backgroundRes = R.drawable.img_world_map_bg) {
        Column(modifier = Modifier.fillMaxSize().navigationBarsPadding()) {
            GameTopBar(title = Strings.aboutTitle.get(language), onBack = onBack)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(modifier = Modifier.widthIn(max = 580.dp).fillMaxWidth()) {
                    GlassCard(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp), borderColor = LuxuryGold.copy(alpha = 0.6f)) {
                        Text(Strings.appTitle.get(language), style = MaterialTheme.typography.headlineLarge, color = GoldChampagne)
                        Text("Package: com.smartplaymahn.game • v1.0", style = MaterialTheme.typography.labelSmall, color = ElectricBlue)
                        Spacer(Modifier.height(10.dp))
                        Text(Strings.aboutMission.get(language), style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                    }

                    InfoSectionCard(Strings.differentiationTitle.get(language), Strings.differentiationBody.get(language), Icons.Default.Psychology, VioletBright)
                    InfoSectionCard(Strings.privacyTitle.get(language), Strings.privacyBody.get(language), Icons.Default.Lock, EmeraldSuccess)
                    InfoSectionCard(Strings.githubTitle.get(language), Strings.githubBody.get(language), Icons.Default.Code, ElectricBlue)
                }
            }
        }
    }
}

@Composable
private fun InfoSectionCard(
    title: String,
    body: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color
) {
    GlassCard(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp), borderColor = accent.copy(alpha = 0.45f)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = accent)
            Spacer(Modifier.width(10.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, color = accent)
        }
        Spacer(Modifier.height(8.dp))
        Text(body, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
    }
}
