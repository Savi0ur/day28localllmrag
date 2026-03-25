package ru.haraev.localllmchat.data.remote

import ru.haraev.localllmchat.domain.model.AvailableModel

class ModelConfig {

    fun getModels(): List<AvailableModel> = AVAILABLE_MODELS

    fun getModelById(id: String): AvailableModel? = AVAILABLE_MODELS.find { it.id == id }

    companion object {
        private val AVAILABLE_MODELS = listOf(
            AvailableModel(
                id = "gemma3-1b-it-int4",
                name = "Gemma 3 1B IT (int4)",
                fileName = "gemma3-1b-it-int4.task",
                huggingFaceUrl = "https://huggingface.co/litert-community/Gemma3-1B-IT",
                downloadUrl = "https://huggingface.co/litert-community/Gemma3-1B-IT/resolve/main/gemma3-1b-it-int4.task",
                fileSizeBytes = 529L * 1024 * 1024,
                maxTokens = 4096
            ),
            AvailableModel(
                id = "gemma3-1b-it-int8",
                name = "Gemma 3 1B IT (int8)",
                fileName = "Gemma3-1B-IT_multi-prefill-seq_q8_ekv1280.task",
                huggingFaceUrl = "https://huggingface.co/litert-community/Gemma3-1B-IT",
                downloadUrl = "https://huggingface.co/litert-community/Gemma3-1B-IT/resolve/main/Gemma3-1B-IT_multi-prefill-seq_q8_ekv1280.task",
                fileSizeBytes = 1005L * 1024 * 1024,
                maxTokens = 1280
            ),
            AvailableModel(
                id = "gemma2-2b-it-int8",
                name = "Gemma 2 2B IT (int8)",
                fileName = "Gemma2-2B-IT_multi-prefill-seq_q8_ekv1280.task",
                huggingFaceUrl = "https://huggingface.co/litert-community/Gemma2-2B-IT",
                downloadUrl = "https://huggingface.co/litert-community/Gemma2-2B-IT/resolve/main/Gemma2-2B-IT_multi-prefill-seq_q8_ekv1280.task",
                fileSizeBytes = 2600L * 1024 * 1024,
                maxTokens = 1280
            )
        )
    }
}
