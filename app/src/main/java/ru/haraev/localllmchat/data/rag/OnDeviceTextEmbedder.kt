package ru.haraev.localllmchat.data.rag

import android.content.Context
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.text.textembedder.TextEmbedder

class OnDeviceTextEmbedder(private val context: Context) {

    private var embedder: TextEmbedder? = null
    private var isInitialized = false

    fun initialize(): Boolean {
        if (isInitialized) return true

        return try {
            val baseOptions = BaseOptions.builder()
                .setModelAssetPath(EMBEDDER_MODEL_FILE)
                .build()

            val options = TextEmbedder.TextEmbedderOptions.builder()
                .setBaseOptions(baseOptions)
                .build()

            embedder = TextEmbedder.createFromOptions(context, options)
            isInitialized = true
            true
        } catch (e: Exception) {
            isInitialized = false
            false
        }
    }

    fun embed(text: String): FloatArray? {
        val localEmbedder = embedder ?: return null

        return try {
            val result = localEmbedder.embed(text)
            val embeddings = result.embeddingResult().embeddings()
            if (embeddings.isNotEmpty()) {
                embeddings[0].floatEmbedding()
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }

    fun isReady(): Boolean = isInitialized && embedder != null

    fun close() {
        embedder?.close()
        embedder = null
        isInitialized = false
    }

    companion object {
        private const val EMBEDDER_MODEL_FILE = "universal_sentence_encoder.tflite"
    }
}
