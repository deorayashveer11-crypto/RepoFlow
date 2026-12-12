package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Database(
    entities = [SavedShayariEntity::class, ChatMessageEntity::class],
    version = 1,
    exportSchema = false
)
abstract class ShayariDatabase : RoomDatabase() {
    abstract fun shayariDao(): ShayariDao
    abstract fun chatDao(): ChatDao

    companion object {
        @Volatile
        private var INSTANCE: ShayariDatabase? = null

        fun getInstance(context: Context): ShayariDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ShayariDatabase::class.java,
                    "shayari_king_ai.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "shayari_prefs")

class ThemePreferences(context: Context) {
    private val appContext = context.applicationContext

    private object Keys {
        val DARK_THEME = booleanPreferencesKey("is_dark_theme")
        val DAILY_SHAYARI_DATE = stringPreferencesKey("daily_shayari_date")
        val DAILY_SHAYARI_TEXT = stringPreferencesKey("daily_shayari_text")
        val DAILY_SHAYARI_CATEGORY = stringPreferencesKey("daily_shayari_category")
    }

    val isDarkTheme: Flow<Boolean> = appContext.dataStore.data.map { prefs ->
        prefs[Keys.DARK_THEME] ?: true
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        appContext.dataStore.edit { prefs ->
            prefs[Keys.DARK_THEME] = enabled
        }
    }

    val cachedDailyShayari: Flow<Triple<String, String, String>?> = appContext.dataStore.data.map { prefs ->
        val date = prefs[Keys.DAILY_SHAYARI_DATE]
        val text = prefs[Keys.DAILY_SHAYARI_TEXT]
        val cat = prefs[Keys.DAILY_SHAYARI_CATEGORY]
        if (!date.isNullOrBlank() && !text.isNullOrBlank() && !cat.isNullOrBlank()) {
            Triple(date, text, cat)
        } else null
    }

    suspend fun saveDailyShayari(date: String, text: String, category: String) {
        appContext.dataStore.edit { prefs ->
            prefs[Keys.DAILY_SHAYARI_DATE] = date
            prefs[Keys.DAILY_SHAYARI_TEXT] = text
            prefs[Keys.DAILY_SHAYARI_CATEGORY] = category
        }
    }
}
