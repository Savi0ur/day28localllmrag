package ru.haraev.localllmchat.presentation.models

import ru.haraev.localllmchat.domain.model.ModelWithStatus

data class ModelsState(
    val models: List<ModelWithStatus> = emptyList(),
    val isLoading: Boolean = true,
    val selectedModelId: String? = null,
    val hasHfToken: Boolean = false,
    val showTokenDialog: Boolean = false
)
