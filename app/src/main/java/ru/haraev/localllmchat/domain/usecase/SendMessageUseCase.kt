package ru.haraev.localllmchat.domain.usecase

import kotlinx.coroutines.flow.Flow
import ru.haraev.localllmchat.domain.repository.ChatRepository
import javax.inject.Inject

class SendMessageUseCase @Inject constructor(
    private val chatRepository: ChatRepository
) {
    fun execute(message: String): Flow<String> {
        return chatRepository.generateResponse(message)
    }

    fun stop() {
        chatRepository.stopGeneration()
    }
}
