package com.tempuploader.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class ThemeMode {
    FOLLOW_SYSTEM,
    LIGHT,
    DARK
}

enum class FontOption {
    SYSTEM,
    NUNITO
}

data class ThemePreferences(
    val themeMode: ThemeMode = ThemeMode.FOLLOW_SYSTEM,
    val dynamicColor: Boolean = true,
    val expressiveColors: Boolean = false,
    val amoledMode: Boolean = false,
    val fontOption: FontOption = FontOption.NUNITO
)

val Context.themeDataStore: DataStore<Preferences> by preferencesDataStore(name = "theme_preferences")

class ThemePreferencesRepository(private val context: Context) {
    
    private object Keys {
        val THEME_MODE = intPreferencesKey("theme_mode")
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val EXPRESSIVE_COLORS = booleanPreferencesKey("expressive_colors")
        val AMOLED_MODE = booleanPreferencesKey("amoled_mode")
        val FONT_OPTION = intPreferencesKey("font_option")
    }
    
    val themePreferencesFlow: Flow<ThemePreferences> = context.themeDataStore.data.map { preferences ->
        ThemePreferences(
            themeMode = ThemeMode.entries[preferences[Keys.THEME_MODE] ?: 0],
            dynamicColor = preferences[Keys.DYNAMIC_COLOR] ?: true,
            expressiveColors = preferences[Keys.EXPRESSIVE_COLORS] ?: false,
            amoledMode = preferences[Keys.AMOLED_MODE] ?: false,
            fontOption = FontOption.entries[preferences[Keys.FONT_OPTION] ?: 1]
        )
    }
    
    suspend fun setThemeMode(mode: ThemeMode) {
        context.themeDataStore.edit { preferences ->
            preferences[Keys.THEME_MODE] = mode.ordinal
        }
    }
    
    suspend fun setDynamicColor(enabled: Boolean) {
        context.themeDataStore.edit { preferences ->
            preferences[Keys.DYNAMIC_COLOR] = enabled
        }
    }
    
    suspend fun setExpressiveColors(enabled: Boolean) {
        context.themeDataStore.edit { preferences ->
            preferences[Keys.EXPRESSIVE_COLORS] = enabled
        }
    }
    
    suspend fun setAmoledMode(enabled: Boolean) {
        context.themeDataStore.edit { preferences ->
            preferences[Keys.AMOLED_MODE] = enabled
        }
    }
    
    suspend fun setFontOption(option: FontOption) {
        context.themeDataStore.edit { preferences ->
            preferences[Keys.FONT_OPTION] = option.ordinal
        }
    }
}