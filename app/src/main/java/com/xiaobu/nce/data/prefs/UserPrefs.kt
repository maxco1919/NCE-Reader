package com.xiaobu.nce.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "nce_prefs")

data class UserSettings(
    val dailyGoal: Int = 3,
    val speechRate: Float = 1.0f,
    val showTranslation: Boolean = true,
    val autoPlayNext: Boolean = true
)

class UserPrefs(private val context: Context) {

    private object Keys {
        val DAILY_GOAL = intPreferencesKey("daily_goal")
        val SPEECH_RATE = floatPreferencesKey("speech_rate")
        val SHOW_TRANSLATION = booleanPreferencesKey("show_translation")
        val AUTO_PLAY_NEXT = booleanPreferencesKey("auto_play_next")
    }

    val settings: Flow<UserSettings> = context.dataStore.data.map { p ->
        UserSettings(
            dailyGoal = p[Keys.DAILY_GOAL] ?: 3,
            speechRate = p[Keys.SPEECH_RATE] ?: 1.0f,
            showTranslation = p[Keys.SHOW_TRANSLATION] ?: true,
            autoPlayNext = p[Keys.AUTO_PLAY_NEXT] ?: true
        )
    }

    suspend fun setDailyGoal(value: Int) {
        context.dataStore.edit { it[Keys.DAILY_GOAL] = value.coerceIn(1, 20) }
    }

    suspend fun setSpeechRate(value: Float) {
        context.dataStore.edit { it[Keys.SPEECH_RATE] = value }
    }

    suspend fun setShowTranslation(value: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_TRANSLATION] = value }
    }

    suspend fun setAutoPlayNext(value: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_PLAY_NEXT] = value }
    }
}
