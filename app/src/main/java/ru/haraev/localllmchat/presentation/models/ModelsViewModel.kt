package ru.haraev.localllmchat.presentation.models

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.haraev.localllmchat.data.local.HfTokenManager
import ru.haraev.localllmchat.domain.model.DownloadState
import ru.haraev.localllmchat.domain.repository.ModelRepository
import ru.haraev.localllmchat.domain.usecase.DownloadModelUseCase
import ru.haraev.localllmchat.domain.usecase.GetModelsUseCase
import javax.inject.Inject

class ModelsViewModel @Inject constructor(
    private val getModelsUseCase: GetModelsUseCase,
    private val downloadModelUseCase: DownloadModelUseCase,
    private val modelRepository: ModelRepository,
    private val hfTokenManager: HfTokenManager
) : ViewModel() {

    private val _state = MutableStateFlow(ModelsState())
    val state: StateFlow<ModelsState> = _state.asStateFlow()

    private val _sideEffect = MutableSharedFlow<ModelsSideEffect>()
    val sideEffect: SharedFlow<ModelsSideEffect> = _sideEffect.asSharedFlow()

    init {
        _state.update { it.copy(hasHfToken = hfTokenManager.hasToken()) }
        loadModels()
    }

    fun onEvent(event: ModelsEvent) {
        when (event) {
            is ModelsEvent.DownloadModel -> downloadModel(event.modelId)
            is ModelsEvent.CancelDownload -> cancelDownload(event.modelId)
            is ModelsEvent.SelectModel -> selectModel(event.modelId)
            is ModelsEvent.OpenHuggingFaceUrl -> openUrl(event.url)
            is ModelsEvent.DeleteModel -> deleteModel(event.modelId)
            is ModelsEvent.ShowTokenDialog -> _state.update { it.copy(showTokenDialog = true) }
            is ModelsEvent.DismissTokenDialog -> _state.update { it.copy(showTokenDialog = false) }
            is ModelsEvent.SaveToken -> saveToken(event.token)
            is ModelsEvent.ClearToken -> clearToken()
        }
    }

    private fun loadModels() {
        viewModelScope.launch {
            getModelsUseCase.execute(_state.value.selectedModelId)
                .collect { models ->
                    _state.update { it.copy(models = models, isLoading = false) }
                }
        }
    }

    private fun downloadModel(modelId: String) {
        if (!hfTokenManager.hasToken()) {
            _state.update { it.copy(showTokenDialog = true) }
            return
        }
        downloadModelUseCase.execute(modelId)
    }

    private fun saveToken(token: String) {
        hfTokenManager.saveToken(token)
        _state.update { it.copy(hasHfToken = true, showTokenDialog = false) }
    }

    private fun clearToken() {
        hfTokenManager.clearToken()
        _state.update { it.copy(hasHfToken = false) }
    }

    private fun cancelDownload(modelId: String) {
        downloadModelUseCase.cancel(modelId)
    }

    private fun selectModel(modelId: String) {
        val model = _state.value.models.find { it.model.id == modelId } ?: return
        if (model.downloadState is DownloadState.Downloaded) {
            _state.update { it.copy(selectedModelId = modelId) }
            viewModelScope.launch {
                _sideEffect.emit(ModelsSideEffect.NavigateToChat(modelId))
            }
        }
    }

    private fun openUrl(url: String) {
        viewModelScope.launch {
            _sideEffect.emit(ModelsSideEffect.OpenUrl(url))
        }
    }

    private fun deleteModel(modelId: String) {
        modelRepository.deleteModel(modelId)
    }
}
