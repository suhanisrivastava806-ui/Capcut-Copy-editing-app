package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.studioDataStore by preferencesDataStore(name = "cutstudio_prefs")

data class StudioSettings(
    val useDynamicColor: Boolean = false,
    val darkTheme: Boolean = true,
    val defaultResolution: ExportResolution = ExportResolution.UHD_4K,
    val snapToGrid: Boolean = true
)

class StudioPreferences(private val context: Context) {
    private val keyDynamicColor = booleanPreferencesKey("use_dynamic_color")
    private val keyDarkTheme = booleanPreferencesKey("dark_theme")
    private val keyDefaultRes = stringPreferencesKey("default_resolution")
    private val keySnapGrid = booleanPreferencesKey("snap_to_grid")

    val settings: Flow<StudioSettings> = context.studioDataStore.data.map { prefs ->
        val resName = prefs[keyDefaultRes] ?: ExportResolution.UHD_4K.name
        val res = runCatching { ExportResolution.valueOf(resName) }.getOrDefault(ExportResolution.UHD_4K)
        StudioSettings(
            useDynamicColor = prefs[keyDynamicColor] ?: false,
            darkTheme = prefs[keyDarkTheme] ?: true,
            defaultResolution = res,
            snapToGrid = prefs[keySnapGrid] ?: true
        )
    }

    suspend fun setDynamicColor(enabled: Boolean) {
        context.studioDataStore.edit { it[keyDynamicColor] = enabled }
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.studioDataStore.edit { it[keyDarkTheme] = enabled }
    }

    suspend fun setDefaultResolution(resolution: ExportResolution) {
        context.studioDataStore.edit { it[keyDefaultRes] = resolution.name }
    }

    suspend fun setSnapToGrid(enabled: Boolean) {
        context.studioDataStore.edit { it[keySnapGrid] = enabled }
    }
}
