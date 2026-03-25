package ru.haraev.localllmchat.domain.repository

import kotlinx.coroutines.flow.Flow

interface ChatRepository {
    suspend fun loadModel(modelPath: String, maxTokens: Int)
    fun createSession(temperature: Float)
    fun generateResponse(message: String): Flow<String>
    fun stopGeneration()
    fun releaseSession()
    fun releaseModel()
    fun isModelLoaded(): Boolean
}
