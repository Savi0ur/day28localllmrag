package ru.haraev.localllmchat.domain.model

data class ChatMessage(
    val id: Long,
    val content: String,
    val role: Role,
    val isGenerating: Boolean = false
) {
    enum class Role {
        USER,
        AI
    }
}
