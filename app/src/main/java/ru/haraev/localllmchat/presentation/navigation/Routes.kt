package ru.haraev.localllmchat.presentation.navigation

object Routes {
    const val MODELS = "models"
    const val CHAT = "chat/{modelId}"

    fun chatRoute(modelId: String): String = "chat/$modelId"
}
