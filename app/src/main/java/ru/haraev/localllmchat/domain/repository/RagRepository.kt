package ru.haraev.localllmchat.domain.repository

import ru.haraev.localllmchat.domain.model.DocumentChunk

interface RagRepository {
    suspend fun findRelevantChunks(query: String, topK: Int = 3): List<DocumentChunk>
    fun isReady(): Boolean
}
