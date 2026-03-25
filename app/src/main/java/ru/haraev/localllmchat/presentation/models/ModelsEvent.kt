package ru.haraev.localllmchat.presentation.models

sealed interface ModelsEvent {
    data class DownloadModel(val modelId: String) : ModelsEvent
    data class CancelDownload(val modelId: String) : ModelsEvent
    data class SelectModel(val modelId: String) : ModelsEvent
    data class OpenHuggingFaceUrl(val url: String) : ModelsEvent
    data class DeleteModel(val modelId: String) : ModelsEvent
    data object ShowTokenDialog : ModelsEvent
    data object DismissTokenDialog : ModelsEvent
    data class SaveToken(val token: String) : ModelsEvent
    data object ClearToken : ModelsEvent
}
