package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.example.data.local.PlayerProfileEntity
import com.example.domain.model.AgeGroup
import com.example.ui.components.AnimatedAstrolabeOrb
import com.example.ui.components.GameTopBar
import com.example.ui.components.GlassCard
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.LocalArtworkImage
import com.example.ui.components.ObsidianBackdrop
import com.example.ui.components.VioletOutlinedButton
import com.example.ui.theme.ElectricBlue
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
fun SplashScreen(
    language: AppLanguage,
    onToggleLanguage: () -> Unit,
    onEnter: () -> Unit
) {
    var revealed by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { revealed = true }

    ObsidianBackdrop(backgroundRes = R.drawable.img_hero_cosmos) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50.dp),
                    color = ObsidianCard.copy(alpha = 0.8f),
                    border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.CloudOff,
                            contentDescription = null,
                            tint = ElectricBlue,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = Strings.offlineBadge.get(language),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextPrimary
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(50.dp),
                    color = ObsidianCard.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, LuxuryGold.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50.dp))
                        .clickable(onClick = onToggleLanguage)
                        .testTag("splash_language_toggle")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Language,
                            contentDescription = "Switch Language",
                            tint = GoldChampagne,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (language == AppLanguage.ARABIC) "EN" else "عربي",
                            style = MaterialTheme.typography.labelLarge,
                            color = GoldChampagne
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = revealed,
                enter = fadeIn() + slideInVertically { it / 4 }
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    AnimatedAstrolabeOrb(size = 210.dp)
                    Spacer(Modifier.height(24.dp))
                    Text(
                        text = Strings.appTitle.get(language),
                        style = MaterialTheme.typography.displayLarge,
                        color = GoldChampagne,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = Strings.appSubtitle.get(language),
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = Strings.heroTagline.get(language),
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.widthIn(max = 360.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                GoldPrimaryButton(
                    text = Strings.enterWorld.get(language),
                    onClick = onEnter,
                    icon = Icons.Default.PlayArrow,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "splash_enter_button"
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "v1.0 • Kotlin & Jetpack Compose • com.smartplaymahn.game",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun AuthScreen(
    language: AppLanguage,
    existingProfiles: List<PlayerProfileEntity>,
    onContinueNew: (name: String, handle: String, isGuest: Boolean) -> Unit,
    onSelectExisting: (profileId: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var handle by remember { mutableStateOf("") }

    ObsidianBackdrop(backgroundRes = R.drawable.img_world_map_bg) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(modifier = Modifier.widthIn(max = 520.dp).fillMaxWidth()) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    LocalArtworkImage(
                        resId = R.drawable.img_seeker_avatar,
                        contentDescription = Strings.authTitle.get(language),
                        modifier = Modifier
                            .size(104.dp)
                            .clip(CircleShape)
                    )
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    text = Strings.authTitle.get(language),
                    style = MaterialTheme.typography.displayMedium,
                    color = GoldChampagne,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = Strings.authSubtitle.get(language),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(24.dp))

                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = RoyalViolet.copy(alpha = 0.55f)
                ) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text(Strings.playerNameLabel.get(language)) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_name_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = LuxuryGold,
                            unfocusedBorderColor = ObsidianOutline,
                            focusedLabelColor = GoldChampagne,
                            cursorColor = LuxuryGold,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = handle,
                        onValueChange = { handle = it },
                        label = { Text(Strings.emailOrHandleLabel.get(language)) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_handle_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElectricBlue,
                            unfocusedBorderColor = ObsidianOutline,
                            focusedLabelColor = ElectricBlue,
                            cursorColor = ElectricBlue,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )
                    Spacer(Modifier.height(18.dp))
                    GoldPrimaryButton(
                        text = Strings.createOrLogin.get(language),
                        onClick = { onContinueNew(name, handle, false) },
                        icon = Icons.Default.AutoAwesome,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "auth_submit_button"
                    )
                    Spacer(Modifier.height(10.dp))
                    VioletOutlinedButton(
                        text = Strings.continueGuest.get(language),
                        onClick = { onContinueNew(Strings.guestName.get(language), "guest", true) },
                        icon = Icons.Default.PersonOutline,
                        accent = ElectricBlue,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "auth_guest_button"
                    )
                }

                if (existingProfiles.isNotEmpty()) {
                    Spacer(Modifier.height(22.dp))
                    Text(
                        text = if (language == AppLanguage.ARABIC) "الملفات المحفوظة محلياً" else "Saved Local Profiles",
                        style = MaterialTheme.typography.titleMedium,
                        color = GoldChampagne
                    )
                    Spacer(Modifier.height(10.dp))
                    existingProfiles.forEach { profile ->
                        GlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp)
                                .testTag("profile_item_${profile.id}"),
                            borderColor = ElectricBlue.copy(alpha = 0.4f),
                            onClick = { onSelectExisting(profile.id) }
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.AccountCircle,
                                    contentDescription = null,
                                    tint = ElectricBlue,
                                    modifier = Modifier.size(38.dp)
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = profile.displayName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "${AgeGroup.fromId(profile.ageGroupId).label.get(language)} • ${profile.totalScore} pts",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = null,
                                    tint = LuxuryGold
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
fun AgeSelectScreen(
    language: AppLanguage,
    initialAgeGroup: AgeGroup,
    onBack: () -> Unit,
    onConfirm: (AgeGroup) -> Unit
) {
    BackHandler(onBack = onBack)
    var selected by remember { mutableStateOf(initialAgeGroup) }

    ObsidianBackdrop(backgroundRes = R.drawable.img_world_map_bg) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            GameTopBar(
                title = Strings.ageTitle.get(language),
                onBack = onBack
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(modifier = Modifier.widthIn(max = 540.dp).fillMaxWidth()) {
                    Text(
                        text = Strings.ageSubtitle.get(language),
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    Spacer(Modifier.height(18.dp))

                    AgeGroup.entries.forEach { group ->
                        val isSelected = selected == group
                        val border = if (isSelected) LuxuryGold else ObsidianOutline
                        val bg = if (isSelected) RoyalViolet.copy(alpha = 0.24f) else ObsidianCard.copy(alpha = 0.88f)
                        GlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp)
                                .testTag("age_card_${group.id}"),
                            borderColor = border,
                            backgroundColor = bg,
                            onClick = { selected = group }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(
                                            if (isSelected) LuxuryGold.copy(alpha = 0.2f)
                                            else ElectricBlue.copy(alpha = 0.14f)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = group.ageRange,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = if (isSelected) GoldChampagne else ElectricBlue
                                    )
                                }
                                Spacer(Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = group.label.get(language),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = group.description.get(language),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Selected",
                                        tint = LuxuryGold,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ObsidianDeep.copy(alpha = 0.9f))
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                GoldPrimaryButton(
                    text = Strings.confirmBtn.get(language),
                    onClick = { onConfirm(selected) },
                    modifier = Modifier.widthIn(max = 520.dp).fillMaxWidth(),
                    testTag = "age_confirm_button"
                )
            }
        }
    }
}
