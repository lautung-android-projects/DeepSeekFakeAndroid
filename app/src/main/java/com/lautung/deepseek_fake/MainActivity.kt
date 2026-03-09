package com.lautung.deepseek_fake

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.lautung.deepseek_fake.data.LanguagePreferences
import com.lautung.deepseek_fake.data.toLocale
import com.lautung.deepseek_fake.ui.MainScreen
import com.lautung.deepseek_fake.ui.theme.DeepSeekFakeTheme
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Apply saved language before super.onCreate
        applySavedLanguage()

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DeepSeekFakeTheme {
                MainScreen()
            }
        }
    }

    private fun applySavedLanguage() {
        try {
            val languagePreferences = LanguagePreferences(this)
            val language = languagePreferences.language
            val locale = language.toLocale()

            val config = resources.configuration
            config.setLocale(locale)
            resources.updateConfiguration(config, resources.displayMetrics)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
