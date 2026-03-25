package ru.haraev.localllmchat.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.ServiceInfo
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.ForegroundInfo
import androidx.work.WorkerParameters
import ru.haraev.localllmchat.App
import ru.haraev.localllmchat.R
import ru.haraev.localllmchat.data.local.ModelFileManager
import ru.haraev.localllmchat.data.remote.ModelDownloader
import javax.inject.Inject

class ModelDownloadWorker(
    private val appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    @Inject
    lateinit var modelDownloader: ModelDownloader

    @Inject
    lateinit var modelFileManager: ModelFileManager

    init {
        (appContext.applicationContext as App).appComponent.inject(this)
    }

    override suspend fun doWork(): Result {
        val downloadUrl = inputData.getString(KEY_DOWNLOAD_URL)
            ?: return Result.failure(errorData("Missing download URL"))
        val fileName = inputData.getString(KEY_FILE_NAME)
            ?: return Result.failure(errorData("Missing file name"))
        val fileSize = inputData.getLong(KEY_FILE_SIZE, 0)

        val destinationFile = modelFileManager.getModelFile(fileName)

        setForeground(createForegroundInfo(0, fileSize))

        val authToken = inputData.getString(KEY_AUTH_TOKEN)

        val result = modelDownloader.download(
            url = downloadUrl,
            destinationFile = destinationFile,
            authToken = authToken,
            onProgress = { downloadedBytes, totalBytes ->
                val total = if (totalBytes > 0) totalBytes else fileSize
                val progress = if (total > 0) downloadedBytes.toFloat() / total else 0f
                setProgressAsync(
                    Data.Builder()
                        .putFloat(KEY_PROGRESS, progress)
                        .putLong(KEY_DOWNLOADED_BYTES, downloadedBytes)
                        .putLong(KEY_TOTAL_BYTES, total)
                        .build()
                )
            }
        )

        return if (result.isSuccess) {
            Result.success()
        } else {
            val error = result.exceptionOrNull()?.message ?: "Unknown error"
            Result.failure(errorData(error))
        }
    }

    private fun createForegroundInfo(downloadedBytes: Long, totalBytes: Long): ForegroundInfo {
        val channelId = NOTIFICATION_CHANNEL_ID
        createNotificationChannel()

        val progress = if (totalBytes > 0) ((downloadedBytes * 100) / totalBytes).toInt() else 0

        val notification = NotificationCompat.Builder(appContext, channelId)
            .setContentTitle(appContext.getString(R.string.notification_downloading_model))
            .setContentText("$progress%")
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setProgress(100, progress, downloadedBytes == 0L)
            .setOngoing(true)
            .build()

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ForegroundInfo(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
            )
        } else {
            ForegroundInfo(NOTIFICATION_ID, notification)
        }
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            NOTIFICATION_CHANNEL_ID,
            appContext.getString(R.string.notification_channel_download),
            NotificationManager.IMPORTANCE_LOW
        )
        val notificationManager = appContext.getSystemService(NotificationManager::class.java)
        notificationManager.createNotificationChannel(channel)
    }

    private fun errorData(message: String): Data {
        return Data.Builder()
            .putString(KEY_ERROR_MESSAGE, message)
            .build()
    }

    companion object {
        const val KEY_MODEL_ID = "model_id"
        const val KEY_DOWNLOAD_URL = "download_url"
        const val KEY_FILE_NAME = "file_name"
        const val KEY_FILE_SIZE = "file_size"
        const val KEY_PROGRESS = "progress"
        const val KEY_DOWNLOADED_BYTES = "downloaded_bytes"
        const val KEY_TOTAL_BYTES = "total_bytes"
        const val KEY_AUTH_TOKEN = "auth_token"
        const val KEY_ERROR_MESSAGE = "error_message"

        private const val NOTIFICATION_CHANNEL_ID = "model_download"
        private const val NOTIFICATION_ID = 1001
    }
}
