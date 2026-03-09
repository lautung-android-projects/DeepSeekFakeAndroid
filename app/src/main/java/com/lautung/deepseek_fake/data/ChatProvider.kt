package com.lautung.deepseek_fake.data

enum class ChatProvider {
    DEEPSEEK,
    MINIMAX
}

data class ChatConfig(
    val provider: ChatProvider,
    val apiKey: String,
    val model: String
)

object ProviderModels {
    val DeepSeek = listOf(
        ModelInfo("deepseek-chat", "DeepSeek Chat"),
        ModelInfo("deepseek-coder", "DeepSeek Coder")
    )

    val MiniMax = listOf(
        ModelInfo("MiniMax-M2", "MiniMax M2"),
        ModelInfo("MiniMax-M2.1", "MiniMax M2.1"),
        ModelInfo("MiniMax-M1", "MiniMax M1")
    )

    fun getModels(provider: ChatProvider): List<ModelInfo> {
        return when (provider) {
            ChatProvider.DEEPSEEK -> DeepSeek
            ChatProvider.MINIMAX -> MiniMax
        }
    }
}

data class ModelInfo(
    val id: String,
    val name: String
)