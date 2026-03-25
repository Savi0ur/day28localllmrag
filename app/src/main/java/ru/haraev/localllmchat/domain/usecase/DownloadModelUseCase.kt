package ru.haraev.localllmchat.domain.usecase

import ru.haraev.localllmchat.domain.repository.ModelRepository
import javax.inject.Inject

class DownloadModelUseCase @Inject constructor(
    private val modelRepository: ModelRepository
) {
    fun execute(modelId: String) {
        modelRepository.startDownload(modelId)
    }

    fun cancel(modelId: String) {
        modelRepository.cancelDownload(modelId)
    }
}
