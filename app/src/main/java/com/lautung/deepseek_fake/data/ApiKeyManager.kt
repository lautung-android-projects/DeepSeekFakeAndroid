package com.lautung.deepseek_fake.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "deepseek_settings")

class ApiKeyManager(private val context: Context) {

    companion object {
        private val API_KEY = stringPreferencesKey("api_key")
        private val PROVIDER = stringPreferencesKey("provider")
        private val MODEL = stringPreferencesKey("model")
    }

    val apiKey: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[API_KEY]
    }

    val provider: Flow<ChatProvider> = context.dataStore.data.map { preferences ->
        val providerStr = preferences[PROVIDER]
        try {
            ChatProvider.valueOf(providerStr ?: "DEEPSEEK")
        } catch (e: Exception) {
            ChatProvider.DEEPSEEK
        }
    }

    val model: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[MODEL] ?: "deepseek-chat"
    }

    suspend fun saveApiKey(apiKey: String) {
        context.dataStore.edit { preferences ->
            preferences[API_KEY] = apiKey
        }
    }

    suspend fun saveProvider(provider: ChatProvider) {
        context.dataStore.edit { preferences ->
            preferences[PROVIDER] = provider.name
        }
    }

    suspend fun saveModel(model: String) {
        context.dataStore.edit { preferences ->
            preferences[MODEL] = model
        }
    }

    suspend fun clearApiKey() {
        context.dataStore.edit { preferences ->
            preferences.remove(API_KEY)
        }
    }
}