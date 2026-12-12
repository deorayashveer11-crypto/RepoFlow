package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ShayariDao {
    @Query("SELECT * FROM shayari_records WHERE isInHistory = 1 ORDER BY createdAt DESC LIMIT 100")
    fun observeHistory(): Flow<List<SavedShayariEntity>>

    @Query("SELECT * FROM shayari_records WHERE isFavorite = 1 ORDER BY createdAt DESC")
    fun observeFavorites(): Flow<List<SavedShayariEntity>>

    @Query("SELECT * FROM shayari_records WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): SavedShayariEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: SavedShayariEntity)

    @Query("UPDATE shayari_records SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun updateFavorite(id: String, isFavorite: Boolean)

    @Query("DELETE FROM shayari_records WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM shayari_records WHERE isFavorite = 0")
    suspend fun clearNonFavoriteHistory()
}

@Dao
interface ChatDao {
    @Query("SELECT * FROM chat_messages ORDER BY timestamp ASC, id ASC")
    fun observeMessages(): Flow<List<ChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessageEntity)

    @Query("SELECT COUNT(*) FROM chat_messages")
    suspend fun getMessageCount(): Int

    @Query("DELETE FROM chat_messages")
    suspend fun clearAll()
}
