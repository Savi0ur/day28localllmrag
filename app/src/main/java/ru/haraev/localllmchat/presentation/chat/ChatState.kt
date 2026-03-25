package ru.haraev.localllmchat.presentation.chat

import ru.haraev.localllmchat.domain.model.ChatMessage

data class ChatState(
    val messages: List<ChatMessage> = emptyList(),
    val inputText: String = "",
    val isGenerating: Boolean = false,
    val isLoadingModel: Boolean = true,
    val modelName: String = "",
    val maxTokens: Int = 4096,
    val temperature: Float = 0.8f,
    val showSettings: Boolean = false,
    val error: String? = null
)
