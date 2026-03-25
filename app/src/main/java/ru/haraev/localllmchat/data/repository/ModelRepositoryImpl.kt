package ru.haraev.localllmchat.data.repository

import android.content.Context
import androidx.work.Constraints
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import ru.haraev.localllmchat.data.local.HfTokenManager
import ru.haraev.localllmchat.data.local.ModelFileManager
import ru.haraev.localllmchat.data.remote.ModelConfig
import ru.haraev.localllmchat.domain.model.AvailableModel
import ru.haraev.localllmchat.domain.model.DownloadState
import ru.haraev.localllmchat.domain.repository.ModelRepository
import ru.haraev.localllmchat.worker.ModelDownloadWorker

class ModelRepositoryImpl(
    private val context: Context,
    private val modelConfig: ModelConfig,
    private val modelFileManager: ModelFileManager,
    private val hfTokenManager: HfTokenManager
) : ModelRepository {

    override fun getAvailableModels(): List<AvailableModel> {
        return modelConfig.getModels()
    }

    override fun getDownloadState(modelId: String): Flow<DownloadState> {
        val model = modelConfig.getModelById(modelId) ?: return kotlinx.coroutines.flow.flowOf(DownloadState.NotDownloaded)

        if (modelFileManager.isModelDownloaded(model.fileName)) {
            val workManager = WorkManager.getInstance(context)
            val workInfoFlow = workManager.getWorkInfosForUniqueWorkFlow(workName(modelId))

            return workInfoFlow.map { workInfos ->
                val workInfo = workInfos.firstOrNull()
                if (workInfo != null && workInfo.state == WorkInfo.State.RUNNING) {
                    val progress = workInfo.progress.getFloat(ModelDownloadWorker.KEY_PROGRESS, 1f)
                    val downloaded = workInfo.progress.getLong(ModelDownloadWorker.KEY_DOWNLOADED_BYTES, model.fileSizeBytes)
                    val total = workInfo.progress.getLong(ModelDownloadWorker.KEY_TOTAL_BYTES, model.fileSizeBytes)
                    DownloadState.Downloading(progress, downloaded, total)
                } else {
                    DownloadState.Downloaded
                }
            }
        }

        val workManager = WorkManager.getInstance(context)
        val workInfoFlow = workManager.getWorkInfosForUniqueWorkFlow(workName(modelId))

        return workInfoFlow.map { workInfos ->
            val workInfo = workInfos.firstOrNull()
            when {
                workInfo == null -> DownloadState.NotDownloaded
                workInfo.state == WorkInfo.State.RUNNING -> {
                    val progress = workInfo.progress.getFloat(ModelDownloadWorker.KEY_PROGRESS, 0f)
                    val downloaded = workInfo.progress.getLong(ModelDownloadWorker.KEY_DOWNLOADED_BYTES, 0)
                    val total = workInfo.progress.getLong(ModelDownloadWorker.KEY_TOTAL_BYTES, model.fileSizeBytes)
                    DownloadState.Downloading(progress, downloaded, total)
                }
                workInfo.state == WorkInfo.State.ENQUEUED -> {
                    DownloadState.Downloading(0f, 0, model.fileSizeBytes)
                }
                workInfo.state == WorkInfo.State.SUCCEEDED -> DownloadState.Downloaded
                workInfo.state == WorkInfo.State.FAILED -> {
                    val errorMsg = workInfo.outputData.getString(ModelDownloadWorker.KEY_ERROR_MESSAGE)
                    DownloadState.Error(errorMsg ?: "Download failed")
                }
                workInfo.state == WorkInfo.State.CANCELLED -> DownloadState.NotDownloaded
                else -> DownloadState.NotDownloaded
            }
        }
    }

    override fun isModelDownloaded(modelId: String): Boolean {
        val model = modelConfig.getModelById(modelId) ?: return false
        return modelFileManager.isModelDownloaded(model.fileName)
    }

    override fun getModelFilePath(modelId: String): String? {
        val model = modelConfig.getModelById(modelId) ?: return null
        return modelFileManager.getModelFilePath(model.fileName)
    }

    override fun startDownload(modelId: String) {
        val model = modelConfig.getModelById(modelId) ?: return

        val dataBuilder = Data.Builder()
            .putString(ModelDownloadWorker.KEY_MODEL_ID, model.id)
            .putString(ModelDownloadWorker.KEY_DOWNLOAD_URL, model.downloadUrl)
            .putString(ModelDownloadWorker.KEY_FILE_NAME, model.fileName)
            .putLong(ModelDownloadWorker.KEY_FILE_SIZE, model.fileSizeBytes)
        hfTokenManager.getToken()?.let {
            dataBuilder.putString(ModelDownloadWorker.KEY_AUTH_TOKEN, it)
        }
        val inputData = dataBuilder.build()

        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val workRequest = OneTimeWorkRequestBuilder<ModelDownloadWorker>()
            .setInputData(inputData)
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(context)
            .enqueueUniqueWork(workName(modelId), ExistingWorkPolicy.KEEP, workRequest)
    }

    override fun cancelDownload(modelId: String) {
        WorkManager.getInstance(context).cancelUniqueWork(workName(modelId))
    }

    override fun deleteModel(modelId: String) {
        val model = modelConfig.getModelById(modelId) ?: return
        modelFileManager.deleteModel(model.fileName)
    }

    private fun workName(modelId: String): String = "download_model_$modelId"
}
