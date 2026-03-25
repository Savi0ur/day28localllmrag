package ru.haraev.localllmchat.presentation.chat

sealed interface ChatEvent {
    data class UpdateInput(val text: String) : ChatEvent
    data object SendMessage : ChatEvent
    data object StopGeneration : ChatEvent
    data object ToggleSettings : ChatEvent
    data class UpdateTemperature(val temperature: Float) : ChatEvent
    data object NavigateBack : ChatEvent
}
