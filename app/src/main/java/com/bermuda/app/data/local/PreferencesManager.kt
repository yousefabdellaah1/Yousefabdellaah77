package com.bermuda.app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.bermuda.app.core.model.AppSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.IOException

private val Context.bermudaDataStore: DataStore<Preferences> by preferencesDataStore(name = "bermuda_preferences")

class PreferencesManager(private val context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val settingsKey = stringPreferencesKey("app_settings_json")

    val settingsFlow: Flow<AppSettings> = context.bermudaDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(androidx.datastore.preferences.core.emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            val raw = prefs[settingsKey] ?: return@map AppSettings()
            runCatching { json.decodeFromString<AppSettings>(raw) }.getOrDefault(AppSettings())
        }

    suspend fun updateSettings(transform: (AppSettings) -> AppSettings) {
        context.bermudaDataStore.edit { prefs ->
            val current = prefs[settingsKey]?.let {
                runCatching { json.decodeFromString<AppSettings>(it) }.getOrNull()
            } ?: AppSettings()
            val updated = transform(current)
            prefs[settingsKey] = json.encodeToString(updated)
        }
    }

    suspend fun replaceSettings(settings: AppSettings) {
        context.bermudaDataStore.edit { prefs ->
            prefs[settingsKey] = json.encodeToString(settings)
        }
    }
}
