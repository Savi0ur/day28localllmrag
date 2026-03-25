package ru.haraev.localllmchat.data.rag

import ru.haraev.localllmchat.domain.model.DocumentChunk

object RagPromptBuilder {

    private val SOURCE_DISPLAY_NAMES = mapOf(
        "android-activity-lifecycle" to "Жизненный цикл Activity",
        "android-architecture" to "Архитектура Android",
        "android-coroutines-arch" to "Корутины в архитектуре Android",
        "android-fragments" to "Фрагменты в Android",
        "android-hilt" to "Hilt — DI в Android",
        "android-jetpack-compose" to "Jetpack Compose",
        "android-livedata" to "LiveData в Android",
        "android-navigation" to "Navigation Component",
        "android-room" to "Room — база данных",
        "android-viewmodel" to "ViewModel в Android",
        "kotlin-channels" to "Каналы в Kotlin",
        "kotlin-classes" to "Классы в Kotlin",
        "kotlin-collections" to "Коллекции в Kotlin",
        "kotlin-coroutines-basics" to "Корутины: основы",
        "kotlin-data-classes" to "Data-классы в Kotlin",
        "kotlin-delegation" to "Делегирование в Kotlin",
        "kotlin-flow" to "Flow в Kotlin",
        "kotlin-generics" to "Обобщения в Kotlin",
        "kotlin-sealed-classes" to "Sealed-классы в Kotlin",
        "kotlin-sequences" to "Последовательности в Kotlin"
    )

    fun getDisplayName(source: String): String {
        return SOURCE_DISPLAY_NAMES[source] ?: source
    }

    fun buildAugmentedPrompt(
        userMessage: String,
        relevantChunks: List<DocumentChunk>,
        maxContextTokens: Int = 800
    ): String {
        if (relevantChunks.isEmpty()) return userMessage

        val contextBuilder = StringBuilder()
        var estimatedTokens = 0

        for (chunk in relevantChunks) {
            // Truncate each chunk to ~300 tokens max to leave room for generation
            val truncatedText = truncateText(chunk.text, 900)
            val chunkTokens = estimateTokenCount(truncatedText)
            if (estimatedTokens + chunkTokens > maxContextTokens) break
            contextBuilder.appendLine(truncatedText)
            contextBuilder.appendLine()
            estimatedTokens += chunkTokens
        }

        return buildString {
            append("Context: ")
            appendLine(contextBuilder.toString().trim())
            appendLine()
            append("Question: $userMessage")
            appendLine()
            append("Answer only using the context above. Do not add links or references. Answer:")
        }
    }

    private fun truncateText(text: String, maxChars: Int): String {
        if (text.length <= maxChars) return text
        // Cut at last sentence boundary within limit
        val truncated = text.substring(0, maxChars)
        val lastPeriod = truncated.lastIndexOf('.')
        val lastNewline = truncated.lastIndexOf('\n')
        val cutPoint = maxOf(lastPeriod, lastNewline)
        return if (cutPoint > maxChars / 2) {
            truncated.substring(0, cutPoint + 1)
        } else {
            "$truncated..."
        }
    }

    fun getUniqueSourceNames(chunks: List<DocumentChunk>): List<String> {
        return chunks.map { getDisplayName(it.source) }.distinct()
    }

    private fun estimateTokenCount(text: String): Int {
        return (text.length / 3).coerceAtLeast(1)
    }
}
