package ru.haraev.localllmchat.domain.model

data class ChatMessage(
    val id: Long,
    val content: String,
    val role: Role,
    val isGenerating: Boolean = false,
    val sources: List<String> = emptyList()
) {
    enum class Role {
        USER,
        AI
    }
}
