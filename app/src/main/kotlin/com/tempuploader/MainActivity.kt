package com.tempuploader

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tempuploader.data.preferences.ThemeMode
import com.tempuploader.data.preferences.ThemePreferencesRepository
import com.tempuploader.presentation.ui.components.AppNavigation
import com.tempuploader.presentation.ui.theme.TempUploaderTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = this@MainActivity
            val repository = remember { ThemePreferencesRepository(context) }
            val preferences by repository.themePreferencesFlow.collectAsStateWithLifecycle(
                initialValue = com.tempuploader.data.preferences.ThemePreferences()
            )
            
            val darkTheme = when (preferences.themeMode) {
                ThemeMode.FOLLOW_SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            
            TempUploaderTheme(
                darkTheme = darkTheme,
                dynamicColor = preferences.dynamicColor,
                expressiveColors = preferences.expressiveColors,
                amoledMode = preferences.amoledMode,
                fontOption = preferences.fontOption
            ) {
                AppNavigation()
            }
        }
    }
}