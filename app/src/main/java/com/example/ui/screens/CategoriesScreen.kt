package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CategoryGroup
import com.example.model.ShayariCategory
import com.example.ui.ShayariAppUiState
import com.example.ui.components.CategoryGradientCard
import com.example.ui.theme.CatBirthdayEnd
import com.example.ui.theme.CatBirthdayStart
import com.example.ui.theme.CatSisterEnd
import com.example.ui.theme.CatSisterStart
import com.example.ui.theme.NeonPink
import com.example.ui.theme.PurpleGlow

@Composable
fun CategoriesScreen(
    uiState: ShayariAppUiState,
    onUpdateSearch: (String) -> Unit,
    onSelectCategory: (ShayariCategory) -> Unit,
    onOpenSisterSpecial: () -> Unit,
    onOpenBirthdaySpecial: () -> Unit,
    modifier: Modifier = Modifier
) {
    val q = uiState.searchQuery.trim().lowercase()
    val matching = ShayariCategory.entries.filter {
        q.isEmpty() || it.title.lowercase().contains(q)
    }

    val bondList = matching.filter { it.group == CategoryGroup.BOND }
    val generalList = matching.filter { it.group == CategoryGroup.GENERAL }
    val sisterList = matching.filter { it.group == CategoryGroup.SISTER }
    val birthdayList = matching.filter { it.group == CategoryGroup.BIRTHDAY }

    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        val columns = when {
            maxWidth >= 840.dp -> 4
            maxWidth >= 580.dp -> 3
            else -> 2
        }

        LazyColumn(
            modifier = Modifier
                .widthIn(max = 920.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Shayari Categories 💖",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Every mood & relationship has its own colour — pick any of all 32 topics",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Glass Search Bar
            item {
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = onUpdateSearch,
                    placeholder = { Text("Search category (Love, Soul Sister, Birthday...)") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = "Search categories",
                            tint = PurpleGlow
                        )
                    },
                    trailingIcon = {
                        if (uiState.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onUpdateSearch("") }) {
                                Icon(
                                    imageVector = Icons.Filled.Clear,
                                    contentDescription = "Clear search"
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(20.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonPink,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        focusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f),
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.6f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("categories_search_input")
                )
            }

            // Dedicated Studio Shortcuts
            if (q.isEmpty()) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StudioShortcutCard(
                            emoji = "👧",
                            title = "Sister Studio",
                            subtitle = "11 Sister Moods & Role",
                            colors = listOf(CatSisterStart, CatSisterEnd),
                            onClick = onOpenSisterSpecial,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("cat_open_sister_studio")
                        )
                        StudioShortcutCard(
                            emoji = "🎂",
                            title = "Birthday Studio",
                            subtitle = "11 Celebration Styles",
                            colors = listOf(CatBirthdayStart, CatBirthdayEnd),
                            onClick = onOpenBirthdaySpecial,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("cat_open_birthday_studio")
                        )
                    }
                }
            }

            if (matching.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Text(
                            text = "No categories matched \"${uiState.searchQuery}\". Try Love, Sister, Best Friend, or Birthday.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(20.dp)
                        )
                    }
                }
            }

            if (bondList.isNotEmpty()) {
                item {
                    CategoryGridSection(
                        title = "🫂 New Soul & Bestie Bonds (9)",
                        categories = bondList,
                        columns = columns,
                        onSelectCategory = onSelectCategory
                    )
                }
            }

            if (generalList.isNotEmpty()) {
                item {
                    CategoryGridSection(
                        title = "✨ Love, Life & Moods",
                        categories = generalList,
                        columns = columns,
                        onSelectCategory = onSelectCategory
                    )
                }
            }

            if (sisterList.isNotEmpty()) {
                item {
                    CategoryGridSection(
                        title = "💖 Sister Shayari Collection",
                        categories = sisterList,
                        columns = columns,
                        onSelectCategory = onSelectCategory
                    )
                }
            }

            if (birthdayList.isNotEmpty()) {
                item {
                    CategoryGridSection(
                        title = "🎂 Birthday Shayari Collection",
                        categories = birthdayList,
                        columns = columns,
                        onSelectCategory = onSelectCategory
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryGridSection(
    title: String,
    categories: List<ShayariCategory>,
    columns: Int,
    onSelectCategory: (ShayariCategory) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        val rows = categories.chunked(columns)
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            rows.forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowItems.forEach { cat ->
                        CategoryGradientCard(
                            category = cat,
                            onClick = { onSelectCategory(cat) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("browse_cat_${cat.id}")
                        )
                    }
                    repeat(columns - rowItems.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun StudioShortcutCard(
    emoji: String,
    title: String,
    subtitle: String,
    colors: List<Color>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(Brush.linearGradient(colors))
            .clickable(onClick = onClick)
            .padding(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(text = emoji, fontSize = 24.sp)
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelMedium,
                color = Color.White.copy(alpha = 0.9f)
            )
        }
    }
}
