package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.appDataStore by preferencesDataStore(name = "recovery_ai_prefs")

data class UserPreferences(
    val isDarkTheme: Boolean = true,
    val languageCode: String = "ar", // "ar" or "en"
    val allowChatCaseContext: Boolean = false
)

class AppPreferences(private val context: Context) {
    private object Keys {
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val LANGUAGE = stringPreferencesKey("language_code")
        val CHAT_CONTEXT_CONSENT = booleanPreferencesKey("chat_context_consent")
    }

    val preferences: Flow<UserPreferences> = context.appDataStore.data.map { prefs ->
        UserPreferences(
            isDarkTheme = prefs[Keys.DARK_THEME] ?: true,
            languageCode = prefs[Keys.LANGUAGE] ?: "ar",
            allowChatCaseContext = prefs[Keys.CHAT_CONTEXT_CONSENT] ?: false
        )
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.appDataStore.edit { it[Keys.DARK_THEME] = enabled }
    }

    suspend fun setLanguage(code: String) {
        context.appDataStore.edit { it[Keys.LANGUAGE] = code }
    }

    suspend fun setChatContextConsent(consented: Boolean) {
        context.appDataStore.edit { it[Keys.CHAT_CONTEXT_CONSENT] = consented }
    }
}
