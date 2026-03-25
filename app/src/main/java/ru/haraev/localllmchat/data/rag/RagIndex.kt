package ru.haraev.localllmchat.data.rag

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import ru.haraev.localllmchat.domain.model.DocumentChunk
import kotlin.math.sqrt

class RagIndex(private val context: Context) {

    private var chunks: List<DocumentChunk> = emptyList()
    private var isLoaded = false

    suspend fun load(embedder: OnDeviceTextEmbedder) = withContext(Dispatchers.IO) {
        if (isLoaded) return@withContext

        try {
            val jsonString = context.assets.open(RAG_INDEX_FILE).bufferedReader().use { it.readText() }
            val rawChunks = Json.decodeFromString<List<DocumentChunk>>(jsonString)

            if (rawChunks.isEmpty()) {
                chunks = emptyList()
                isLoaded = true
                return@withContext
            }

            // Compute embeddings on-device for all chunks
            chunks = rawChunks.mapNotNull { chunk ->
                val emb = embedder.embed(chunk.text)
                if (emb != null) {
                    chunk.also { it.embedding = emb }
                } else {
                    null
                }
            }

            isLoaded = true
        } catch (e: Exception) {
            chunks = emptyList()
            isLoaded = true
        }
    }

    fun isReady(): Boolean = isLoaded && chunks.isNotEmpty()

    fun search(queryEmbedding: FloatArray, topK: Int): List<DocumentChunk> {
        if (chunks.isEmpty()) return emptyList()

        return chunks
            .filter { it.embedding.isNotEmpty() }
            .map { chunk -> chunk to cosineSimilarity(queryEmbedding, chunk.embedding) }
            .sortedByDescending { it.second }
            .take(topK)
            .filter { it.second > SIMILARITY_THRESHOLD }
            .map { it.first }
    }

    companion object {
        private const val RAG_INDEX_FILE = "rag_index.json"
        private const val SIMILARITY_THRESHOLD = 0.3f

        fun cosineSimilarity(a: FloatArray, b: FloatArray): Float {
            if (a.size != b.size) return 0f

            var dotProduct = 0f
            var normA = 0f
            var normB = 0f

            for (i in a.indices) {
                dotProduct += a[i] * b[i]
                normA += a[i] * a[i]
                normB += b[i] * b[i]
            }

            val denominator = sqrt(normA) * sqrt(normB)
            return if (denominator > 0f) dotProduct / denominator else 0f
        }
    }
}
