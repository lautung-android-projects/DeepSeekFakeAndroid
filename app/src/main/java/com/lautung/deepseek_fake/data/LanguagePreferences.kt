package com.lautung.deepseek_fake.data

import android.content.Context
import android.content.SharedPreferences
import java.util.Locale

enum class AppLanguage(val code: String, val displayName: String, val displayNameEn: String) {
    AUTO("auto", "跟随系统", "System"),
    CHINESE("zh", "中文", "Chinese"),
    ENGLISH("en", "English", "English");

    companion object {
        fun fromCode(code: String): AppLanguage {
            return entries.find { it.code == code } ?: AUTO
        }
    }
}

class LanguagePreferences(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences("language_settings", Context.MODE_PRIVATE)

    val language: AppLanguage
        get() {
            val code = prefs.getString(LANGUAGE_KEY, "auto") ?: "auto"
            return AppLanguage.fromCode(code)
        }

    fun saveLanguage(language: AppLanguage) {
        prefs.edit().putString(LANGUAGE_KEY, language.code).apply()
    }

    fun saveLanguageSync(language: AppLanguage) {
        prefs.edit().putString(LANGUAGE_KEY, language.code).commit()
    }

    companion object {
        private const val LANGUAGE_KEY = "language_code"
    }
}

// Extension to get locale from AppLanguage
fun AppLanguage.toLocale(): Locale {
    return when (this) {
        AppLanguage.CHINESE -> Locale.SIMPLIFIED_CHINESE
        AppLanguage.ENGLISH -> Locale.ENGLISH
        AppLanguage.AUTO -> Locale.getDefault()
    }
}
