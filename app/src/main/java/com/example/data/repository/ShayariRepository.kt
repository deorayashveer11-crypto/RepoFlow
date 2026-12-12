package com.example.data.repository

import com.example.data.local.ChatDao
import com.example.data.local.ChatMessageEntity
import com.example.data.local.SavedShayariEntity
import com.example.data.local.ShayariDao
import com.example.data.local.ThemePreferences
import com.example.model.ChatMessage
import com.example.model.ChatPersona
import com.example.model.ShayariCategory
import com.example.model.ShayariItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ShayariRepository(
    private val shayariDao: ShayariDao,
    private val chatDao: ChatDao,
    private val themePreferences: ThemePreferences
) {
    val isDarkTheme: Flow<Boolean> = themePreferences.isDarkTheme

    val cachedDailyShayari: Flow<Triple<String, String, String>?> = themePreferences.cachedDailyShayari

    val historyFlow: Flow<List<ShayariItem>> = shayariDao.observeHistory().map { list ->
        list.map { it.toDomain() }
    }

    val favoritesFlow: Flow<List<ShayariItem>> = shayariDao.observeFavorites().map { list ->
        list.map { it.toDomain() }
    }

    val chatMessagesFlow: Flow<List<ChatMessage>> = chatDao.observeMessages().map { list ->
        list.map { it.toDomain() }
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        themePreferences.setDarkTheme(enabled)
    }

    suspend fun saveDailyShayari(date: String, text: String, category: String) {
        themePreferences.saveDailyShayari(date, text, category)
    }

    suspend fun saveToHistory(item: ShayariItem) {
        val existing = shayariDao.getById(item.id)
        shayariDao.upsert(
            SavedShayariEntity(
                id = item.id,
                text = item.text,
                categoryTitle = item.categoryTitle,
                categoryEmoji = item.categoryEmoji,
                lineCount = item.lineCount,
                recipientName = item.recipientName,
                isFavorite = existing?.isFavorite ?: item.isFavorite,
                isInHistory = true,
                isSamplePreview = item.isSamplePreview,
                createdAt = item.createdAt
            )
        )
    }

    suspend fun toggleFavorite(item: ShayariItem): Boolean {
        val existing = shayariDao.getById(item.id)
        val newFav = !(existing?.isFavorite ?: item.isFavorite)
        shayariDao.upsert(
            SavedShayariEntity(
                id = item.id,
                text = item.text,
                categoryTitle = item.categoryTitle,
                categoryEmoji = item.categoryEmoji,
                lineCount = item.lineCount,
                recipientName = item.recipientName,
                isFavorite = newFav,
                isInHistory = existing?.isInHistory ?: false,
                isSamplePreview = item.isSamplePreview,
                createdAt = existing?.createdAt ?: item.createdAt
            )
        )
        return newFav
    }

    suspend fun deleteItem(id: String) {
        shayariDao.deleteById(id)
    }

    suspend fun clearHistory() {
        shayariDao.clearNonFavoriteHistory()
    }

    suspend fun ensureWelcomeChatMessage(persona: ChatPersona) {
        if (chatDao.getMessageCount() == 0) {
            chatDao.insertMessage(
                ChatMessageEntity(
                    isUser = false,
                    text = persona.welcomeMessage,
                    personaId = persona.id,
                    containsShayari = false,
                    isSamplePreview = true,
                    timestamp = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun addChatMessage(message: ChatMessage) {
        chatDao.insertMessage(
            ChatMessageEntity(
                isUser = message.isUser,
                text = message.text,
                personaId = message.personaId,
                containsShayari = message.containsShayari,
                isSamplePreview = message.isSamplePreview,
                timestamp = message.timestamp
            )
        )
    }

    suspend fun clearChat(persona: ChatPersona) {
        chatDao.clearAll()
        ensureWelcomeChatMessage(persona)
    }

    fun getTrendingShayari(): List<ShayariItem> = listOf(
        ShayariItem(
            id = "trending_1",
            text = "Khamoshiyon mein bhi ek alag si baat hoti hai,\nHar khubsurat yaad dil ke paas hoti hai.\nJo samajh le bina kahe aapke jazbaat,\nAisi mohabbat zindagi mein ek hi baar hoti hai.",
            categoryTitle = ShayariCategory.LOVE.title,
            categoryEmoji = ShayariCategory.LOVE.emoji,
            lineCount = 4,
            isSamplePreview = false,
            createdAt = 1700000001000L
        ),
        ShayariItem(
            id = "trending_2",
            text = "Ghar ki roshni aur sabki pyari jaan hoti hai behen,\nHar mushkil mein sabse mazboot shaan hoti hai behen.\nMaa-baap ke baad jo sabse zyada fikr kare,\nBhai ke liye rab ka sabse pyara vardaan hoti hai behen.",
            categoryTitle = ShayariCategory.SISTER.title,
            categoryEmoji = ShayariCategory.SISTER.emoji,
            lineCount = 4,
            isSamplePreview = false,
            createdAt = 1700000002000L
        ),
        ShayariItem(
            id = "trending_3",
            text = "Khushiyon se bhara rahe aapka har din aur har shaam,\nSada chamakta rahe is duniya mein aapka pyaara naam.\nJanamdin Mubarak ho dil ki har gehrai se aapko,\nHar sapna ho poora, yahi dua hai subah-shaam.",
            categoryTitle = ShayariCategory.BIRTHDAY.title,
            categoryEmoji = ShayariCategory.BIRTHDAY.emoji,
            lineCount = 4,
            isSamplePreview = false,
            createdAt = 1700000003000L
        ),
        ShayariItem(
            id = "trending_4",
            text = "Shikayat nahi hai humein kisi ki berukhi se,\nHumne khud hi har kisiko apna maana tha.\nWaqt ne jab aaina dikhaya toh samajh aaya,\nBheed mein chalna bhi ek akelepan ka bahana tha.",
            categoryTitle = ShayariCategory.SAD.title,
            categoryEmoji = ShayariCategory.SAD.emoji,
            lineCount = 4,
            isSamplePreview = false,
            createdAt = 1700000004000L
        ),
        ShayariItem(
            id = "trending_5",
            text = "Apne usoolon par chalne ka maza hi kuch aur hai,\nKhud ki mehnat se chamakne ka nasha hi kuch aur hai.\nLog kya kehte hain isse farq nahi padta,\nApni pehchaan khud banane ka junoon hi kuch aur hai.",
            categoryTitle = ShayariCategory.ATTITUDE.title,
            categoryEmoji = ShayariCategory.ATTITUDE.emoji,
            lineCount = 4,
            isSamplePreview = false,
            createdAt = 1700000005000L
        ),
        ShayariItem(
            id = "trending_6",
            text = "Yaar wahi jo bina bulaye musibat mein saath khada ho,\nDil ki har baat samajh jaaye chahe waqt kitna bhi bada ho.\nZindagi ki daud mein sab badal jaate hain aksar,\nPar sacha dost hamesha yaadon ke sabse kareeb pada ho.",
            categoryTitle = ShayariCategory.DOSTI.title,
            categoryEmoji = ShayariCategory.DOSTI.emoji,
            lineCount = 4,
            isSamplePreview = false,
            createdAt = 1700000006000L
        )
    )

    private fun SavedShayariEntity.toDomain() = ShayariItem(
        id = id,
        text = text,
        categoryTitle = categoryTitle,
        categoryEmoji = categoryEmoji,
        lineCount = lineCount,
        recipientName = recipientName,
        isFavorite = isFavorite,
        isSamplePreview = isSamplePreview,
        createdAt = createdAt
    )

    private fun ChatMessageEntity.toDomain() = ChatMessage(
        id = id,
        isUser = isUser,
        text = text,
        personaId = personaId,
        containsShayari = containsShayari,
        isSamplePreview = isSamplePreview,
        timestamp = timestamp
    )
}
