package ru.haraev.localllmchat.presentation.models

sealed interface ModelsSideEffect {
    data class NavigateToChat(val modelId: String) : ModelsSideEffect
    data class OpenUrl(val url: String) : ModelsSideEffect
    data class ShowError(val message: String) : ModelsSideEffect
}
