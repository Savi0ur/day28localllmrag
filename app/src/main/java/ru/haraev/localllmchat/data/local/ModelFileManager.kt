package ru.haraev.localllmchat.data.local

import android.content.Context
import java.io.File

class ModelFileManager(
    private val context: Context
) {

    private val modelsDir: File
        get() = File(context.filesDir, MODELS_DIR).also { it.mkdirs() }

    fun getModelFile(fileName: String): File {
        return File(modelsDir, fileName)
    }

    fun isModelDownloaded(fileName: String): Boolean {
        return getModelFile(fileName).exists()
    }

    fun getModelFilePath(fileName: String): String? {
        val file = getModelFile(fileName)
        return if (file.exists()) file.absolutePath else null
    }

    fun deleteModel(fileName: String): Boolean {
        val file = getModelFile(fileName)
        val tempFile = File(file.absolutePath + ".tmp")
        tempFile.delete()
        return file.delete()
    }

    companion object {
        private const val MODELS_DIR = "models"
    }
}
