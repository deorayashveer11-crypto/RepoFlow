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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.CategoryGroup
import com.example.model.ShayariCategory
import com.example.model.ShayariItem
import com.example.ui.ShayariAppUiState
import com.example.ui.components.AnimatedCrownLogo
import com.example.ui.components.CategoryGradientCard
import com.example.ui.components.FirebaseSampleNoticeBanner
import com.example.ui.components.GlowingGradientButton
import com.example.ui.components.ShayariGlassCard
import com.example.ui.theme.BirthdayAccent
import com.example.ui.theme.CatBirthdayEnd
import com.example.ui.theme.CatBirthdayStart
import com.example.ui.theme.CatFriendEnd
import com.example.ui.theme.CatFriendStart
import com.example.ui.theme.CatSisterEnd
import com.example.ui.theme.CatSisterStart
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.GoldRoyal
import com.example.ui.theme.GoldenGlow
import com.example.ui.theme.NeonPink
import com.example.ui.theme.PinkGlow
import com.example.ui.theme.PurpleGlow
import com.example.ui.theme.RoseGold
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SisterAccent
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SoftCyan
import com.example.ui.theme.visualAccentForCategoryTitle

@Composable
fun HomeScreen(
    uiState: ShayariAppUiState,
    onToggleTheme: () -> Unit,
    onUpdateSearch: (String) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenCategories: () -> Unit,
    onOpenGenerator: (ShayariCategory?) -> Unit,
    onOpenSisterSpecial: () -> Unit,
    onOpenBirthdaySpecial: () -> Unit,
    onOpenChat: () -> Unit,
    onOpenFavorites: () -> Unit,
    onCopy: (ShayariItem) -> Unit,
    onShare: (ShayariItem) -> Unit,
    onToggleFavorite: (ShayariItem) -> Unit,
    onDownloadImage: (ShayariItem) -> Unit,
    onRetryDaily: () -> Unit,
    modifier: Modifier = Modifier
) {
    val popularCategories = ShayariCategory.entries.filter { it.isPopular }
    val newBondCategories = ShayariCategory.entries.filter { it.group == CategoryGroup.BOND }

    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 880.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // 1. Top Brand Header with Animated App Logo
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AnimatedCrownLogo(size = 54.dp)
                        Column {
                            Text(
                                text = stringResource(R.string.hero_title),
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.7.sp
                                ),
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = stringResource(R.string.hero_tagline),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IconButton(
                            onClick = onOpenChat,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.75f))
                                .border(1.dp, SoftCyan.copy(alpha = 0.5f), CircleShape)
                                .testTag("home_chat_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ChatBubble,
                                contentDescription = "Open Ustad AI Chat",
                                tint = SoftCyan
                            )
                        }
                        IconButton(
                            onClick = onToggleTheme,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.75f))
                                .border(1.dp, GoldenGlow.copy(alpha = 0.5f), CircleShape)
                                .testTag("theme_toggle_button")
                        ) {
                            Icon(
                                imageVector = if (uiState.isDarkTheme) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                                contentDescription = "Toggle Dark or Light theme",
                                tint = GoldenGlow
                            )
                        }
                    }
                }
            }

            // 2. Stylish Search Bar
            item {
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = onUpdateSearch,
                    placeholder = {
                        Text("Search 32 Shayari categories, feelings or names...")
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = "Search Shayari",
                            tint = NeonPink
                        )
                    },
                    trailingIcon = {
                        IconButton(
                            onClick = onOpenSearch,
                            modifier = Modifier.testTag("home_search_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "Browse matching categories",
                                tint = SoftCyan
                            )
                        }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { onOpenSearch() }),
                    shape = RoundedCornerShape(22.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonPink,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
                        focusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.82f),
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.66f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_search_input")
                )
            }

            // 3. Premium Welcome Banner + Large Colourful Generate CTA
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(
                            elevation = 18.dp,
                            shape = RoundedCornerShape(28.dp),
                            ambientColor = RoyalPurple.copy(alpha = 0.45f),
                            spotColor = NeonPink.copy(alpha = 0.45f)
                        )
                        .clip(RoundedCornerShape(28.dp))
                        .border(
                            width = 1.5.dp,
                            brush = Brush.linearGradient(
                                listOf(RoyalPurple, NeonPink, GoldenGlow, SoftCyan)
                            ),
                            shape = RoundedCornerShape(28.dp)
                        )
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_banner),
                        contentDescription = "Shayari King AI Royal Welcome Banner",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize()
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        Color(0xE8130A30),
                                        Color(0xCC2A1154),
                                        Color(0xA64E1148)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier.padding(22.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = GoldenGlow.copy(alpha = 0.22f),
                                border = BorderStroke(1.dp, GoldenGlow.copy(alpha = 0.6f))
                            ) {
                                Text(
                                    text = "✍️ Shayari King AI  •  @yash_bro1964",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = GoldenGlow,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                )
                            }
                        }
                        Text(
                            text = "Apne Dil Ki Baat Ko\nKhubsurat Shayari Banao",
                            style = MaterialTheme.typography.displaySmall.copy(
                                fontSize = 25.sp,
                                lineHeight = 32.sp
                            ),
                            color = Color.White
                        )
                        Text(
                            text = "2, 4 & 8-Line Hinglish Poetry • 32 Colourful Topics • Instant Image Cards",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFE7DAFF)
                        )
                        GlowingGradientButton(
                            text = "Generate Shayari ✨",
                            onClick = { onOpenGenerator(null) },
                            gradientColors = listOf(RoyalPurple, NeonPink, GoldenGlow),
                            modifier = Modifier.testTag("hero_generate_button")
                        )
                    }
                }
            }

            if (uiState.isSampleAiMode) {
                item { FirebaseSampleNoticeBanner() }
            }

            // 4. Quick Studios Row (Sister, Birthday, Ustad AI Chat)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickStudioMiniCard(
                        emoji = "👧",
                        title = "Sister\nStudio",
                        colors = listOf(CatSisterStart, CatSisterEnd),
                        onClick = onOpenSisterSpecial,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_sister_banner")
                    )
                    QuickStudioMiniCard(
                        emoji = "🎂",
                        title = "Birthday\nStudio",
                        colors = listOf(CatBirthdayStart, CatBirthdayEnd),
                        onClick = onOpenBirthdaySpecial,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_birthday_banner")
                    )
                    QuickStudioMiniCard(
                        emoji = "🤖",
                        title = "Ustad AI\nChat",
                        colors = listOf(CatFriendStart, ElectricViolet),
                        onClick = onOpenChat,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_ustad_card")
                    )
                }
            }

            // 5. Daily Shayari Card
            if (uiState.dailyShayari != null) {
                val daily = uiState.dailyShayari
                item {
                    SectionHeader(
                        title = "🌟 Daily AI Shayari",
                        actionLabel = "Create New",
                        onAction = { onOpenGenerator(ShayariCategory.LIFE) }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    ShayariGlassCard(
                        item = daily,
                        onCopy = { onCopy(daily) },
                        onShare = { onShare(daily) },
                        onToggleFavorite = { onToggleFavorite(daily) },
                        onDownloadImage = { onDownloadImage(daily) },
                        accentColor = GoldenGlow,
                        secondaryAccent = NeonPink
                    )
                }
            } else if (uiState.isDailyLoading) {
                item {
                    SectionHeader(
                        title = "🌟 Daily AI Shayari",
                        actionLabel = "Generating...",
                        onAction = {}
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                        border = BorderStroke(1.dp, GoldenGlow.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier.padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = GoldenGlow
                            )
                            Text(
                                text = "Writing today's fresh AI Hinglish Shayari...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else if (uiState.dailyShayariError != null) {
                item {
                    SectionHeader(
                        title = "🌟 Daily AI Shayari",
                        actionLabel = "Retry",
                        onAction = onRetryDaily
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = uiState.dailyShayariError,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = onRetryDaily) {
                                Text("Retry", color = NeonPink)
                            }
                        }
                    }
                }
            }

            // 6. Popular Categories (Colourful Gradient Cards)
            item {
                SectionHeader(
                    title = "🔥 Popular Categories",
                    actionLabel = "All 32 →",
                    onAction = onOpenCategories
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(popularCategories, key = { it.id }) { cat ->
                        CategoryGradientCard(
                            category = cat,
                            onClick = { onOpenGenerator(cat) },
                            modifier = Modifier
                                .width(156.dp)
                                .testTag("popular_cat_${cat.id}")
                        )
                    }
                }
            }

            // 7. 9 New Soul & Bestie Topics
            item {
                SectionHeader(
                    title = "🫂 Soul & Bestie Specials",
                    actionLabel = "Explore All",
                    onAction = onOpenCategories
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(newBondCategories, key = { "new_${it.id}" }) { cat ->
                        CategoryGradientCard(
                            category = cat,
                            onClick = { onOpenGenerator(cat) },
                            modifier = Modifier
                                .width(164.dp)
                                .testTag("home_new_cat_${cat.id}")
                        )
                    }
                }
            }

            // 8. Recently Generated Shayari
            if (uiState.historyShayari.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = "🕒 Recently Generated",
                        actionLabel = "View History",
                        onAction = onOpenFavorites
                    )
                }
                items(uiState.historyShayari.take(2), key = { "recent_${it.id}" }) { item ->
                    val visual = visualAccentForCategoryTitle(item.categoryTitle)
                    ShayariGlassCard(
                        item = item,
                        onCopy = { onCopy(item) },
                        onShare = { onShare(item) },
                        onToggleFavorite = { onToggleFavorite(item) },
                        onDownloadImage = { onDownloadImage(item) },
                        accentColor = visual.gradientStart,
                        secondaryAccent = visual.gradientEnd
                    )
                }
            }

            // 9. Favorite Shayari Preview
            item {
                SectionHeader(
                    title = "❤️ Favorite Shayari (${uiState.favoriteShayari.size})",
                    actionLabel = "See All",
                    onAction = onOpenFavorites
                )
            }
            if (uiState.favoriteShayari.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.65f),
                        border = BorderStroke(1.dp, NeonPink.copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier.padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Favorite,
                                contentDescription = null,
                                tint = NeonPink
                            )
                            Text(
                                text = "Tap Save ❤️ on any Shayari card to build your personal Favorites collection.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(uiState.favoriteShayari.take(2), key = { "fav_${it.id}" }) { item ->
                    ShayariGlassCard(
                        item = item,
                        onCopy = { onCopy(item) },
                        onShare = { onShare(item) },
                        onToggleFavorite = { onToggleFavorite(item) },
                        onDownloadImage = { onDownloadImage(item) },
                        accentColor = NeonPink,
                        secondaryAccent = RoseGold
                    )
                }
            }

            // 10. Trending Shayari Section
            item {
                SectionHeader(
                    title = "📈 Trending Shayari",
                    actionLabel = "Generate",
                    onAction = { onOpenGenerator(null) }
                )
            }
            items(uiState.trendingShayari, key = { it.id }) { item ->
                val visual = visualAccentForCategoryTitle(item.categoryTitle)
                ShayariGlassCard(
                    item = item,
                    onCopy = { onCopy(item) },
                    onShare = { onShare(item) },
                    onToggleFavorite = { onToggleFavorite(item) },
                    onDownloadImage = { onDownloadImage(item) },
                    accentColor = visual.gradientStart,
                    secondaryAccent = visual.gradientEnd
                )
            }
        }
    }
}

@Composable
private fun QuickStudioMiniCard(
    emoji: String,
    title: String,
    colors: List<Color>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .shadow(
                elevation = 10.dp,
                shape = RoundedCornerShape(22.dp),
                ambientColor = colors.first().copy(alpha = 0.4f)
            )
            .clip(RoundedCornerShape(22.dp))
            .background(Brush.linearGradient(colors))
            .border(1.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 14.dp)
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(6.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(text = emoji, fontSize = 22.sp)
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    lineHeight = 17.sp
                ),
                color = Color.White
            )
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    actionLabel: String,
    onAction: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground
        )
        if (actionLabel.isNotBlank()) {
            TextButton(onClick = onAction) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = SoftCyan
                )
            }
        }
    }
}
