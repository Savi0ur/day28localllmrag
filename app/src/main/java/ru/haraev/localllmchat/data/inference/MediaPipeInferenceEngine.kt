package ru.haraev.localllmchat.data.inference

import android.content.Context
import com.google.mediapipe.tasks.genai.llminference.LlmInference
import com.google.mediapipe.tasks.genai.llminference.LlmInferenceSession
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.withContext

class MediaPipeInferenceEngine(
    private val context: Context
) {
    private var llmInference: LlmInference? = null
    private var session: LlmInferenceSession? = null

    @Volatile
    private var isStopped = false

    suspend fun loadModel(modelPath: String, maxTokens: Int) = withContext(Dispatchers.IO) {
        releaseModel()
        val options = LlmInference.LlmInferenceOptions.builder()
            .setModelPath(modelPath)
            .setMaxTokens(maxTokens)
            .build()
        llmInference = LlmInference.createFromOptions(context, options)
    }

    fun createSession(temperature: Float) {
        releaseSession()
        val inference = llmInference ?: throw IllegalStateException("Model not loaded")
        val sessionOptions = LlmInferenceSession.LlmInferenceSessionOptions.builder()
            .setTemperature(temperature)
            .setTopK(40)
            .setTopP(0.95f)
            .build()
        session = LlmInferenceSession.createFromOptions(inference, sessionOptions)
    }

    fun generateResponse(message: String): Flow<String> = callbackFlow {
        val currentSession = session ?: throw IllegalStateException("Session not created")
        isStopped = false

        currentSession.addQueryChunk(message)
        currentSession.generateResponseAsync { partialResult, done ->
            if (!isStopped) {
                trySend(partialResult)
            }
            if (done || isStopped) {
                close()
            }
        }

        awaitClose {
            isStopped = true
        }
    }

    fun stopGeneration() {
        isStopped = true
    }

    fun releaseSession() {
        session?.close()
        session = null
    }

    fun releaseModel() {
        releaseSession()
        llmInference?.close()
        llmInference = null
    }

    fun isModelLoaded(): Boolean = llmInference != null
}
