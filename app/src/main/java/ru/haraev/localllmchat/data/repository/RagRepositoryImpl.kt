package ru.haraev.localllmchat.data.repository

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import ru.haraev.localllmchat.data.rag.OnDeviceTextEmbedder
import ru.haraev.localllmchat.data.rag.RagIndex
import ru.haraev.localllmchat.domain.model.DocumentChunk
import ru.haraev.localllmchat.domain.repository.RagRepository

class RagRepositoryImpl(
    private val ragIndex: RagIndex,
    private val textEmbedder: OnDeviceTextEmbedder
) : RagRepository {

    private var initialized = false

    private suspend fun ensureInitialized() {
        if (initialized) return

        withContext(Dispatchers.IO) {
            textEmbedder.initialize()
            ragIndex.load(textEmbedder)
            initialized = true
        }
    }

    override suspend fun findRelevantChunks(query: String, topK: Int): List<DocumentChunk> {
        ensureInitialized()

        if (!ragIndex.isReady() || !textEmbedder.isReady()) {
            return emptyList()
        }

        return withContext(Dispatchers.Default) {
            val queryEmbedding = textEmbedder.embed(query) ?: return@withContext emptyList()
            ragIndex.search(queryEmbedding, topK)
        }
    }

    override fun isReady(): Boolean = initialized && ragIndex.isReady() && textEmbedder.isReady()
}
