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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ChatMessage
import com.example.model.ChatPersona
import com.example.model.ShayariItem
import com.example.ui.ShayariAppUiState
import com.example.ui.components.FirebaseSampleNoticeBanner
import com.example.ui.theme.GoldRoyal
import com.example.ui.theme.PinkGlow
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.PurpleGlow

@Composable
fun ChatScreen(
    uiState: ShayariAppUiState,
    onSelectPersona: (ChatPersona) -> Unit,
    onUpdateInput: (String) -> Unit,
    onSendMessage: (String?) -> Unit,
    onClearChat: () -> Unit,
    onCopy: (ShayariItem) -> Unit,
    onShare: (ShayariItem) -> Unit,
    onToggleFavorite: (ShayariItem) -> Unit,
    onDownloadImage: (ShayariItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()

    LaunchedEffect(uiState.chatMessages.size) {
        if (uiState.chatMessages.isNotEmpty()) {
            listState.animateScrollToItem(uiState.chatMessages.lastIndex)
        }
    }

    val quickPrompts = listOf(
        "Dost ke birthday par 4 line shayari likho",
        "Badi behen ke liye emotional shayari",
        "Attitude par 2 line shayari sunao",
        "Zindagi aur mehnat par 8 line shayari"
    )

    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 820.dp)
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
        // Header + Clear Button
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Ustad Shayari Chat 🤖",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Multi-turn Hinglish poetry assistant with role personas",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(
                onClick = onClearChat,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("clear_chat_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.DeleteSweep,
                    contentDescription = "Clear conversation history",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Role / System Instruction Persona Selector
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(ChatPersona.entries, key = { it.id }) { persona ->
                val selected = persona == uiState.selectedChatPersona
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable { onSelectPersona(persona) }
                        .testTag("persona_${persona.id}"),
                    shape = RoundedCornerShape(50),
                    color = if (selected) PurpleGlow.copy(alpha = 0.25f)
                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    border = BorderStroke(
                        1.dp,
                        if (selected) PinkGlow else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                    )
                ) {
                    Text(
                        text = "${persona.emoji} ${persona.title}",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selected) MaterialTheme.colorScheme.onSurface
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }
        }

        if (uiState.isSampleAiMode) {
            Spacer(modifier = Modifier.height(8.dp))
            FirebaseSampleNoticeBanner()
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Scrollable Multi-Turn Conversation Thread
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(uiState.chatMessages, key = { "${it.id}_${it.timestamp}" }) { msg ->
                ChatBubbleItem(
                    message = msg,
                    onCopy = onCopy,
                    onShare = onShare,
                    onToggleFavorite = onToggleFavorite,
                    onDownloadImage = onDownloadImage
                )
            }

            if (uiState.isChatLoading) {
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(8.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = PinkGlow
                        )
                        Text(
                            text = "${uiState.selectedChatPersona.title} shayari likh rahe hain...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        uiState.chatError?.let { err ->
            Text(
                text = err,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }

        // Quick Prompt Suggestions
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(vertical = 6.dp)
        ) {
            items(quickPrompts) { prompt ->
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSendMessage(prompt) },
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                ) {
                    Text(
                        text = prompt,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                    )
                }
            }
        }

        // Chat Input Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = uiState.chatInput,
                onValueChange = onUpdateInput,
                placeholder = { Text("Apne jazbaat ya sawal likho...") },
                maxLines = 3,
                shape = RoundedCornerShape(22.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PinkGlow,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("chat_message_input")
            )

            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(PurpleGlow, PinkGlow)))
                    .clickable(enabled = !uiState.isChatLoading && uiState.chatInput.isNotBlank()) {
                        onSendMessage(null)
                    }
                    .testTag("send_chat_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Send chat message",
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
        }
    }
}

@Composable
private fun ChatBubbleItem(
    message: ChatMessage,
    onCopy: (ShayariItem) -> Unit,
    onShare: (ShayariItem) -> Unit,
    onToggleFavorite: (ShayariItem) -> Unit,
    onDownloadImage: (ShayariItem) -> Unit
) {
    val alignment = if (message.isUser) Alignment.End else Alignment.Start
    val bubbleColor = if (message.isUser) {
        Brush.horizontalGradient(listOf(PurpleGlow.copy(alpha = 0.85f), PinkGlow.copy(alpha = 0.85f)))
    } else {
        Brush.horizontalGradient(
            listOf(
                MaterialTheme.colorScheme.surfaceVariant,
                MaterialTheme.colorScheme.surface
            )
        )
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = alignment
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 330.dp)
                .clip(
                    RoundedCornerShape(
                        topStart = 20.dp,
                        topEnd = 20.dp,
                        bottomStart = if (message.isUser) 20.dp else 6.dp,
                        bottomEnd = if (message.isUser) 6.dp else 20.dp
                    )
                )
                .background(bubbleColor)
                .padding(14.dp)
        ) {
            Text(
                text = message.text,
                style = if (message.containsShayari) {
                    MaterialTheme.typography.bodyLarge.copy(
                        fontFamily = PlayfairDisplayFontFamily,
                        lineHeight = 25.sp
                    )
                } else {
                    MaterialTheme.typography.bodyMedium
                },
                color = if (message.isUser) Color.White else MaterialTheme.colorScheme.onSurface
            )

            if (!message.isUser && message.containsShayari) {
                Spacer(modifier = Modifier.height(10.dp))
                val asItem = ShayariItem(
                    id = "chat_${message.id}_${message.timestamp}",
                    text = extractChatPoetryBody(message.text),
                    categoryTitle = "Ustad AI Chat",
                    categoryEmoji = "🤖",
                    lineCount = 4,
                    isSamplePreview = message.isSamplePreview
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { onCopy(asItem) },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ContentCopy,
                            contentDescription = "Copy chat Shayari",
                            tint = GoldRoyal,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = { onShare(asItem) },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Share,
                            contentDescription = "Share chat Shayari",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = { onToggleFavorite(asItem) },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.Filled.FavoriteBorder,
                            contentDescription = "Save chat Shayari to favorites",
                            tint = PinkGlow,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = { onDownloadImage(asItem) },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Download,
                            contentDescription = "Download chat Shayari as image",
                            tint = GoldRoyal,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun extractChatPoetryBody(rawText: String): String {
    val withoutBranding = rawText
        .lines()
        .filterNot { line ->
            line.contains("Shayari King AI", ignoreCase = true) ||
                line.contains("@yash_bro1964", ignoreCase = true)
        }
        .joinToString("\n")
        .trim()

    if ("\n\n" in withoutBranding) {
        val firstPara = withoutBranding.substringBefore("\n\n").trim()
        val looksLikeIntro = firstPara.endsWith(":") ||
            firstPara.endsWith("!") ||
            (!firstPara.contains("\n") && firstPara.length < 85)
        if (looksLikeIntro) {
            val remainder = withoutBranding.substringAfter("\n\n").trim()
            if (remainder.isNotEmpty()) return remainder
        }
    }
    return withoutBranding.ifEmpty { rawText.trim() }
}
