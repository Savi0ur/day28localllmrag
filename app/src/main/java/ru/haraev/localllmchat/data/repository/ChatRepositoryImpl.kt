package ru.haraev.localllmchat.data.repository

import kotlinx.coroutines.flow.Flow
import ru.haraev.localllmchat.data.inference.MediaPipeInferenceEngine
import ru.haraev.localllmchat.domain.repository.ChatRepository

class ChatRepositoryImpl(
    private val inferenceEngine: MediaPipeInferenceEngine
) : ChatRepository {

    override suspend fun loadModel(modelPath: String, maxTokens: Int) {
        inferenceEngine.loadModel(modelPath, maxTokens)
    }

    override fun createSession(temperature: Float) {
        inferenceEngine.createSession(temperature)
    }

    override fun generateResponse(message: String): Flow<String> {
        return inferenceEngine.generateResponse(message)
    }

    override fun stopGeneration() {
        inferenceEngine.stopGeneration()
    }

    override fun releaseSession() {
        inferenceEngine.releaseSession()
    }

    override fun releaseModel() {
        inferenceEngine.releaseModel()
    }

    override fun isModelLoaded(): Boolean {
        return inferenceEngine.isModelLoaded()
    }
}
