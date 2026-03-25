package ru.haraev.localllmchat.domain.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

@Serializable
data class DocumentChunk(
    val text: String,
    val source: String,
    @Transient
    var embedding: FloatArray = FloatArray(0)
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is DocumentChunk) return false
        return text == other.text && source == other.source
    }

    override fun hashCode(): Int {
        var result = text.hashCode()
        result = 31 * result + source.hashCode()
        return result
    }
}
