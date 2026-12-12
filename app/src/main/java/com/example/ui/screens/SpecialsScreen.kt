package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.BirthdayShayariType
import com.example.model.LineCountOption
import com.example.model.ShayariItem
import com.example.model.SisterRole
import com.example.model.SisterShayariType
import com.example.ui.GenerationUiState
import com.example.ui.ShayariAppUiState
import com.example.ui.SpecialSectionTab
import com.example.ui.components.FirebaseSampleNoticeBanner
import com.example.ui.components.GlowingGradientButton
import com.example.ui.components.LineCountSelectorRow
import com.example.ui.components.ShayariGlassCard
import com.example.ui.theme.BirthdayAccent
import com.example.ui.theme.PinkGlow
import com.example.ui.theme.PurpleGlow
import com.example.ui.theme.SisterAccent

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SpecialsScreen(
    uiState: ShayariAppUiState,
    onSelectTab: (SpecialSectionTab) -> Unit,
    // Sister callbacks
    onUpdateSisterName: (String) -> Unit,
    onSelectSisterRole: (SisterRole) -> Unit,
    onSelectSisterType: (SisterShayariType) -> Unit,
    onUpdateSisterFeelings: (String) -> Unit,
    onSelectSisterLines: (LineCountOption) -> Unit,
    onGenerateSister: () -> Unit,
    // Birthday callbacks
    onUpdateBirthdayName: (String) -> Unit,
    onSelectBirthdayType: (BirthdayShayariType) -> Unit,
    onUpdateBirthdayFeelings: (String) -> Unit,
    onSelectBirthdayLines: (LineCountOption) -> Unit,
    onGenerateBirthday: () -> Unit,
    // Card actions
    onCopy: (ShayariItem) -> Unit,
    onShare: (ShayariItem) -> Unit,
    onToggleFavorite: (ShayariItem) -> Unit,
    onDownloadImage: (ShayariItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val isSister = uiState.activeSpecialTab == SpecialSectionTab.SISTER

    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 820.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
        // Top Segmented Switcher
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SpecialTabPill(
                    title = "👧 Sister Special",
                    selected = isSister,
                    accent = SisterAccent,
                    onClick = { onSelectTab(SpecialSectionTab.SISTER) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tab_sister_special")
                )
                SpecialTabPill(
                    title = "🎂 Birthday Special",
                    selected = !isSister,
                    accent = BirthdayAccent,
                    onClick = { onSelectTab(SpecialSectionTab.BIRTHDAY) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tab_birthday_special")
                )
            }
        }

        if (uiState.isSampleAiMode) {
            item { FirebaseSampleNoticeBanner() }
        }

        if (isSister) {
            // SISTER SPECIAL GENERATOR (Pink Theme)
            item {
                SpecialHeaderHero(
                    imageRes = R.drawable.img_sister_banner,
                    badge = "💖 Pure Sibling Love & Respect Only",
                    title = "Sister Shayari Generator",
                    subtitle = "Heart-touching, emotional, funny, Badi/Chhoti Behen, Rakhi & Married Sister Shayari",
                    accentColor = SisterAccent,
                    overlay = listOf(Color(0xEB3B0B2E), Color(0xBA4E123E), Color(0x4D4E123E))
                )
            }

            // Sister's Name
            item {
                OutlinedTextField(
                    value = uiState.sisterName,
                    onValueChange = onUpdateSisterName,
                    label = { Text("Sister's Name (Optional)") },
                    placeholder = { Text("e.g., Priya Didi, Ananya...") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SisterAccent,
                        unfocusedBorderColor = SisterAccent.copy(alpha = 0.45f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sister_name_input")
                )
            }

            // Badi Behen vs Chhoti Behen
            item {
                Text(
                    text = "Choose Sister Role",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SisterRole.entries.forEach { role ->
                        val selected = role == uiState.sisterRole
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onSelectSisterRole(role) }
                                .testTag("sister_role_${role.name.lowercase()}"),
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) SisterAccent.copy(alpha = 0.24f)
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            border = BorderStroke(
                                if (selected) 1.5.dp else 1.dp,
                                if (selected) SisterAccent else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                            )
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "${role.emoji} ${role.label}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) SisterAccent else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // All 11 Sister Shayari Types
            item {
                Text(
                    text = "Sister Shayari Mood (11 Specials)",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SisterShayariType.entries.forEach { type ->
                        val selected = type == uiState.sisterType
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onSelectSisterType(type) }
                                .testTag("sister_type_${type.id}"),
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) SisterAccent.copy(alpha = 0.24f)
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            border = BorderStroke(
                                if (selected) 1.5.dp else 1.dp,
                                if (selected) SisterAccent else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(text = type.emoji, fontSize = 15.sp)
                                Text(
                                    text = type.title,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) MaterialTheme.colorScheme.onSurface
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Personal Feelings
            item {
                OutlinedTextField(
                    value = uiState.sisterFeelings,
                    onValueChange = onUpdateSisterFeelings,
                    label = { Text("Your Feelings / Memory (Optional)") },
                    placeholder = { Text("e.g., Bachpan ki ladai, hamesha saath dene ke liye thanks...") },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SisterAccent,
                        unfocusedBorderColor = SisterAccent.copy(alpha = 0.45f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sister_feelings_input")
                )
            }

            // Line count
            item {
                LineCountSelectorRow(
                    selected = uiState.sisterLineCount,
                    onSelect = onSelectSisterLines,
                    accentColor = SisterAccent
                )
            }

            // Generate Sister CTA
            item {
                GlowingGradientButton(
                    text = "Generate Sister Shayari 💖",
                    isLoading = uiState.sisterState is GenerationUiState.Loading,
                    onClick = onGenerateSister,
                    gradientColors = listOf(SisterAccent, PinkGlow),
                    modifier = Modifier.testTag("generate_sister_button")
                )
            }

            // Sister Output
            item {
                SpecialResultSection(
                    state = uiState.sisterState,
                    emptyHint = "Enter your sister's name or choose a Sister mood above to generate pure, respectful sibling Shayari.",
                    accentColor = SisterAccent,
                    secondaryAccent = PinkGlow,
                    onRegenerate = onGenerateSister,
                    onCopy = onCopy,
                    onShare = onShare,
                    onToggleFavorite = onToggleFavorite,
                    onDownloadImage = onDownloadImage
                )
            }
        } else {
            // BIRTHDAY SPECIAL GENERATOR (Celebration Theme, Gender-Neutral)
            item {
                SpecialHeaderHero(
                    imageRes = R.drawable.img_birthday_banner,
                    badge = "🎂 Universal • For Everyone",
                    title = "Birthday Shayari Studio",
                    subtitle = "Heart-touching, funny, emotional & unique Hinglish birthday wishes for anyone",
                    accentColor = BirthdayAccent,
                    overlay = listOf(Color(0xEB220A3D), Color(0xBA3B1366), Color(0x4D3B1366))
                )
            }

            // Person's Name
            item {
                OutlinedTextField(
                    value = uiState.birthdayName,
                    onValueChange = onUpdateBirthdayName,
                    label = { Text("Person's Name (Optional)") },
                    placeholder = { Text("e.g., Rohan, Meera, Kabir...") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BirthdayAccent,
                        unfocusedBorderColor = BirthdayAccent.copy(alpha = 0.45f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("birthday_name_input")
                )
            }

            // All 11 Birthday Types
            item {
                Text(
                    text = "Birthday Shayari Style (11 Specials)",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BirthdayShayariType.entries.forEach { type ->
                        val selected = type == uiState.birthdayType
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onSelectBirthdayType(type) }
                                .testTag("birthday_type_${type.id}"),
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) BirthdayAccent.copy(alpha = 0.22f)
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            border = BorderStroke(
                                if (selected) 1.5.dp else 1.dp,
                                if (selected) BirthdayAccent else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(text = type.emoji, fontSize = 15.sp)
                                Text(
                                    text = type.title,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) MaterialTheme.colorScheme.onSurface
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Birthday Message / Feelings
            item {
                OutlinedTextField(
                    value = uiState.birthdayFeelings,
                    onValueChange = onUpdateBirthdayFeelings,
                    label = { Text("Your Birthday Message / Feelings (Optional)") },
                    placeholder = { Text("e.g., Hamesha khush raho, party pending hai...") },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BirthdayAccent,
                        unfocusedBorderColor = BirthdayAccent.copy(alpha = 0.45f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("birthday_feelings_input")
                )
            }

            // Line Count
            item {
                LineCountSelectorRow(
                    selected = uiState.birthdayLineCount,
                    onSelect = onSelectBirthdayLines,
                    accentColor = BirthdayAccent
                )
            }

            // Generate Birthday CTA
            item {
                GlowingGradientButton(
                    text = "Generate Birthday Shayari 🎉",
                    isLoading = uiState.birthdayState is GenerationUiState.Loading,
                    onClick = onGenerateBirthday,
                    gradientColors = listOf(PurpleGlow, BirthdayAccent),
                    modifier = Modifier.testTag("generate_birthday_button")
                )
            }

            // Birthday Output
            item {
                SpecialResultSection(
                    state = uiState.birthdayState,
                    emptyHint = "Enter any name and choose a birthday style above to create a personalized celebration Shayari.",
                    accentColor = BirthdayAccent,
                    secondaryAccent = PurpleGlow,
                    onRegenerate = onGenerateBirthday,
                    onCopy = onCopy,
                    onShare = onShare,
                    onToggleFavorite = onToggleFavorite,
                    onDownloadImage = onDownloadImage
                )
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun SpecialTabPill(
    title: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(50.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = if (selected) accent.copy(alpha = 0.24f)
        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        border = BorderStroke(
            if (selected) 1.5.dp else 1.dp,
            if (selected) accent else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
        )
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SpecialHeaderHero(
    imageRes: Int,
    badge: String,
    title: String,
    subtitle: String,
    accentColor: Color,
    overlay: List<Color>
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .border(1.2.dp, accentColor.copy(alpha = 0.5f), RoundedCornerShape(22.dp))
    ) {
        Image(
            painter = painterResource(id = imageRes),
            contentDescription = title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize()
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(Brush.horizontalGradient(overlay))
        )
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = accentColor.copy(alpha = 0.22f)
            ) {
                Text(
                    text = badge,
                    style = MaterialTheme.typography.labelMedium,
                    color = accentColor,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFEDE4FA)
            )
        }
    }
}

@Composable
private fun SpecialResultSection(
    state: GenerationUiState,
    emptyHint: String,
    accentColor: Color,
    secondaryAccent: Color,
    onRegenerate: () -> Unit,
    onCopy: (ShayariItem) -> Unit,
    onShare: (ShayariItem) -> Unit,
    onToggleFavorite: (ShayariItem) -> Unit,
    onDownloadImage: (ShayariItem) -> Unit
) {
    when (state) {
        is GenerationUiState.Idle -> {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
            ) {
                Text(
                    text = emptyHint,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
        is GenerationUiState.Loading -> Unit
        is GenerationUiState.Error -> {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.errorContainer
            ) {
                Text(
                    text = state.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
        is GenerationUiState.Success -> {
            ShayariGlassCard(
                item = state.item,
                onCopy = { onCopy(state.item) },
                onShare = { onShare(state.item) },
                onToggleFavorite = { onToggleFavorite(state.item) },
                onDownloadImage = { onDownloadImage(state.item) },
                onRegenerate = onRegenerate,
                accentColor = accentColor,
                secondaryAccent = secondaryAccent
            )
        }
    }
}
