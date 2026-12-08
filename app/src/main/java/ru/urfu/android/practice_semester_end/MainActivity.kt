package ru.urfu.android.practice_semester_end

import android.os.Bundle
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.view.WindowCompat
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import ru.urfu.android.practice_semester_end.presentation.MainScreen
import ru.urfu.android.practice_semester_end.ui.theme.PracticeSemesterEndTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val preferences = getSharedPreferences("appearance", MODE_PRIVATE)
        setContent {
            val systemDarkTheme = isSystemInDarkTheme()
            var themeOverride by remember {
                mutableStateOf(preferences.takeIf { it.contains("dark_theme") }?.getBoolean("dark_theme", false))
            }
            val darkTheme = themeOverride ?: systemDarkTheme
            SideEffect {
                WindowCompat.getInsetsController(window, window.decorView).apply {
                    isAppearanceLightStatusBars = !darkTheme
                    isAppearanceLightNavigationBars = !darkTheme
                }
            }
            PracticeSemesterEndTheme(darkTheme = darkTheme) {
                MainScreen(
                    darkTheme = darkTheme,
                    onThemeChange = { dark ->
                        preferences.edit().putBoolean("dark_theme", dark).apply()
                        themeOverride = dark
                    },
                )
            }
        }
    }
}
