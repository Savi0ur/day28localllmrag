package ru.haraev.localllmchat.domain.model

import kotlinx.coroutines.flow.Flow

data class RagResult(
    val responseFlow: Flow<String>,
    val sources: List<String>
)
