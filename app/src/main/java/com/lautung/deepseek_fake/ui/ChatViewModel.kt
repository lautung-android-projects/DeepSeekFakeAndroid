package com.lautung.deepseek_fake.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.lautung.deepseek_fake.data.ChatProvider
import com.lautung.deepseek_fake.data.DeepSeekRepository
import com.lautung.deepseek_fake.data.Message
import com.lautung.deepseek_fake.data.PreferencesManager
import com.lautung.deepseek_fake.data.ToolCallResult
import com.lautung.deepseek_fake.data.ToolMessage
import com.lautung.deepseek_fake.data.WebSearchTool
import com.lautung.deepseek_fake.data.local.ChatDatabase
import com.lautung.deepseek_fake.data.local.ConversationDao
import com.lautung.deepseek_fake.data.local.ConversationEntity
import com.lautung.deepseek_fake.data.local.MessageDao
import com.lautung.deepseek_fake.data.local.MessageEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

data class ChatMessage(
    val content: String,
    val isUser: Boolean,
    val isStreaming: Boolean = false,
    val reasoningContent: String? = null
)

data class Conversation(
    val id: Long,
    val title: String,
    val createdAt: Long,
    val updatedAt: Long
)

class ChatViewModel(
    application: Application,
    private val repository: DeepSeekRepository
) : AndroidViewModel(application) {

    private val database = ChatDatabase.getDatabase(application)
    private val conversationDao: ConversationDao = database.conversationDao()
    private val messageDao: MessageDao = database.messageDao()
    private val preferencesManager = PreferencesManager(application)

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private val _conversations = MutableStateFlow<List<Conversation>>(emptyList())
    val conversations: StateFlow<List<Conversation>> = _conversations.asStateFlow()

    private val _currentConversationId = MutableStateFlow<Long?>(null)
    val currentConversationId: StateFlow<Long?> = _currentConversationId.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _apiKey = MutableStateFlow<String?>(null)
    val apiKey: StateFlow<String?> = _apiKey.asStateFlow()

    private val _hasApiKey = MutableStateFlow(false)
    val hasApiKey: StateFlow<Boolean> = _hasApiKey.asStateFlow()

    private val _provider = MutableStateFlow(ChatProvider.DEEPSEEK)
    val provider: StateFlow<ChatProvider> = _provider.asStateFlow()

    private val _model = MutableStateFlow("deepseek-chat")
    val model: StateFlow<String> = _model.asStateFlow()

    private val _deepThinkingEnabled = MutableStateFlow(false)
    val deepThinkingEnabled: StateFlow<Boolean> = _deepThinkingEnabled.asStateFlow()

    private val _webSearchEnabled = MutableStateFlow(false)
    val webSearchEnabled: StateFlow<Boolean> = _webSearchEnabled.asStateFlow()

    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

    private val _searchResults = MutableStateFlow<List<ChatMessage>>(emptyList())
    val searchResults: StateFlow<List<ChatMessage>> = _searchResults.asStateFlow()

    init {
        loadApiKey()
        loadProvider()
        loadModel()
        loadConversations()
        restoreLastConversation()
    }

    private fun restoreLastConversation() {
        viewModelScope.launch {
            val lastConversationId = preferencesManager.lastConversationId.firstOrNull()
            if (lastConversationId != null) {
                // Check if the conversation still exists
                val conversation = conversationDao.getConversationById(lastConversationId)
                if (conversation != null) {
                    loadConversation(lastConversationId)
                }
            }
        }
    }

    private fun loadConversations() {
        viewModelScope.launch {
            conversationDao.getAllConversations().collect { entities ->
                _conversations.value = entities.map { entity ->
                    Conversation(
                        id = entity.id,
                        title = entity.title,
                        createdAt = entity.createdAt,
                        updatedAt = entity.updatedAt
                    )
                }
            }
        }
    }

    private fun loadApiKey() {
        viewModelScope.launch {
            repository.apiKey.collect { key ->
                _apiKey.value = key
                _hasApiKey.value = !key.isNullOrEmpty()
            }
        }
    }

    private fun loadProvider() {
        viewModelScope.launch {
            repository.provider.collect { prov ->
                _provider.value = prov
            }
        }
    }

    private fun loadModel() {
        viewModelScope.launch {
            repository.model.collect { mod ->
                _model.value = mod
            }
        }
    }

    fun saveApiKey(apiKey: String) {
        viewModelScope.launch {
            repository.saveApiKey(apiKey)
        }
    }

    fun saveProvider(provider: ChatProvider) {
        viewModelScope.launch {
            repository.saveProvider(provider)
            val defaultModel = when (provider) {
                ChatProvider.DEEPSEEK -> "deepseek-chat"
                ChatProvider.MINIMAX -> "MiniMax-M2"
            }
            repository.saveModel(defaultModel)
        }
    }

    fun saveModel(model: String) {
        viewModelScope.launch {
            repository.saveModel(model)
        }
    }

    fun clearApiKey() {
        viewModelScope.launch {
            repository.clearApiKey()
        }
    }

    fun setDeepThinking(enabled: Boolean) {
        _deepThinkingEnabled.value = enabled
    }

    fun setWebSearch(enabled: Boolean) {
        _webSearchEnabled.value = enabled
    }

    fun createNewConversation() {
        viewModelScope.launch {
            val newConversation = ConversationEntity(
                title = "New Conversation"
            )
            val id = conversationDao.insertConversation(newConversation)
            _currentConversationId.value = id
            _messages.value = emptyList()
            preferencesManager.saveLastConversationId(id)
        }
    }

    fun loadConversation(conversationId: Long) {
        viewModelScope.launch {
            _currentConversationId.value = conversationId
            val messages = messageDao.getMessagesForConversationOnce(conversationId)
            _messages.value = messages.map { entity ->
                ChatMessage(
                    content = entity.content,
                    isUser = entity.isUser,
                    isStreaming = false,
                    reasoningContent = entity.reasoningContent
                )
            }
            conversationDao.updateTimestamp(conversationId)
            preferencesManager.saveLastConversationId(conversationId)
        }
    }

    fun deleteConversation(conversationId: Long) {
        viewModelScope.launch {
            conversationDao.deleteConversationById(conversationId)
            if (_currentConversationId.value == conversationId) {
                _currentConversationId.value = null
                _messages.value = emptyList()
            }
        }
    }

    fun sendMessage(content: String) {
        if (content.isBlank() || _isLoading.value) return

        val conversationId = _currentConversationId.value
        if (conversationId == null) {
            viewModelScope.launch {
                val newConversation = ConversationEntity(
                    title = content.take(50).ifEmpty { "New Conversation" }
                )
                val id = conversationDao.insertConversation(newConversation)
                _currentConversationId.value = id
                sendMessageWithConversation(id, content)
            }
        } else {
            sendMessageWithConversation(conversationId, content)
        }
    }

    private fun sendMessageWithConversation(conversationId: Long, content: String) {
        val userMessage = ChatMessage(content = content, isUser = true)
        _messages.value = _messages.value + userMessage

        // Save user message to database
        viewModelScope.launch {
            messageDao.insertMessage(
                MessageEntity(
                    conversationId = conversationId,
                    content = content,
                    isUser = true
                )
            )
            conversationDao.updateTimestamp(conversationId)
        }

        val currentApiKey = _apiKey.value ?: return
        val currentProvider = _provider.value
        val currentModel = _model.value
        val useWebSearch = _webSearchEnabled.value

        viewModelScope.launch {
            _isLoading.value = true

            // Create assistant message placeholder
            val assistantMessage = ChatMessage(
                content = "",
                isUser = false,
                isStreaming = true,
                reasoningContent = null
            )
            _messages.value = _messages.value + assistantMessage

            try {
                val conversationHistory = _messages.value
                    .filter { !it.isStreaming }
                    .map { Message(if (it.isUser) "user" else "assistant", it.content) }

                // Get tools if web search is enabled
                val tools = if (useWebSearch) listOf(WebSearchTool.getToolDefinition()) else null

                var fullContent = ""
                var fullReasoning: String? = null
                var toolCalls: List<ToolCallResult>? = null

                // First call - may trigger tool calls
                repository.sendMessageWithTools(conversationHistory, currentProvider, currentModel, currentApiKey, tools).collect { response ->
                    fullContent = response.content
                    fullReasoning = response.reasoningContent
                    toolCalls = response.toolCalls

                    _messages.value = _messages.value.toMutableList().apply {
                        removeAt(lastIndex)
                        add(ChatMessage(
                            content = fullContent,
                            isUser = false,
                            isStreaming = true,
                            reasoningContent = fullReasoning
                        ))
                    }
                }

                // Check if there are tool calls to execute
                if (toolCalls != null && toolCalls!!.isNotEmpty() && useWebSearch) {
                    // Remove the assistant message with tool call
                    _messages.value = _messages.value.toMutableList().apply {
                        if (lastIndex >= 0 && this[lastIndex].isStreaming) {
                            removeAt(lastIndex)
                        }
                    }

                    // Execute tool calls
                    for (toolCall in toolCalls!!) {
                        if (toolCall.name == "web_search") {
                            _isSearching.value = true
                            // Add searching indicator
                            val searchingMessage = ChatMessage(
                                content = "Searching the web...",
                                isUser = false,
                                isStreaming = false,
                                reasoningContent = null
                            )
                            _messages.value = _messages.value + searchingMessage

                            // Execute the search
                            val searchResult = repository.executeToolCall(toolCall)

                            // Remove searching message
                            _messages.value = _messages.value.toMutableList().apply {
                                if (lastIndex >= 0 && !this[lastIndex].isUser && this[lastIndex].content == "Searching the web...") {
                                    removeAt(lastIndex)
                                }
                            }
                            _isSearching.value = false

                            // Add tool message to conversation
                            val updatedHistory = conversationHistory.toMutableList()
                            updatedHistory.add(Message("assistant", fullContent))
                            updatedHistory.add(Message("tool", searchResult))

                            // Get final response with tool results
                            val finalMessage = ChatMessage(
                                content = "",
                                isUser = false,
                                isStreaming = true,
                                reasoningContent = null
                            )
                            _messages.value = _messages.value + finalMessage

                            var finalContent = ""
                            var finalReasoning: String? = null

                            repository.sendMessageWithTools(updatedHistory, currentProvider, currentModel, currentApiKey, null).collect { response ->
                                finalContent = response.content
                                finalReasoning = response.reasoningContent

                                _messages.value = _messages.value.toMutableList().apply {
                                    if (lastIndex >= 0 && this[lastIndex].isStreaming) {
                                        removeAt(lastIndex)
                                    }
                                    add(ChatMessage(
                                        content = finalContent,
                                        isUser = false,
                                        isStreaming = true,
                                        reasoningContent = finalReasoning
                                    ))
                                }
                            }

                            fullContent = finalContent
                            fullReasoning = finalReasoning
                        }
                    }
                }

                // Mark streaming complete and save to database
                val finalContent = fullContent
                val finalReasoning = fullReasoning

                _messages.value = _messages.value.toMutableList().apply {
                    if (lastIndex >= 0 && this[lastIndex].isStreaming) {
                        removeAt(lastIndex)
                    }
                    add(ChatMessage(
                        content = finalContent,
                        isUser = false,
                        isStreaming = false,
                        reasoningContent = finalReasoning
                    ))
                }

                // Save assistant message to database
                messageDao.insertMessage(
                    MessageEntity(
                        conversationId = conversationId,
                        content = finalContent,
                        reasoningContent = finalReasoning,
                        isUser = false
                    )
                )

                // Update conversation title if it's still the default
                val conversation = conversationDao.getConversationById(conversationId)
                if (conversation != null && conversation.title == "New Conversation" && finalContent.isNotEmpty()) {
                    val title = finalContent.take(50).replace("\n", " ").ifEmpty { "New Conversation" }
                    conversationDao.updateTitle(conversationId, title)
                }

            } catch (e: Exception) {
                _messages.value = _messages.value.toMutableList().apply {
                    if (isNotEmpty() && last().isStreaming) {
                        removeAt(lastIndex)
                    }
                    add(ChatMessage(
                        content = "Error: ${e.message ?: "Unknown error"}",
                        isUser = false,
                        isStreaming = false
                    ))
                }
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearMessages() {
        val conversationId = _currentConversationId.value
        if (conversationId != null) {
            viewModelScope.launch {
                messageDao.deleteMessagesForConversation(conversationId)
            }
        }
        _messages.value = emptyList()
    }

    fun clearCurrentConversation() {
        val conversationId = _currentConversationId.value
        if (conversationId != null) {
            viewModelScope.launch {
                messageDao.deleteMessagesForConversation(conversationId)
                conversationDao.deleteConversationById(conversationId)
            }
        }
        _messages.value = emptyList()
        _currentConversationId.value = null
    }

    suspend fun exportChatHistory(): String {
        val conversationId = _currentConversationId.value
        if (conversationId == null || _messages.value.isEmpty()) {
            return ""
        }

        val conversation = conversationDao.getConversationById(conversationId)
        val title = conversation?.title ?: "Untitled Conversation"

        val sb = StringBuilder()
        sb.appendLine("=" .repeat(50))
        sb.appendLine("Conversation: $title")
        sb.appendLine("=" .repeat(50))
        sb.appendLine()

        for (message in _messages.value) {
            val speaker = if (message.isUser) "User" else "Assistant"
            sb.appendLine("[$speaker]")
            sb.appendLine(message.content)
            if (!message.reasoningContent.isNullOrEmpty()) {
                sb.appendLine("[Reasoning]")
                sb.appendLine(message.reasoningContent)
            }
            sb.appendLine("-".repeat(30))
            sb.appendLine()
        }

        return sb.toString()
    }

    fun searchMessages(query: String) {
        if (query.isBlank()) {
            _searchResults.value = emptyList()
            return
        }

        viewModelScope.launch {
            messageDao.searchMessages(query).collect { entities ->
                _searchResults.value = entities.map { entity ->
                    ChatMessage(
                        content = entity.content,
                        isUser = entity.isUser,
                        isStreaming = false,
                        reasoningContent = entity.reasoningContent
                    )
                }
            }
        }
    }

    fun clearSearch() {
        _searchResults.value = emptyList()
    }

    class Factory(
        private val application: Application,
        private val repository: DeepSeekRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(ChatViewModel::class.java)) {
                return ChatViewModel(application, repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
