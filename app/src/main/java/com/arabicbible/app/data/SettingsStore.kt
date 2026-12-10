package com.arabicbible.app.data

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "settings")

/** Reading position, display and plan preferences (DataStore). */
class SettingsStore(private val context: Context) {

    companion object {
        val DARK_MODE = stringPreferencesKey("dark_mode") // system | dark | light
        val FONT_SCALE = floatPreferencesKey("font_scale") // 0.85 .. 1.6
        val LAST_BOOK = intPreferencesKey("last_book")
        val LAST_CHAPTER = intPreferencesKey("last_chapter")
        val ACTIVE_PLAN = stringPreferencesKey("active_plan")
        val PLAN_START_DATE = stringPreferencesKey("plan_start_date") // ISO-8601
        val SHOW_VERSE_NUMBERS = booleanPreferencesKey("show_verse_numbers")
    }

    val darkMode: Flow<String> = context.dataStore.data
        .map { it[DARK_MODE] ?: "system" }
    val fontScale: Flow<Float> = context.dataStore.data
        .map { it[FONT_SCALE] ?: 1.0f }
    val lastBook: Flow<Int> = context.dataStore.data
        .map { it[LAST_BOOK] ?: 1 }
    val lastChapter: Flow<Int> = context.dataStore.data
        .map { it[LAST_CHAPTER] ?: 1 }
    val activePlan: Flow<String> = context.dataStore.data
        .map { it[ACTIVE_PLAN] ?: "plan_365" }
    val showVerseNumbers: Flow<Boolean> = context.dataStore.data
        .map { it[SHOW_VERSE_NUMBERS] ?: true }

    suspend fun setDarkMode(mode: String) {
        context.dataStore.edit { it[DARK_MODE] = mode }
    }

    suspend fun setFontScale(scale: Float) {
        context.dataStore.edit { it[FONT_SCALE] = scale.coerceIn(0.85f, 1.6f) }
    }

    suspend fun setLastRead(bookId: Int, chapter: Int) {
        context.dataStore.edit {
            it[LAST_BOOK] = bookId
            it[LAST_CHAPTER] = chapter
        }
    }

    suspend fun setActivePlan(planId: String, startDateIso: String) {
        context.dataStore.edit {
            it[ACTIVE_PLAN] = planId
            it[PLAN_START_DATE] = startDateIso
        }
    }

    suspend fun setShowVerseNumbers(show: Boolean) {
        context.dataStore.edit { it[SHOW_VERSE_NUMBERS] = show }
    }
}
