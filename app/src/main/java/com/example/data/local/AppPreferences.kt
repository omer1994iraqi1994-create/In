package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.appDataStore by preferencesDataStore(name = "recovery_ai_prefs")

data class UserPreferences(
    val isDarkTheme: Boolean = false,
    val languageCode: String = "ar", // "ar" or "en"
    val allowChatCaseContext: Boolean = false,
    val aiProviderMode: String = "LOCAL_ON_DEVICE", // "LOCAL_ON_DEVICE" or "CUSTOM_HTTPS_BACKEND"
    val customBackendUrl: String = "",
    val triageStatus: String = "",
    val triagePlatformId: String = "instagram",
    val triageDeadlineMillis: Long = 0L
)

class AppPreferences(private val context: Context) {
    private object Keys {
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val LANGUAGE = stringPreferencesKey("language_code")
        val CHAT_CONTEXT_CONSENT = booleanPreferencesKey("chat_context_consent")
        val AI_PROVIDER_MODE = stringPreferencesKey("ai_provider_mode")
        val CUSTOM_BACKEND_URL = stringPreferencesKey("custom_backend_url")
        val TRIAGE_STATUS = stringPreferencesKey("triage_status")
        val TRIAGE_PLATFORM_ID = stringPreferencesKey("triage_platform_id")
        val TRIAGE_DEADLINE_MILLIS = longPreferencesKey("triage_deadline_millis")
    }

    val preferences: Flow<UserPreferences> = context.appDataStore.data.map { prefs ->
        UserPreferences(
            isDarkTheme = prefs[Keys.DARK_THEME] ?: false,
            languageCode = prefs[Keys.LANGUAGE] ?: "ar",
            allowChatCaseContext = prefs[Keys.CHAT_CONTEXT_CONSENT] ?: false,
            aiProviderMode = prefs[Keys.AI_PROVIDER_MODE] ?: "LOCAL_ON_DEVICE",
            customBackendUrl = prefs[Keys.CUSTOM_BACKEND_URL] ?: "",
            triageStatus = prefs[Keys.TRIAGE_STATUS] ?: "",
            triagePlatformId = prefs[Keys.TRIAGE_PLATFORM_ID] ?: "instagram",
            triageDeadlineMillis = prefs[Keys.TRIAGE_DEADLINE_MILLIS] ?: 0L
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

    suspend fun setAiProviderConfig(mode: String, httpsUrl: String) {
        context.appDataStore.edit {
            it[Keys.AI_PROVIDER_MODE] = mode
            it[Keys.CUSTOM_BACKEND_URL] = httpsUrl.trim()
        }
    }

    suspend fun saveSituationTriage(status: String, platformId: String, deadlineMillis: Long) {
        context.appDataStore.edit {
            it[Keys.TRIAGE_STATUS] = status
            it[Keys.TRIAGE_PLATFORM_ID] = platformId
            it[Keys.TRIAGE_DEADLINE_MILLIS] = deadlineMillis
        }
    }

    suspend fun clearSituationTriage() {
        context.appDataStore.edit {
            it[Keys.TRIAGE_STATUS] = ""
            it[Keys.TRIAGE_DEADLINE_MILLIS] = 0L
        }
    }
}
