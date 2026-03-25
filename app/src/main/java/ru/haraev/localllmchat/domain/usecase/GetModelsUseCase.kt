package ru.haraev.localllmchat.domain.usecase

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import ru.haraev.localllmchat.domain.model.DownloadState
import ru.haraev.localllmchat.domain.model.ModelWithStatus
import ru.haraev.localllmchat.domain.repository.ModelRepository
import javax.inject.Inject

class GetModelsUseCase @Inject constructor(
    private val modelRepository: ModelRepository
) {
    fun execute(selectedModelId: String?): Flow<List<ModelWithStatus>> {
        val models = modelRepository.getAvailableModels()
        if (models.isEmpty()) return flowOf(emptyList())

        val flows = models.map { model ->
            modelRepository.getDownloadState(model.id)
        }

        return combine(flows) { states ->
            models.mapIndexed { index, model ->
                ModelWithStatus(
                    model = model,
                    downloadState = states[index],
                    isSelected = model.id == selectedModelId
                )
            }
        }
    }
}
