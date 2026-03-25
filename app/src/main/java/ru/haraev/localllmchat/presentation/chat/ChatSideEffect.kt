package ru.haraev.localllmchat.presentation.chat

sealed interface ChatSideEffect {
    data object NavigateBack : ChatSideEffect
    data class ShowError(val message: String) : ChatSideEffect
}
