package ru.haraev.localllmchat.domain.usecase

import kotlinx.coroutines.flow.Flow
import ru.haraev.localllmchat.data.rag.RagPromptBuilder
import ru.haraev.localllmchat.domain.model.RagResult
import ru.haraev.localllmchat.domain.repository.ChatRepository
import ru.haraev.localllmchat.domain.repository.RagRepository
import javax.inject.Inject

class SendMessageUseCase @Inject constructor(
    private val chatRepository: ChatRepository,
    private val ragRepository: RagRepository
) {
    suspend fun execute(message: String): RagResult {
        val relevantChunks = try {
            ragRepository.findRelevantChunks(message, topK = 2)
        } catch (e: Exception) {
            emptyList()
        }

        val augmentedMessage = RagPromptBuilder.buildAugmentedPrompt(
            userMessage = message,
            relevantChunks = relevantChunks
        )

        val sources = RagPromptBuilder.getUniqueSourceNames(relevantChunks)

        return RagResult(
            responseFlow = chatRepository.generateResponse(augmentedMessage),
            sources = sources
        )
    }

    fun stop() {
        chatRepository.stopGeneration()
    }
}
