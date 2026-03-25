package ru.haraev.localllmchat.presentation.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.haraev.localllmchat.domain.model.ChatMessage
import ru.haraev.localllmchat.domain.repository.ChatRepository
import ru.haraev.localllmchat.domain.repository.ModelRepository
import ru.haraev.localllmchat.domain.usecase.SendMessageUseCase
import javax.inject.Inject

class ChatViewModel @Inject constructor(
    private val sendMessageUseCase: SendMessageUseCase,
    private val chatRepository: ChatRepository,
    private val modelRepository: ModelRepository
) : ViewModel() {

    private val _state = MutableStateFlow(ChatState())
    val state: StateFlow<ChatState> = _state.asStateFlow()

    private val _sideEffect = MutableSharedFlow<ChatSideEffect>()
    val sideEffect: SharedFlow<ChatSideEffect> = _sideEffect.asSharedFlow()

    private var messageIdCounter = 0L
    private var generationJob: Job? = null

    fun loadModel(modelId: String) {
        val models = modelRepository.getAvailableModels()
        val model = models.find { it.id == modelId } ?: return
        val modelPath = modelRepository.getModelFilePath(modelId) ?: return

        _state.update {
            it.copy(
                modelName = model.name,
                maxTokens = model.maxTokens,
                isLoadingModel = true
            )
        }

        viewModelScope.launch {
            try {
                chatRepository.loadModel(modelPath, model.maxTokens)
                chatRepository.createSession(_state.value.temperature)
                _state.update { it.copy(isLoadingModel = false) }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isLoadingModel = false,
                        error = e.message ?: "Failed to load model"
                    )
                }
            }
        }
    }

    fun onEvent(event: ChatEvent) {
        when (event) {
            is ChatEvent.UpdateInput -> updateInput(event.text)
            is ChatEvent.SendMessage -> sendMessage()
            is ChatEvent.StopGeneration -> stopGeneration()
            is ChatEvent.ToggleSettings -> toggleSettings()
            is ChatEvent.UpdateTemperature -> updateTemperature(event.temperature)
            is ChatEvent.NavigateBack -> navigateBack()
        }
    }

    private fun updateInput(text: String) {
        _state.update { it.copy(inputText = text) }
    }

    private fun sendMessage() {
        val text = _state.value.inputText.trim()
        if (text.isEmpty() || _state.value.isGenerating) return

        val userMessage = ChatMessage(
            id = messageIdCounter++,
            content = text,
            role = ChatMessage.Role.USER
        )

        val aiMessage = ChatMessage(
            id = messageIdCounter++,
            content = "",
            role = ChatMessage.Role.AI,
            isGenerating = true
        )

        _state.update {
            it.copy(
                messages = it.messages + userMessage + aiMessage,
                inputText = "",
                isGenerating = true
            )
        }

        generationJob = viewModelScope.launch {
            try {
                val ragResult = sendMessageUseCase.execute(text)
                val sources = ragResult.sources
                val responseBuilder = StringBuilder()
                ragResult.responseFlow.collect { partialResult ->
                    responseBuilder.append(partialResult)
                    _state.update { state ->
                        val updatedMessages = state.messages.toMutableList()
                        val lastIndex = updatedMessages.lastIndex
                        if (lastIndex >= 0) {
                            updatedMessages[lastIndex] = updatedMessages[lastIndex].copy(
                                content = responseBuilder.toString(),
                                sources = sources
                            )
                        }
                        state.copy(messages = updatedMessages)
                    }
                }
            } catch (e: Exception) {
                _state.update { state ->
                    val updatedMessages = state.messages.toMutableList()
                    val lastIndex = updatedMessages.lastIndex
                    if (lastIndex >= 0) {
                        val lastMsg = updatedMessages[lastIndex]
                        val errorContent = if (lastMsg.content.isEmpty()) {
                            e.message ?: "Generation failed"
                        } else {
                            lastMsg.content
                        }
                        updatedMessages[lastIndex] = lastMsg.copy(
                            content = errorContent,
                            isGenerating = false
                        )
                    }
                    state.copy(messages = updatedMessages)
                }
            } finally {
                _state.update { state ->
                    val updatedMessages = state.messages.toMutableList()
                    val lastIndex = updatedMessages.lastIndex
                    if (lastIndex >= 0) {
                        updatedMessages[lastIndex] = updatedMessages[lastIndex].copy(
                            isGenerating = false
                        )
                    }
                    state.copy(messages = updatedMessages, isGenerating = false)
                }
            }
        }
    }

    private fun stopGeneration() {
        sendMessageUseCase.stop()
        generationJob?.cancel()
        generationJob = null
    }

    private fun toggleSettings() {
        _state.update { it.copy(showSettings = !it.showSettings) }
    }

    private fun updateTemperature(temperature: Float) {
        _state.update { it.copy(temperature = temperature) }
        try {
            chatRepository.createSession(temperature)
        } catch (_: Exception) {
            // Session will be recreated on next message
        }
    }

    private fun navigateBack() {
        chatRepository.releaseSession()
        chatRepository.releaseModel()
        viewModelScope.launch {
            _sideEffect.emit(ChatSideEffect.NavigateBack)
        }
    }

    override fun onCleared() {
        super.onCleared()
        chatRepository.releaseSession()
        chatRepository.releaseModel()
    }
}
