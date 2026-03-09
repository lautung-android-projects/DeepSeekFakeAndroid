package com.lautung.deepseek_fake.data

import com.google.gson.annotations.SerializedName

/**
 * Tool definition for web search function calling
 */
object WebSearchTool {

    /**
     * Get the tool definition to be sent to the API
     */
    fun getToolDefinition(): Tool {
        return Tool(
            type = "function",
            function = FunctionDefinition(
                name = "web_search",
                description = "Search the web for current information. Use this when you need up-to-date information or facts that may not be in your training data. Returns search results with titles, URLs, and snippets.",
                parameters = ObjectProperty(
                    type = "object",
                    properties = mapOf(
                        "query" to StringProperty(
                            type = "string",
                            description = "The search query to find information on the web"
                        )
                    ),
                    required = listOf("query")
                )
            )
        )
    }

    /**
     * Parse tool call arguments from JSON string
     */
    fun parseArguments(json: String): WebSearchArgs? {
        return try {
            com.google.gson.Gson().fromJson(json, WebSearchArgs::class.java)
        } catch (e: Exception) {
            null
        }
    }
}

/**
 * Arguments for web search tool
 */
data class WebSearchArgs(
    @SerializedName("query")
    val query: String
)

// Tool-related data classes for API requests/responses

data class Tool(
    @SerializedName("type")
    val type: String,
    @SerializedName("function")
    val function: FunctionDefinition
)

data class FunctionDefinition(
    @SerializedName("name")
    val name: String,
    @SerializedName("description")
    val description: String,
    @SerializedName("parameters")
    val parameters: ObjectProperty
)

data class ObjectProperty(
    @SerializedName("type")
    val type: String,
    @SerializedName("properties")
    val properties: Map<String, StringProperty>,
    @SerializedName("required")
    val required: List<String>? = null
)

data class StringProperty(
    @SerializedName("type")
    val type: String,
    @SerializedName("description")
    val description: String
)

// Tool call from model response
data class ToolCall(
    @SerializedName("id")
    val id: String,
    @SerializedName("type")
    val type: String,
    @SerializedName("function")
    val function: FunctionCall
)

data class FunctionCall(
    @SerializedName("name")
    val name: String,
    @SerializedName("arguments")
    val arguments: String
)

// Tool message for sending tool results back to the model
data class ToolMessage(
    @SerializedName("role")
    val role: String = "tool",
    @SerializedName("tool_call_id")
    val toolCallId: String,
    @SerializedName("content")
    val content: String
)
