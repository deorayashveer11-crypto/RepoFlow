package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "shayari_records")
data class SavedShayariEntity(
    @PrimaryKey val id: String,
    val text: String,
    val categoryTitle: String,
    val categoryEmoji: String,
    val lineCount: Int,
    val recipientName: String?,
    val isFavorite: Boolean,
    val isInHistory: Boolean,
    val isSamplePreview: Boolean,
    val createdAt: Long
)

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val isUser: Boolean,
    val text: String,
    val personaId: String,
    val containsShayari: Boolean,
    val isSamplePreview: Boolean,
    val timestamp: Long
)
