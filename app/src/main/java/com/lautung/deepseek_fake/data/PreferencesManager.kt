package com.lautung.deepseek_fake.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.preferencesDataStore: DataStore<Preferences> by preferencesDataStore(name = "app_preferences")

class PreferencesManager(private val context: Context) {

    companion object {
        private val LAST_CONVERSATION_ID = longPreferencesKey("last_conversation_id")
    }

    val lastConversationId: Flow<Long?> = context.preferencesDataStore.data.map { preferences ->
        preferences[LAST_CONVERSATION_ID]
    }

    suspend fun saveLastConversationId(conversationId: Long) {
        context.preferencesDataStore.edit { preferences ->
            preferences[LAST_CONVERSATION_ID] = conversationId
        }
    }

    suspend fun clearLastConversationId() {
        context.preferencesDataStore.edit { preferences ->
            preferences.remove(LAST_CONVERSATION_ID)
        }
    }
}
