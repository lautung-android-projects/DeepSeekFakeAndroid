package com.lautung.deepseek_fake.ui

import android.app.Application
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.lautung.deepseek_fake.data.ApiKeyManager
import com.lautung.deepseek_fake.data.DeepSeekRepository
import com.lautung.deepseek_fake.data.LanguagePreferences
import com.lautung.deepseek_fake.data.ThemeMode
import com.lautung.deepseek_fake.data.ThemePreferences
import com.lautung.deepseek_fake.ui.screens.ChatScreen
import com.lautung.deepseek_fake.ui.screens.ConversationListScreen
import com.lautung.deepseek_fake.ui.screens.SearchScreen
import com.lautung.deepseek_fake.ui.screens.SettingsScreen
import com.lautung.deepseek_fake.ui.theme.DeepSeekFakeTheme

sealed class Screen(val route: String) {
    data object Chat : Screen("chat")
    data object Settings : Screen("settings")
    data object Conversations : Screen("conversations")
    data object Search : Screen("search")
}

@Composable
fun MainScreen() {
    val context = LocalContext.current
    val application = context.applicationContext as Application
    val apiKeyManager = remember { ApiKeyManager(context) }
    val repository = remember { DeepSeekRepository(apiKeyManager) }
    val themePreferences = remember { ThemePreferences(context) }
    val languagePreferences = remember { LanguagePreferences(context) }
    val viewModel: ChatViewModel = viewModel(
        factory = ChatViewModel.Factory(application, repository)
    )

    // Collect theme mode
    val themeMode by themePreferences.themeMode.collectAsState(initial = ThemeMode.SYSTEM)
    val isDarkTheme = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    val navController = rememberNavController()

    DeepSeekFakeTheme(darkTheme = isDarkTheme) {
        NavHost(
            navController = navController,
            startDestination = Screen.Chat.route
        ) {
            composable(Screen.Chat.route) {
                ChatScreen(
                    viewModel = viewModel,
                    onNavigateToSettings = { navController.navigate(Screen.Settings.route) },
                    onNavigateToConversations = { navController.navigate(Screen.Conversations.route) },
                    onNavigateToSearch = { navController.navigate(Screen.Search.route) }
                )
            }
            composable(Screen.Settings.route) {
                SettingsScreen(
                    viewModel = viewModel,
                    themePreferences = themePreferences,
                    languagePreferences = languagePreferences,
                    onNavigateBack = { navController.popBackStack() },
                    onLanguageChanged = {
                        // Recreate activity to apply language change
                        (context as? android.app.Activity)?.recreate()
                    }
                )
            }
            composable(Screen.Conversations.route) {
                ConversationListScreen(
                    viewModel = viewModel,
                    onNavigateBack = { navController.popBackStack() },
                    onConversationSelected = { conversationId ->
                        viewModel.loadConversation(conversationId)
                        navController.popBackStack()
                    }
                )
            }
            composable(Screen.Search.route) {
                SearchScreen(
                    viewModel = viewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
    }
}
