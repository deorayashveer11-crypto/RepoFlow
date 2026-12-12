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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.ShayariItem
import com.example.ui.ShayariAppUiState
import com.example.ui.components.ShayariGlassCard
import com.example.ui.theme.NeonPink
import com.example.ui.theme.RoseGold
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SoftCyan
import com.example.ui.theme.visualAccentForCategoryTitle

enum class LibraryTab(val title: String) {
    FAVORITES("❤️ Favorites"),
    HISTORY("🕒 History")
}

@Composable
fun LibraryScreen(
    uiState: ShayariAppUiState,
    initialTab: LibraryTab = LibraryTab.FAVORITES,
    onUpdateSearch: (String) -> Unit,
    onClearHistory: () -> Unit,
    onDeleteItem: (String) -> Unit,
    onCopy: (ShayariItem) -> Unit,
    onShare: (ShayariItem) -> Unit,
    onToggleFavorite: (ShayariItem) -> Unit,
    onDownloadImage: (ShayariItem) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeTab by rememberSaveable(initialTab) { mutableStateOf(initialTab) }
    val q = uiState.searchQuery.trim().lowercase()

    val filteredFavorites = uiState.favoriteShayari.filter {
        q.isEmpty() || it.text.lowercase().contains(q) || it.categoryTitle.lowercase().contains(q)
    }
    val filteredHistory = uiState.historyShayari.filter {
        q.isEmpty() || it.text.lowercase().contains(q) || it.categoryTitle.lowercase().contains(q)
    }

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
            item {
                Text(
                    text = "Favorites & History ❤️",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Your treasured Shayari collection and recent AI creations",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Glass Search Bar
            item {
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = onUpdateSearch,
                    placeholder = { Text("Search saved Shayari, feelings, or category...") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = "Search saved Shayari",
                            tint = NeonPink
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
                        focusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.82f),
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.65f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("library_search_input")
                )
            }

            // Favorites / History Tab Switcher
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LibraryTab.entries.forEach { tab ->
                        val selected = tab == activeTab
                        val count = if (tab == LibraryTab.FAVORITES) filteredFavorites.size else filteredHistory.size
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { activeTab = tab }
                                .testTag("library_tab_${tab.name.lowercase()}"),
                            shape = RoundedCornerShape(18.dp),
                            color = Color.Transparent,
                            border = BorderStroke(
                                if (selected) 1.5.dp else 1.dp,
                                if (selected) NeonPink else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                            )
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        if (selected) {
                                            Brush.horizontalGradient(listOf(RoyalPurple.copy(alpha = 0.85f), NeonPink.copy(alpha = 0.85f)))
                                        } else {
                                            Brush.horizontalGradient(
                                                listOf(
                                                    MaterialTheme.colorScheme.surface.copy(alpha = 0.65f),
                                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                                )
                                            )
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${tab.title} ($count)",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            when (activeTab) {
                LibraryTab.FAVORITES -> {
                    if (filteredFavorites.isEmpty()) {
                        item {
                            EmptyCollectionCard(
                                message = if (q.isEmpty())
                                    "No Favorites yet. Tap Save ❤️ on any Shayari card to keep it here forever!"
                                else
                                    "No favorite Shayari matched \"$q\"."
                            )
                        }
                    } else {
                        items(filteredFavorites, key = { "lib_fav_${it.id}" }) { item ->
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
                }

                LibraryTab.HISTORY -> {
                    if (filteredHistory.isNotEmpty()) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(
                                    onClick = onClearHistory,
                                    modifier = Modifier.testTag("clear_history_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.DeleteSweep,
                                        contentDescription = null,
                                        tint = SoftCyan
                                    )
                                    Text(text = " Clear History", color = SoftCyan)
                                }
                            }
                        }
                    }
                    if (filteredHistory.isEmpty()) {
                        item {
                            EmptyCollectionCard(
                                message = if (q.isEmpty())
                                    "Your Shayari generation history will appear here automatically."
                                else
                                    "No history Shayari matched \"$q\"."
                            )
                        }
                    } else {
                        items(filteredHistory, key = { "lib_hist_${it.id}" }) { item ->
                            val visual = visualAccentForCategoryTitle(item.categoryTitle)
                            ShayariGlassCard(
                                item = item,
                                onCopy = { onCopy(item) },
                                onShare = { onShare(item) },
                                onToggleFavorite = { onToggleFavorite(item) },
                                onDownloadImage = { onDownloadImage(item) },
                                onDelete = { onDeleteItem(item.id) },
                                accentColor = visual.gradientStart,
                                secondaryAccent = visual.gradientEnd
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyCollectionCard(message: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(20.dp)
        )
    }
}
