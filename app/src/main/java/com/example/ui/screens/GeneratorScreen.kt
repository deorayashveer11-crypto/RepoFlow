package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.CategoryGroup
import com.example.model.LineCountOption
import com.example.model.ShayariCategory
import com.example.model.ShayariItem
import com.example.model.ShayariStyle
import com.example.ui.GenerationUiState
import com.example.ui.GeneratorMode
import com.example.ui.ShayariAppUiState
import com.example.ui.components.FirebaseSampleNoticeBanner
import com.example.ui.components.GlowingGradientButton
import com.example.ui.components.LineCountSelectorRow
import com.example.ui.components.ShayariGlassCard
import com.example.ui.theme.BirthdayAccent
import com.example.ui.theme.GoldenGlow
import com.example.ui.theme.NeonPink
import com.example.ui.theme.PurpleGlow
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SisterAccent
import com.example.ui.theme.SoftCyan
import com.example.ui.theme.visualIdentity

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GeneratorScreen(
    uiState: ShayariAppUiState,
    onSetMode: (GeneratorMode) -> Unit,
    onSelectCategory: (ShayariCategory) -> Unit,
    onSelectStyle: (ShayariStyle) -> Unit,
    onSelectLineCount: (LineCountOption) -> Unit,
    onUpdatePersonName: (String) -> Unit,
    onUpdateCustomPrompt: (String) -> Unit,
    onGenerate: () -> Unit,
    onOpenSisterSpecial: () -> Unit,
    onOpenBirthdaySpecial: () -> Unit,
    onOpenChat: () -> Unit,
    onCopy: (ShayariItem) -> Unit,
    onShare: (ShayariItem) -> Unit,
    onToggleFavorite: (ShayariItem) -> Unit,
    onDownloadImage: (ShayariItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val bondCategories = ShayariCategory.entries.filter { it.group == CategoryGroup.BOND }
    val generalCategories = ShayariCategory.entries.filter { it.group == CategoryGroup.GENERAL }
    val sisterCategories = ShayariCategory.entries.filter { it.group == CategoryGroup.SISTER }
    val birthdayCategories = ShayariCategory.entries.filter { it.group == CategoryGroup.BIRTHDAY }
    val activeVisual = uiState.selectedCategory.visualIdentity()

    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 820.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "AI Shayari Studio 🌹",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Live Gemini Hinglish poetry across 32 colourful categories or your custom feelings",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Dedicated Studio Quick Switchers
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        StudioMiniChip(
                            label = "👧 Sister Studio",
                            accent = SisterAccent,
                            onClick = onOpenSisterSpecial
                        )
                    }
                    item {
                        StudioMiniChip(
                            label = "🎂 Birthday Studio",
                            accent = BirthdayAccent,
                            onClick = onOpenBirthdaySpecial
                        )
                    }
                    item {
                        StudioMiniChip(
                            label = "🤖 Ustad AI Chat",
                            accent = SoftCyan,
                            onClick = onOpenChat
                        )
                    }
                }
            }

            if (uiState.isSampleAiMode) {
                item { FirebaseSampleNoticeBanner() }
            }

            // Mode Switcher: Category vs Custom ("Apne Dil Ki Baat Likho...")
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ModeTogglePill(
                        title = "✨ All 32 Categories",
                        selected = uiState.generatorMode == GeneratorMode.CATEGORY,
                        onClick = { onSetMode(GeneratorMode.CATEGORY) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("mode_categories_tab")
                    )
                    ModeTogglePill(
                        title = "✍️ Custom Dil Ki Baat",
                        selected = uiState.generatorMode == GeneratorMode.CUSTOM,
                        onClick = { onSetMode(GeneratorMode.CUSTOM) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("mode_custom_tab")
                    )
                }
            }

            if (uiState.generatorMode == GeneratorMode.CATEGORY) {
                item {
                    CategorySectionBlock(
                        title = "🫂 Soul & Bestie Bonds (9 New)",
                        categories = bondCategories,
                        selected = uiState.selectedCategory,
                        onSelectCategory = onSelectCategory
                    )
                }
                item {
                    CategorySectionBlock(
                        title = "💫 Love, Life & Moods",
                        categories = generalCategories,
                        selected = uiState.selectedCategory,
                        onSelectCategory = onSelectCategory
                    )
                }
                item {
                    CategorySectionBlock(
                        title = "👧 Sister Specials",
                        categories = sisterCategories,
                        selected = uiState.selectedCategory,
                        onSelectCategory = onSelectCategory
                    )
                }
                item {
                    CategorySectionBlock(
                        title = "🎂 Birthday Specials",
                        categories = birthdayCategories,
                        selected = uiState.selectedCategory,
                        onSelectCategory = onSelectCategory
                    )
                }
            }

            // Style / Mood Selector
            item {
                Text(
                    text = "Shayari Style / Tone",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ShayariStyle.entries.forEach { style ->
                        val isSelected = style == uiState.selectedStyle
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onSelectStyle(style) }
                                .testTag("style_chip_${style.id}"),
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSelected) NeonPink.copy(alpha = 0.24f)
                            else MaterialTheme.colorScheme.surface.copy(alpha = 0.65f),
                            border = BorderStroke(
                                if (isSelected) 1.6.dp else 1.dp,
                                if (isSelected) NeonPink else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(text = style.emoji, fontSize = 15.sp)
                                Text(
                                    text = style.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (isSelected) MaterialTheme.colorScheme.onSurface
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Person's Name Input
            item {
                OutlinedTextField(
                    value = uiState.personName,
                    onValueChange = onUpdatePersonName,
                    label = { Text("Person's Name (Optional)") },
                    placeholder = { Text("e.g., Riya, Kabir, Aarav...") },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = activeVisual.gradientEnd,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        focusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.65f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("person_name_input")
                )
            }

            // Custom Input ("Apne Dil Ki Baat Likho...")
            item {
                Text(
                    text = if (uiState.generatorMode == GeneratorMode.CUSTOM)
                        "Apne Dil Ki Baat Likho..."
                    else
                        "Custom Feelings / Occasion (Optional)",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = uiState.customPrompt,
                    onValueChange = onUpdateCustomPrompt,
                    placeholder = {
                        Text(
                            text = stringResource(R.string.custom_input_hint) + " (e.g., school yaadein, baarish, dosti)",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    minLines = if (uiState.generatorMode == GeneratorMode.CUSTOM) 3 else 2,
                    maxLines = 5,
                    shape = RoundedCornerShape(20.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonPink,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        focusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.65f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_prompt_input")
                )
            }

            // Length Selector (2, 4, 8 Lines)
            item {
                Text(
                    text = "Shayari Length",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(8.dp))
                LineCountSelectorRow(
                    selected = uiState.selectedLineCount,
                    onSelect = onSelectLineCount,
                    accentColor = activeVisual.accent
                )
            }

            // Large Colourful Generate CTA
            item {
                val isLoading = uiState.generatorState is GenerationUiState.Loading
                GlowingGradientButton(
                    text = if (uiState.generatorMode == GeneratorMode.CUSTOM)
                        "Generate Custom AI Shayari ✨"
                    else
                        "Generate ${uiState.selectedCategory.emoji} ${uiState.selectedCategory.title}",
                    isLoading = isLoading,
                    onClick = onGenerate,
                    gradientColors = if (uiState.generatorMode == GeneratorMode.CUSTOM) {
                        listOf(RoyalPurple, NeonPink, GoldenGlow)
                    } else {
                        listOf(activeVisual.gradientStart, activeVisual.gradientEnd, NeonPink)
                    },
                    modifier = Modifier.testTag("generate_shayari_button")
                )
            }

            // Animated Result / Error Display
            item {
                when (val state = uiState.generatorState) {
                    is GenerationUiState.Idle -> {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.62f),
                            border = BorderStroke(1.dp, activeVisual.accent.copy(alpha = 0.35f))
                        ) {
                            Text(
                                text = "Choose a colourful category, style, optional name, or write your dil ki baat above and tap Generate for fresh AI poetry!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(18.dp)
                            )
                        }
                    }
                    is GenerationUiState.Loading -> Unit
                    is GenerationUiState.Error -> {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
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
                        AnimatedVisibility(
                            visible = true,
                            enter = fadeIn() + slideInVertically { it / 4 }
                        ) {
                            ShayariGlassCard(
                                item = state.item,
                                onCopy = { onCopy(state.item) },
                                onShare = { onShare(state.item) },
                                onToggleFavorite = { onToggleFavorite(state.item) },
                                onDownloadImage = { onDownloadImage(state.item) },
                                onRegenerate = onGenerate,
                                accentColor = activeVisual.gradientStart,
                                secondaryAccent = activeVisual.gradientEnd
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StudioMiniChip(
    label: String,
    accent: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(50),
        color = accent.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.5f))
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CategorySectionBlock(
    title: String,
    categories: List<ShayariCategory>,
    selected: ShayariCategory,
    onSelectCategory: (ShayariCategory) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categories.forEach { category ->
                val isSelected = category == selected
                val visual = category.visualIdentity()
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onSelectCategory(category) }
                        .testTag("cat_chip_${category.id}"),
                    shape = RoundedCornerShape(16.dp),
                    color = Color.Transparent,
                    border = BorderStroke(
                        width = if (isSelected) 1.8.dp else 1.dp,
                        color = if (isSelected) Color.White else visual.gradientStart.copy(alpha = 0.45f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .background(
                                if (isSelected) {
                                    Brush.linearGradient(listOf(visual.gradientStart, visual.gradientEnd))
                                } else {
                                    Brush.linearGradient(
                                        listOf(
                                            MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                                        )
                                    )
                                }
                            )
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(text = category.emoji, fontSize = 15.sp)
                        Text(
                            text = category.title,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (category.isNewTopic) {
                            Text(
                                text = "NEW",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (isSelected) GoldenGlow else visual.accent
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ModeTogglePill(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = Color.Transparent,
        border = BorderStroke(
            1.3.dp,
            if (selected) NeonPink else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    if (selected) Brush.horizontalGradient(listOf(RoyalPurple.copy(alpha = 0.85f), NeonPink.copy(alpha = 0.85f)))
                    else Brush.horizontalGradient(
                        listOf(
                            MaterialTheme.colorScheme.surface.copy(alpha = 0.65f),
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
