package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ShayariBranding
import com.example.model.ShayariCategory
import com.example.ui.ShayariAppUiState
import com.example.ui.components.AnimatedCrownLogo
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.GoldenGlow
import com.example.ui.theme.LightPastelPink
import com.example.ui.theme.LightSkyBlue
import com.example.ui.theme.MidnightBlue
import com.example.ui.theme.NeonPink
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.PurpleGlow
import com.example.ui.theme.RoseGold
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SisterAccent
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SoftCyan

@Composable
fun ProfileScreen(
    uiState: ShayariAppUiState,
    onToggleTheme: () -> Unit,
    onOpenChat: () -> Unit,
    onOpenSisterSpecial: () -> Unit,
    onOpenBirthdaySpecial: () -> Unit,
    onOpenHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                Text(
                    text = "Profile & Settings 👤",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Theme preferences, creative studios & brand signature",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Signature Brand Identity Glass Card
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(26.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    RoyalPurple.copy(alpha = 0.85f),
                                    ElectricViolet.copy(alpha = 0.8f),
                                    NeonPink.copy(alpha = 0.72f)
                                )
                            )
                        )
                        .border(
                            1.5.dp,
                            Brush.linearGradient(listOf(GoldenGlow, Color.White.copy(alpha = 0.6f), SoftCyan)),
                            RoundedCornerShape(26.dp)
                        )
                        .padding(20.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        AnimatedCrownLogo(size = 68.dp)
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "SHAYARI KING AI 👑",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                            Text(
                                text = ShayariBranding.LINE_1,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontFamily = PlayfairDisplayFontFamily,
                                    fontStyle = FontStyle.Italic,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = GoldenGlow
                            )
                            Text(
                                text = ShayariBranding.LINE_2,
                                style = MaterialTheme.typography.labelLarge,
                                color = Color(0xFFFFD8EC)
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color.Black.copy(alpha = 0.28f),
                                border = BorderStroke(1.dp, SoftCyan.copy(alpha = 0.6f))
                            ) {
                                Text(
                                    text = if (uiState.isSampleAiMode) "✨ Sample Preview Mode" else "⚡ Live Gemini AI Active",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SoftCyan,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Collection Stats Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ProfileStatCard(
                        value = "${uiState.favoriteShayari.size}",
                        label = "Favorites",
                        emoji = "❤️",
                        accent = NeonPink,
                        modifier = Modifier.weight(1f)
                    )
                    ProfileStatCard(
                        value = "${uiState.historyShayari.size}",
                        label = "History",
                        emoji = "🕒",
                        accent = SoftCyan,
                        modifier = Modifier.weight(1f)
                    )
                    ProfileStatCard(
                        value = "${ShayariCategory.entries.size}",
                        label = "Topics",
                        emoji = "💖",
                        accent = GoldenGlow,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Light & Dark Premium Theme Switcher
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.82f),
                    border = BorderStroke(
                        1.2.dp,
                        Brush.horizontalGradient(listOf(PurpleGlow.copy(alpha = 0.55f), RoseGold.copy(alpha = 0.55f)))
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (uiState.isDarkTheme) RoyalPurple.copy(alpha = 0.25f)
                                            else GoldenGlow.copy(alpha = 0.25f)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (uiState.isDarkTheme) Icons.Filled.DarkMode else Icons.Filled.LightMode,
                                        contentDescription = "Theme icon",
                                        tint = if (uiState.isDarkTheme) PurpleGlow else GoldenGlow
                                    )
                                }
                                Column {
                                    Text(
                                        text = if (uiState.isDarkTheme) "Dark Premium Theme" else "Light Premium Theme",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (uiState.isDarkTheme) {
                                            "Royal Purple, Midnight Blue, Deep Black & Neon Pink"
                                        } else {
                                            "Soft Lavender, White, Pastel Pink, Sky Blue & Rose Gold"
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Switch(
                                checked = uiState.isDarkTheme,
                                onCheckedChange = { onToggleTheme() },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = NeonPink,
                                    uncheckedThumbColor = RoyalPurple,
                                    uncheckedTrackColor = LightPastelPink
                                ),
                                modifier = Modifier.testTag("profile_theme_switch")
                            )
                        }

                        // Theme Visual Swatch Strip
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ThemePreviewChip(
                                title = "Dark Cosmic",
                                colors = listOf(DarkBackground, MidnightBlue, RoyalPurple, NeonPink),
                                selected = uiState.isDarkTheme,
                                onClick = { if (!uiState.isDarkTheme) onToggleTheme() },
                                modifier = Modifier.weight(1f)
                            )
                            ThemePreviewChip(
                                title = "Light Pastel",
                                colors = listOf(Color.White, LightPastelPink, LightSkyBlue, RoseGold),
                                selected = !uiState.isDarkTheme,
                                onClick = { if (uiState.isDarkTheme) onToggleTheme() },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Quick Studio & Feature Links (preserving all app features)
            item {
                Text(
                    text = "Creative Studios & Tools ✨",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            item {
                ProfileActionTile(
                    icon = Icons.Filled.ChatBubble,
                    emoji = "🤖",
                    title = "Ustad Shayari AI Chat",
                    subtitle = "Multi-turn Hinglish poet assistant with 3 role personas",
                    accent = SoftCyan,
                    onClick = onOpenChat,
                    modifier = Modifier.testTag("profile_open_chat")
                )
            }

            item {
                ProfileActionTile(
                    icon = Icons.Filled.Favorite,
                    emoji = "👧",
                    title = "Special Sister Shayari Studio",
                    subtitle = "Badi Behen, Chhoti Behen, Rakhi & Sister's Name",
                    accent = SisterAccent,
                    onClick = onOpenSisterSpecial,
                    modifier = Modifier.testTag("profile_open_sister")
                )
            }

            item {
                ProfileActionTile(
                    icon = Icons.Filled.AutoAwesome,
                    emoji = "🎂",
                    title = "Special Birthday Shayari Studio",
                    subtitle = "Gender-neutral 2, 4 & 8 line birthday wishes",
                    accent = GoldenGlow,
                    onClick = onOpenBirthdaySpecial,
                    modifier = Modifier.testTag("profile_open_birthday")
                )
            }

            item {
                ProfileActionTile(
                    icon = Icons.Filled.History,
                    emoji = "🕒",
                    title = "View Generation History",
                    subtitle = "Browse, copy, download PNG or manage generated Shayari",
                    accent = PurpleGlow,
                    onClick = onOpenHistory,
                    modifier = Modifier.testTag("profile_open_history")
                )
            }
        }
    }
}

@Composable
private fun ProfileStatCard(
    value: String,
    label: String,
    emoji: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(text = emoji, fontSize = 20.sp)
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = accent
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ThemePreviewChip(
    title: String,
    colors: List<Color>,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border = BorderStroke(
            if (selected) 1.6.dp else 1.dp,
            if (selected) NeonPink else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                colors.forEach { c ->
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(c)
                            .border(1.dp, Color.Gray.copy(alpha = 0.35f), CircleShape)
                    )
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun ProfileActionTile(
    icon: ImageVector,
    emoji: String,
    title: String,
    subtitle: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = emoji, fontSize = 22.sp)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = SkyBlue,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
