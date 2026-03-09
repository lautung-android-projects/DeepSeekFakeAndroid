package com.lautung.deepseek_fake.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import com.lautung.deepseek_fake.R
import com.lautung.deepseek_fake.data.AppLanguage
import com.lautung.deepseek_fake.data.ChatProvider
import com.lautung.deepseek_fake.data.LanguagePreferences
import com.lautung.deepseek_fake.data.ModelInfo
import com.lautung.deepseek_fake.data.ProviderModels
import com.lautung.deepseek_fake.data.ThemeMode
import com.lautung.deepseek_fake.data.ThemePreferences
import com.lautung.deepseek_fake.ui.ChatViewModel
import com.lautung.deepseek_fake.ui.theme.DeepSeekError
import java.util.Locale

// Helper function to get display name based on current locale
@Composable
private fun AppLanguage.getDisplayName(): String {
    return if (Locale.getDefault().language == "zh") {
        displayName
    } else {
        displayNameEn
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: ChatViewModel,
    themePreferences: ThemePreferences,
    languagePreferences: LanguagePreferences,
    onNavigateBack: () -> Unit,
    onLanguageChanged: () -> Unit
) {
    val apiKey by viewModel.apiKey.collectAsState()
    val hasApiKey by viewModel.hasApiKey.collectAsState()
    val currentProvider by viewModel.provider.collectAsState()
    val currentModel by viewModel.model.collectAsState()
    val currentThemeMode by themePreferences.themeMode.collectAsState(initial = ThemeMode.SYSTEM)
    val currentLanguage = languagePreferences.language
    val webSearchEnabled by viewModel.webSearchEnabled.collectAsState(initial = false)

    var inputApiKey by remember { mutableStateOf(apiKey ?: "") }
    var passwordVisible by remember { mutableStateOf(false) }
    var providerExpanded by remember { mutableStateOf(false) }
    var modelExpanded by remember { mutableStateOf(false) }
    var themeExpanded by remember { mutableStateOf(false) }
    var languageExpanded by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                    navigationIconContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Language Selection
            Text(
                text = stringResource(R.string.language),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Box {
                        OutlinedTextField(
                            value = currentLanguage.getDisplayName(),
                            onValueChange = {},
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { languageExpanded = true },
                            readOnly = true,
                            enabled = false,
                            colors = OutlinedTextFieldDefaults.colors(
                                disabledTextColor = MaterialTheme.colorScheme.onBackground,
                                disabledBorderColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.3f),
                                disabledContainerColor = MaterialTheme.colorScheme.surface,
                                disabledLabelColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                            ),
                            trailingIcon = {
                                TextButton(onClick = { languageExpanded = true }) {
                                    Text(stringResource(R.string.change), color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        )
                        DropdownMenu(
                            expanded = languageExpanded,
                            onDismissRequest = { languageExpanded = false }
                        ) {
                            AppLanguage.entries.forEach { language ->
                                DropdownMenuItem(
                                    text = { Text(language.getDisplayName()) },
                                    onClick = {
                                        // Use synchronous save to ensure it's saved before restart
                                        languagePreferences.saveLanguageSync(language)
                                        languageExpanded = false
                                        onLanguageChanged()
                                    },
                                    trailingIcon = {
                                        if (language == currentLanguage) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Theme Selection
            Text(
                text = stringResource(R.string.theme),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Box {
                        OutlinedTextField(
                            value = when (currentThemeMode) {
                                ThemeMode.DARK -> stringResource(R.string.theme_dark)
                                ThemeMode.LIGHT -> stringResource(R.string.theme_light)
                                ThemeMode.SYSTEM -> stringResource(R.string.theme_system)
                            },
                            onValueChange = {},
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { themeExpanded = true },
                            readOnly = true,
                            enabled = false,
                            colors = OutlinedTextFieldDefaults.colors(
                                disabledTextColor = MaterialTheme.colorScheme.onBackground,
                                disabledBorderColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.3f),
                                disabledContainerColor = MaterialTheme.colorScheme.surface,
                                disabledLabelColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                            ),
                            trailingIcon = {
                                TextButton(onClick = { themeExpanded = true }) {
                                    Text(stringResource(R.string.change), color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        )
                        DropdownMenu(
                            expanded = themeExpanded,
                            onDismissRequest = { themeExpanded = false }
                        ) {
                            ThemeMode.entries.forEach { mode ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            when (mode) {
                                                ThemeMode.DARK -> stringResource(R.string.theme_dark)
                                                ThemeMode.LIGHT -> stringResource(R.string.theme_light)
                                                ThemeMode.SYSTEM -> stringResource(R.string.theme_system)
                                            }
                                        )
                                    },
                                    onClick = {
                                        coroutineScope.launch {
                                            themePreferences.saveThemeMode(mode)
                                        }
                                        themeExpanded = false
                                    },
                                    trailingIcon = {
                                        if (mode == currentThemeMode) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Provider Selection
            Text(
                text = stringResource(R.string.ai_provider),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    var expanded by remember { mutableStateOf(false) }
                    val providers = ChatProvider.entries

                    Box {
                        OutlinedTextField(
                            value = when (currentProvider) {
                                ChatProvider.DEEPSEEK -> stringResource(R.string.provider_deepseek)
                                ChatProvider.MINIMAX -> stringResource(R.string.provider_minimax)
                            },
                            onValueChange = {},
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { expanded = true },
                            readOnly = true,
                            enabled = false,
                            colors = OutlinedTextFieldDefaults.colors(
                                disabledTextColor = MaterialTheme.colorScheme.onBackground,
                                disabledBorderColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.3f),
                                disabledContainerColor = MaterialTheme.colorScheme.surface,
                                disabledLabelColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                            ),
                            trailingIcon = {
                                TextButton(onClick = { expanded = true }) {
                                    Text(stringResource(R.string.change), color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        )
                        DropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            providers.forEach { provider ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            when (provider) {
                                                ChatProvider.DEEPSEEK -> stringResource(R.string.provider_deepseek)
                                                ChatProvider.MINIMAX -> stringResource(R.string.provider_minimax)
                                            }
                                        )
                                    },
                                    onClick = {
                                        viewModel.saveProvider(provider)
                                        expanded = false
                                    },
                                    trailingIcon = {
                                        if (provider == currentProvider) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Model Selection
            Text(
                text = stringResource(R.string.model),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(8.dp))

            var modelListExpanded by remember { mutableStateOf(false) }
            val modelList = ProviderModels.getModels(currentProvider)

            Box {
                OutlinedTextField(
                    value = modelList.find { it.id == currentModel }?.name ?: currentModel,
                    onValueChange = {},
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { modelListExpanded = true },
                    readOnly = true,
                    enabled = false,
                    colors = OutlinedTextFieldDefaults.colors(
                        disabledTextColor = MaterialTheme.colorScheme.onBackground,
                        disabledBorderColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.3f),
                        disabledContainerColor = MaterialTheme.colorScheme.surface,
                        disabledLabelColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                    ),
                    trailingIcon = {
                        TextButton(onClick = { modelListExpanded = true }) {
                            Text(stringResource(R.string.change), color = MaterialTheme.colorScheme.primary)
                        }
                    }
                )
                DropdownMenu(
                    expanded = modelListExpanded,
                    onDismissRequest = { modelListExpanded = false }
                ) {
                    modelList.forEach { modelInfo ->
                        DropdownMenuItem(
                            text = { Text(modelInfo.name) },
                            onClick = {
                                viewModel.saveModel(modelInfo.id)
                                modelListExpanded = false
                            },
                            trailingIcon = {
                                if (modelInfo.id == currentModel) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Web Search Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.web_search),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = stringResource(R.string.enable_web_search),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                    )
                }
                Switch(
                    checked = webSearchEnabled,
                    onCheckedChange = { viewModel.setWebSearch(it) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = MaterialTheme.colorScheme.primary,
                        checkedTrackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                    )
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // API Key
            Text(
                text = stringResource(R.string.api_key),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(8.dp))

            val apiKeyHint = when (currentProvider) {
                ChatProvider.DEEPSEEK -> "sk-... (from deepseek.com)"
                ChatProvider.MINIMAX -> stringResource(R.string.api_key_minimax)
            }

            Text(
                text = "Enter your API key for ${when (currentProvider) {
                    ChatProvider.DEEPSEEK -> stringResource(R.string.provider_deepseek)
                    ChatProvider.MINIMAX -> stringResource(R.string.provider_minimax)
                }} to use the chat.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = inputApiKey,
                onValueChange = { inputApiKey = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.api_key)) },
                placeholder = { Text(apiKeyHint) },
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                trailingIcon = {
                    TextButton(onClick = { passwordVisible = !passwordVisible }) {
                        Text(
                            text = if (passwordVisible) stringResource(R.string.hide) else stringResource(R.string.show),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.3f),
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    cursorColor = MaterialTheme.colorScheme.primary,
                    focusedTextColor = MaterialTheme.colorScheme.onBackground,
                    unfocusedTextColor = MaterialTheme.colorScheme.onBackground,
                    focusedLabelColor = MaterialTheme.colorScheme.primary,
                    unfocusedLabelColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                    focusedPlaceholderColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f),
                    unfocusedPlaceholderColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f)
                ),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    if (inputApiKey.isNotBlank()) {
                        viewModel.saveApiKey(inputApiKey.trim())
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = inputApiKey.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    disabledContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                )
            ) {
                Text(
                    text = if (hasApiKey) stringResource(R.string.update_api_key) else stringResource(R.string.save_api_key),
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }

            if (hasApiKey) {
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedButton(
                    onClick = {
                        viewModel.clearApiKey()
                        inputApiKey = ""
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = DeepSeekError
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = null,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Text(stringResource(R.string.remove_api_key))
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Status
            Text(
                text = stringResource(R.string.current_status),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = buildString {
                    append(stringResource(R.string.provider))
                    append(": ")
                    append(
                        when (currentProvider) {
                            ChatProvider.DEEPSEEK -> stringResource(R.string.provider_deepseek)
                            ChatProvider.MINIMAX -> stringResource(R.string.provider_minimax)
                        }
                    )
                    append("\n")
                    append(stringResource(R.string.model))
                    append(": ")
                    append(modelList.find { it.id == currentModel }?.name ?: currentModel)
                    append("\n")
                    append(stringResource(R.string.api_key))
                    append(": ")
                    append(if (hasApiKey) stringResource(R.string.api_key_status_configured) else stringResource(R.string.api_key_status_not_set))
                },
                style = MaterialTheme.typography.bodyMedium,
                color = if (hasApiKey) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
            )
        }
    }
}