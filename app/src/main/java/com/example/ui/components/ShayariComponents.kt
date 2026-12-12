package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.LineCountOption
import com.example.model.ShayariBranding
import com.example.model.ShayariCategory
import com.example.model.ShayariItem
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.GoldRoyal
import com.example.ui.theme.GoldenGlow
import com.example.ui.theme.NeonPink
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PinkGlow
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.PurpleGlow
import com.example.ui.theme.RoseGold
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SisterAccent
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SoftCyan
import com.example.ui.theme.visualIdentity
import com.example.util.ShareTarget

@Composable
fun FirebaseSampleNoticeBanner(
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Info,
                contentDescription = "Sample AI mode notice",
                tint = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = stringResource(R.string.firebase_notice_banner),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onTertiaryContainer
            )
        }
    }
}

@Composable
fun GlowingGradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    enabled: Boolean = true,
    gradientColors: List<Color> = listOf(RoyalPurple, ElectricViolet, NeonPink),
    icon: ImageVector? = Icons.Filled.AutoAwesome
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "buttonPressScale"
    )

    val brush = Brush.horizontalGradient(gradientColors)
    Button(
        onClick = onClick,
        enabled = enabled && !isLoading,
        interactionSource = interactionSource,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            disabledContainerColor = Color.Transparent,
            contentColor = Color.White
        ),
        contentPadding = PaddingValues(0.dp),
        shape = RoundedCornerShape(22.dp),
        modifier = modifier
            .scale(scale)
            .fillMaxWidth()
            .height(58.dp)
            .shadow(
                elevation = if (enabled) 16.dp else 0.dp,
                shape = RoundedCornerShape(22.dp),
                ambientColor = gradientColors.first(),
                spotColor = gradientColors.last()
            )
            .clip(RoundedCornerShape(22.dp))
            .background(
                brush = if (enabled) brush else Brush.horizontalGradient(
                    listOf(Color.Gray.copy(alpha = 0.4f), Color.Gray.copy(alpha = 0.4f))
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.horizontalGradient(
                    listOf(Color.White.copy(alpha = 0.45f), GoldenGlow.copy(alpha = 0.45f))
                ),
                shape = RoundedCornerShape(22.dp)
            )
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 20.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = Color.White,
                    strokeWidth = 2.5.dp
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Lafz Saja Rahe Hain...",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
            } else {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(21.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun LineCountSelectorRow(
    selected: LineCountOption,
    onSelect: (LineCountOption) -> Unit,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        LineCountOption.entries.forEach { option ->
            val isSelected = option == selected
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .testTag("line_count_${option.lines}")
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onSelect(option) },
                shape = RoundedCornerShape(16.dp),
                color = if (isSelected) accentColor.copy(alpha = 0.24f)
                else MaterialTheme.colorScheme.surface.copy(alpha = 0.58f),
                border = BorderStroke(
                    width = if (isSelected) 1.6.dp else 1.dp,
                    color = if (isSelected) accentColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                )
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = option.label,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = if (isSelected) accentColor else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun CategoryGradientCard(
    category: ShayariCategory,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isSelected: Boolean = false
) {
    val visual = category.visualIdentity()
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "catCardScale"
    )

    Box(
        modifier = modifier
            .scale(scale)
            .shadow(
                elevation = if (isSelected) 14.dp else 8.dp,
                shape = RoundedCornerShape(22.dp),
                ambientColor = visual.gradientStart.copy(alpha = 0.45f),
                spotColor = visual.gradientEnd.copy(alpha = 0.45f)
            )
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        visual.gradientStart.copy(alpha = 0.92f),
                        visual.gradientEnd.copy(alpha = 0.86f)
                    )
                )
            )
            .border(
                width = if (isSelected) 2.2.dp else 1.dp,
                color = if (isSelected) Color.White else Color.White.copy(alpha = 0.35f),
                shape = RoundedCornerShape(22.dp)
            )
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(color = Color.White),
                onClick = onClick
            )
            .padding(14.dp)
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.22f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = category.emoji, fontSize = 20.sp)
                }
                if (category.isNewTopic) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.Black.copy(alpha = 0.3f),
                        border = BorderStroke(1.dp, GoldenGlow.copy(alpha = 0.7f))
                    ) {
                        Text(
                            text = "NEW",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = GoldenGlow,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
            Text(
                text = category.title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun ShayariGlassCard(
    item: ShayariItem,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    onToggleFavorite: () -> Unit,
    onDownloadImage: () -> Unit,
    modifier: Modifier = Modifier,
    onRegenerate: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    secondaryAccent: Color = MaterialTheme.colorScheme.secondary
) {
    val heartScale by animateFloatAsState(
        targetValue = if (item.isFavorite) 1.22f else 1.0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "heartScale"
    )
    val heartColor by animateColorAsState(
        targetValue = if (item.isFavorite) NeonPink else NeonPink.copy(alpha = 0.8f),
        label = "heartColor"
    )

    val cardBrush = Brush.linearGradient(
        colors = listOf(
            MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.76f)
        )
    )
    val borderBrush = Brush.linearGradient(
        colors = listOf(
            accentColor.copy(alpha = 0.75f),
            secondaryAccent.copy(alpha = 0.65f),
            SoftCyan.copy(alpha = 0.5f),
            GoldenGlow.copy(alpha = 0.55f)
        )
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 16.dp,
                shape = RoundedCornerShape(26.dp),
                ambientColor = accentColor.copy(alpha = 0.35f),
                spotColor = secondaryAccent.copy(alpha = 0.35f)
            )
            .clip(RoundedCornerShape(26.dp))
            .background(cardBrush)
            .border(1.4.dp, borderBrush, RoundedCornerShape(26.dp))
            .padding(20.dp)
    ) {
        // Header row: Category Gradient Pill + Line Count + Optional Delete
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = accentColor.copy(alpha = 0.18f),
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(text = item.categoryEmoji, fontSize = 14.sp)
                    Text(
                        text = item.categoryTitle,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (item.isSamplePreview) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.85f)
                    ) {
                        Text(
                            text = "Sample",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = SoftCyan.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, SoftCyan.copy(alpha = 0.4f))
                ) {
                    Text(
                        text = "${item.lineCount} Lines",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
                if (onDelete != null) {
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("delete_shayari_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = "Delete saved Shayari",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        if (!item.recipientName.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = RoseGold.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, RoseGold.copy(alpha = 0.35f))
            ) {
                Text(
                    text = "✨ Dedicated to ${item.recipientName}",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = SisterAccent,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Decorative Opening Quote Mark + Shayari Text Body
        Text(
            text = "❝",
            fontSize = 22.sp,
            color = GoldenGlow.copy(alpha = 0.7f),
            lineHeight = 20.sp
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = item.text,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontFamily = PlayfairDisplayFontFamily,
                fontSize = 18.sp,
                lineHeight = 29.sp,
                letterSpacing = 0.2.sp
            ),
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Start,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Mandatory Elegant Branding Footer
        HorizontalDivider(
            color = accentColor.copy(alpha = 0.28f),
            thickness = 1.dp
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = ShayariBranding.LINE_1,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = PlayfairDisplayFontFamily,
                        fontStyle = FontStyle.Italic,
                        fontWeight = FontWeight.Bold
                    ),
                    color = GoldenGlow
                )
                Text(
                    text = ShayariBranding.LINE_2,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = RoseGold
                )
            }
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(listOf(RoyalPurple.copy(alpha = 0.25f), GoldenGlow.copy(alpha = 0.25f)))
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "♛",
                    fontSize = 18.sp,
                    color = GoldenGlow
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Colourful One-Tap Action Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ShayariActionPill(
                icon = Icons.Filled.ContentCopy,
                label = "Copy",
                onClick = onCopy,
                tint = SoftCyan,
                modifier = Modifier.testTag("copy_button")
            )
            if (onRegenerate != null) {
                ShayariActionPill(
                    icon = Icons.Filled.Refresh,
                    label = "Again",
                    onClick = onRegenerate,
                    tint = PurpleGlow,
                    modifier = Modifier.testTag("regenerate_button")
                )
            }
            ShayariActionPill(
                icon = Icons.Filled.Share,
                label = "Share",
                onClick = onShare,
                tint = SkyBlue,
                modifier = Modifier.testTag("share_button")
            )
            ShayariActionPill(
                icon = if (item.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                label = if (item.isFavorite) "Saved" else "Save",
                onClick = onToggleFavorite,
                tint = heartColor,
                iconScale = heartScale,
                modifier = Modifier.testTag("favorite_button")
            )
            ShayariActionPill(
                icon = Icons.Filled.Download,
                label = "Image",
                onClick = onDownloadImage,
                tint = GoldenGlow,
                modifier = Modifier.testTag("download_image_button")
            )
        }
    }
}

@Composable
private fun ShayariActionPill(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    iconScale: Float = 1f
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(tint.copy(alpha = 0.18f))
                .border(1.dp, tint.copy(alpha = 0.42f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier
                    .size(18.dp)
                    .scale(iconScale)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

data class FloatingNavItem(
    val id: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val accentColor: Color,
    val isHeroCenter: Boolean = false
)

@Composable
fun FloatingBottomNavBar(
    items: List<FloatingNavItem>,
    selectedId: String,
    onSelect: (FloatingNavItem) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .shadow(
                    elevation = 20.dp,
                    shape = RoundedCornerShape(30.dp),
                    ambientColor = RoyalPurple.copy(alpha = 0.4f),
                    spotColor = NeonPink.copy(alpha = 0.4f)
                ),
            shape = RoundedCornerShape(30.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
            border = BorderStroke(
                width = 1.2.dp,
                brush = Brush.horizontalGradient(
                    listOf(
                        RoyalPurple.copy(alpha = 0.65f),
                        NeonPink.copy(alpha = 0.65f),
                        SoftCyan.copy(alpha = 0.55f),
                        GoldenGlow.copy(alpha = 0.55f)
                    )
                )
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEach { item ->
                    val selected = item.id == selectedId
                    val iconScale by animateFloatAsState(
                        targetValue = if (selected) 1.15f else 1f,
                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                        label = "navScale_${item.id}"
                    )
                    val pillPadding by animateDpAsState(
                        targetValue = if (selected) 8.dp else 4.dp,
                        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy),
                        label = "navPad_${item.id}"
                    )

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(22.dp))
                            .background(
                                brush = if (item.isHeroCenter && selected) {
                                    Brush.linearGradient(listOf(RoyalPurple, NeonPink))
                                } else if (selected) {
                                    Brush.linearGradient(
                                        listOf(
                                            item.accentColor.copy(alpha = 0.22f),
                                            PinkGlow.copy(alpha = 0.18f)
                                        )
                                    )
                                } else {
                                    Brush.linearGradient(listOf(Color.Transparent, Color.Transparent))
                                }
                            )
                            .clickable { onSelect(item) }
                            .padding(vertical = pillPadding)
                            .testTag("nav_${item.id}")
                    ) {
                        Box(
                            modifier = if (item.isHeroCenter && !selected) {
                                Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(listOf(RoyalPurple, NeonPink)))
                            } else {
                                Modifier.size(28.dp)
                            },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                contentDescription = item.label,
                                tint = when {
                                    item.isHeroCenter -> Color.White
                                    selected -> item.accentColor
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier
                                    .size(if (item.isHeroCenter) 19.dp else 21.dp)
                                    .scale(iconScale)
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = when {
                                item.isHeroCenter && selected -> Color.White
                                selected -> item.accentColor
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShareOptionsBottomSheet(
    item: ShayariItem,
    onDismiss: () -> Unit,
    onShareTarget: (ShareTarget) -> Unit,
    onDownloadImage: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Share Shayari with Branding 👑",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Includes \"${ShayariBranding.LINE_1}\" and \"${ShayariBranding.LINE_2}\"",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(4.dp))

            ShareOptionRow(
                emoji = "💬",
                title = "Share to WhatsApp",
                subtitle = "Send formatted Hinglish Shayari text with branding",
                onClick = {
                    onShareTarget(ShareTarget.WHATSAPP)
                    onDismiss()
                },
                modifier = Modifier.testTag("share_whatsapp_button")
            )
            ShareOptionRow(
                emoji = "📸",
                title = "Share to Instagram",
                subtitle = "Share as a styled Shayari card image",
                onClick = {
                    onShareTarget(ShareTarget.INSTAGRAM)
                    onDismiss()
                },
                modifier = Modifier.testTag("share_instagram_button")
            )
            ShareOptionRow(
                emoji = "🖼️",
                title = "Share Styled Image Card",
                subtitle = "Export & send high-resolution PNG card to any app",
                onClick = {
                    onShareTarget(ShareTarget.IMAGE_SHARE)
                    onDismiss()
                },
                modifier = Modifier.testTag("share_image_card_button")
            )
            ShareOptionRow(
                emoji = "💾",
                title = "Download Shayari Image",
                subtitle = "Save PNG card directly to Pictures/ShayariKingAI",
                onClick = {
                    onDownloadImage()
                    onDismiss()
                },
                modifier = Modifier.testTag("sheet_download_image_button")
            )
            ShareOptionRow(
                emoji = "📤",
                title = "More Apps (Text)",
                subtitle = "Open Android system share sheet",
                onClick = {
                    onShareTarget(ShareTarget.SYSTEM_CHOOSER)
                    onDismiss()
                },
                modifier = Modifier.testTag("share_more_button")
            )
        }
    }
}

@Composable
private fun ShareOptionRow(
    emoji: String,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(text = emoji, fontSize = 24.sp)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.Filled.Image,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
