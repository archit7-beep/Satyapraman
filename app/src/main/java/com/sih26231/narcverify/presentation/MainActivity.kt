package com.sih26231.narcverify.presentation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.CompositionLocalProvider
import com.sih26231.narcverify.presentation.theme.LocalThemeToggle
import com.sih26231.narcverify.presentation.navigation.AppNavigation
import com.sih26231.narcverify.presentation.theme.SatyapramanTheme

/**
 * Main entry point activity for NarcVerify.
 *
 * Sets up edge-to-edge rendering with Jetpack Compose and
 * initializes the navigation graph within the forensic dark theme.
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val prefs = getSharedPreferences("SatyapramanPrefs", android.content.Context.MODE_PRIVATE)
        
        setContent {
            var isDarkTheme by remember { 
                mutableStateOf(prefs.getBoolean("isDarkTheme", false)) 
            }
            
            SatyapramanTheme(darkTheme = isDarkTheme) {
                CompositionLocalProvider(
                    LocalThemeToggle provides { 
                        isDarkTheme = !isDarkTheme
                        prefs.edit().putBoolean("isDarkTheme", isDarkTheme).apply()
                    }
                ) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = SatyapramanTheme.colors.DarkNavy
                    ) {
                        AppNavigation()
                    }
                }
            }
        }
    }
}

