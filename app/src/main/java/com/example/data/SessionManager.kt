package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.shortsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "karthik_shorts_prefs"
)

class SessionManager(private val context: Context) {
    private val keyUserId = stringPreferencesKey("current_user_id")
    private val keyMuted = booleanPreferencesKey("is_muted")

    val currentUserIdFlow: Flow<String?> = context.shortsDataStore.data.map { prefs ->
        prefs[keyUserId]?.takeIf { it.isNotBlank() }
    }

    val isMutedFlow: Flow<Boolean> = context.shortsDataStore.data.map { prefs ->
        prefs[keyMuted] ?: false
    }

    suspend fun setCurrentUserId(userId: String?) {
        context.shortsDataStore.edit { prefs ->
            if (userId.isNullOrBlank()) {
                prefs.remove(keyUserId)
            } else {
                prefs[keyUserId] = userId
            }
        }
    }

    suspend fun setMuted(muted: Boolean) {
        context.shortsDataStore.edit { prefs ->
            prefs[keyMuted] = muted
        }
    }
}
