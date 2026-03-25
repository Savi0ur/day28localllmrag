package ru.haraev.localllmchat.domain.model

sealed interface DownloadState {
    data object NotDownloaded : DownloadState
    data class Downloading(val progress: Float, val downloadedBytes: Long, val totalBytes: Long) : DownloadState
    data object Downloaded : DownloadState
    data class Error(val message: String) : DownloadState
}
