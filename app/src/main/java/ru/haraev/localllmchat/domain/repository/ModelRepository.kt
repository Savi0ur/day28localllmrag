package ru.haraev.localllmchat.domain.repository

import kotlinx.coroutines.flow.Flow
import ru.haraev.localllmchat.domain.model.AvailableModel
import ru.haraev.localllmchat.domain.model.DownloadState

interface ModelRepository {
    fun getAvailableModels(): List<AvailableModel>
    fun getDownloadState(modelId: String): Flow<DownloadState>
    fun isModelDownloaded(modelId: String): Boolean
    fun getModelFilePath(modelId: String): String?
    fun startDownload(modelId: String)
    fun cancelDownload(modelId: String)
    fun deleteModel(modelId: String)
}
