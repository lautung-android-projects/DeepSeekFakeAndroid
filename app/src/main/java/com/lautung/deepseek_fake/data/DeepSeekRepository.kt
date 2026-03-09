package com.lautung.deepseek_fake.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

data class StreamResponse(
    val content: String,
    val reasoningContent: String?,
    val toolCalls: List<ToolCallResult>? = null
)

data class ToolCallResult(
    val id: String,
    val name: String,
    val arguments: String
)

class DeepSeekRepository(private val apiKeyManager: ApiKeyManager) {

    companion object {
        private const val DEEPSEEK_BASE_URL = "https://api.deepseek.com/"
        private const val MINIMAX_BASE_URL = "https://api.minimax.io/v1"
    }

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val searchService = SearchService()

    val apiKey: Flow<String?> = apiKeyManager.apiKey

    val provider: Flow<ChatProvider> = apiKeyManager.provider

    val model: Flow<String> = apiKeyManager.model

    suspend fun saveApiKey(apiKey: String) {
        apiKeyManager.saveApiKey(apiKey)
    }

    suspend fun saveProvider(provider: ChatProvider) {
        apiKeyManager.saveProvider(provider)
    }

    suspend fun saveModel(model: String) {
        apiKeyManager.saveModel(model)
    }

    suspend fun clearApiKey() {
        apiKeyManager.clearApiKey()
    }

    fun sendMessageStream(messages: List<Message>, provider: ChatProvider, model: String, apiKey: String): Flow<StreamResponse> = flow {
        sendMessageWithTools(messages, provider, model, apiKey, null).collect { response ->
            emit(response)
        }
    }.flowOn(Dispatchers.IO)

    fun sendMessageWithTools(
        messages: List<Message>,
        provider: ChatProvider,
        model: String,
        apiKey: String,
        tools: List<Tool>?
    ): Flow<StreamResponse> = flow {
        val baseUrl = when (provider) {
            ChatProvider.DEEPSEEK -> DEEPSEEK_BASE_URL
            ChatProvider.MINIMAX -> MINIMAX_BASE_URL
        }

        val request = ChatRequest(
            model = model,
            messages = messages,
            stream = true,
            tools = tools
        )

        // Create authenticated client with the API key
        val authenticatedClient = okHttpClient.newBuilder()
            .addInterceptor { chain ->
                val original = chain.request()
                val request = original.newBuilder()
                    .header("Authorization", "Bearer $apiKey")
                    .header("Content-Type", "application/json")
                    .method(original.method, original.body)
                    .build()
                chain.proceed(request)
            }
            .build()

        val authenticatedRetrofit = Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(authenticatedClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val service = authenticatedRetrofit.create(ApiService::class.java)

        val response = service.sendMessageStream(request)

        if (response.isSuccessful) {
            val body = response.body()
            body?.let { responseBody ->
                val buffer = java.io.BufferedReader(responseBody.charStream())
                var line: String?
                var fullContent = ""
                var fullReasoning = ""
                var toolCallId = ""
                var toolCallName = ""
                var toolCallArguments = ""

                while (buffer.readLine().also { line = it } != null) {
                    val trimmedLine = line?.trim() ?: continue
                    if (trimmedLine.startsWith("data: ")) {
                        val jsonData = trimmedLine.substring(6)
                        if (jsonData == "[DONE]") {
                            break
                        }
                        try {
                            val chunk = com.google.gson.Gson().fromJson(jsonData, StreamChunk::class.java)
                            val delta = chunk.choices?.firstOrNull()?.delta

                            val content = delta?.content
                            val reasoning = delta?.reasoningContent
                            val toolCalls = delta?.toolCalls

                            if (content != null) {
                                fullContent += content
                            }
                            if (reasoning != null) {
                                fullReasoning += reasoning
                            }

                            // Collect tool call information
                            if (toolCalls != null) {
                                for (toolCall in toolCalls) {
                                    if (toolCall.id != null) {
                                        toolCallId = toolCall.id
                                    }
                                    if (toolCall.function?.name != null) {
                                        toolCallName = toolCall.function.name
                                    }
                                    if (toolCall.function?.arguments != null) {
                                        toolCallArguments += toolCall.function.arguments
                                    }
                                }
                            }

                            val finishReason = chunk.choices?.firstOrNull()?.finishReason

                            if (content != null || reasoning != null || toolCalls != null) {
                                // Check if this is a tool call response
                                if (finishReason == "tool_calls" && toolCallId.isNotEmpty() && toolCallName.isNotEmpty()) {
                                    emit(StreamResponse(
                                        content = fullContent,
                                        reasoningContent = fullReasoning.ifEmpty { null },
                                        toolCalls = listOf(ToolCallResult(
                                            id = toolCallId,
                                            name = toolCallName,
                                            arguments = toolCallArguments
                                        ))
                                    ))
                                } else if (content != null || reasoning != null) {
                                    emit(StreamResponse(content = fullContent, reasoningContent = fullReasoning.ifEmpty { null }, toolCalls = null))
                                }
                            }
                        } catch (e: Exception) {
                            // Skip invalid JSON
                        }
                    }
                }
            }
        } else {
            emit(StreamResponse(content = "Error: ${response.code()} - ${response.message()}", reasoningContent = null, toolCalls = null))
        }
    }.flowOn(Dispatchers.IO)

    /**
     * Execute a tool call and return the result
     */
    suspend fun executeToolCall(toolCall: ToolCallResult): String {
        return when (toolCall.name) {
            "web_search" -> {
                val args = WebSearchTool.parseArguments(toolCall.arguments)
                if (args != null) {
                    searchService.search(args.query)
                } else {
                    "Error: Invalid search arguments"
                }
            }
            else -> "Error: Unknown tool ${toolCall.name}"
        }
    }
}