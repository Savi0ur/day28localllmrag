package ru.haraev.localllmchat.domain.model

data class AvailableModel(
    val id: String,
    val name: String,
    val fileName: String,
    val huggingFaceUrl: String,
    val downloadUrl: String,
    val fileSizeBytes: Long,
    val maxTokens: Int
)

data class ModelWithStatus(
    val model: AvailableModel,
    val downloadState: DownloadState,
    val isSelected: Boolean = false
)
