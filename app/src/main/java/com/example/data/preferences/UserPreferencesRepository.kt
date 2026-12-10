package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "taskpulse_prefs")

class UserPreferencesRepository(private val context: Context) {
    private object Keys {
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val INITIAL_SEEDED = booleanPreferencesKey("initial_seeded")
    }

    val isDarkMode: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.DARK_MODE] ?: false
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.DARK_MODE] = enabled
        }
    }

    suspend fun isInitialSeeded(): Boolean {
        return context.dataStore.data.map { prefs -> prefs[Keys.INITIAL_SEEDED] ?: false }.first()
    }

    suspend fun markInitialSeeded() {
        context.dataStore.edit { prefs ->
            prefs[Keys.INITIAL_SEEDED] = true
        }
    }
}
