package com.lautung.deepseek_fake.data

import com.google.gson.annotations.SerializedName

// Request model for DeepSeek API
data class ChatRequest(
    @SerializedName("model")
    val model: String = "deepseek-chat",
    @SerializedName("messages")
    val messages: List<Message>,
    @SerializedName("stream")
    val stream: Boolean = true,
    @SerializedName("tools")
    val tools: List<Tool>? = null
)

data class Message(
    @SerializedName("role")
    val role: String,
    @SerializedName("content")
    val content: String
)

// Response model for DeepSeek API (non-streaming)
data class ChatResponse(
    @SerializedName("id")
    val id: String,
    @SerializedName("object")
    val objectType: String,
    @SerializedName("created")
    val created: Long,
    @SerializedName("model")
    val model: String,
    @SerializedName("choices")
    val choices: List<Choice>,
    @SerializedName("usage")
    val usage: Usage?
)

data class Choice(
    @SerializedName("index")
    val index: Int,
    @SerializedName("message")
    val message: Message,
    @SerializedName("finish_reason")
    val finishReason: String?
)

data class Usage(
    @SerializedName("prompt_tokens")
    val promptTokens: Int,
    @SerializedName("completion_tokens")
    val completionTokens: Int,
    @SerializedName("total_tokens")
    val totalTokens: Int
)

// Stream response chunk
data class StreamChunk(
    @SerializedName("id")
    val id: String?,
    @SerializedName("object")
    val objectType: String?,
    @SerializedName("created")
    val created: Long?,
    @SerializedName("model")
    val model: String?,
    @SerializedName("choices")
    val choices: List<StreamChoice>?
)

data class StreamChoice(
    @SerializedName("index")
    val index: Int?,
    @SerializedName("delta")
    val delta: Delta?,
    @SerializedName("finish_reason")
    val finishReason: String?
)

data class Delta(
    @SerializedName("role")
    val role: String?,
    @SerializedName("content")
    val content: String?,
    @SerializedName("reasoning_content")
    val reasoningContent: String?,
    @SerializedName("tool_calls")
    val toolCalls: List<ToolCallChunk>?
)

// Tool call in stream response
data class ToolCallChunk(
    @SerializedName("index")
    val index: Int?,
    @SerializedName("id")
    val id: String?,
    @SerializedName("type")
    val type: String?,
    @SerializedName("function")
    val function: FunctionChunk?
)

data class FunctionChunk(
    @SerializedName("name")
    val name: String?,
    @SerializedName("arguments")
    val arguments: String?
)
