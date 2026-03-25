package ru.haraev.localllmchat.di

import android.content.Context
import dagger.Module
import dagger.Provides
import okhttp3.OkHttpClient
import ru.haraev.localllmchat.data.inference.MediaPipeInferenceEngine
import ru.haraev.localllmchat.data.local.HfTokenManager
import ru.haraev.localllmchat.data.local.ModelFileManager
import ru.haraev.localllmchat.data.remote.ModelConfig
import ru.haraev.localllmchat.data.remote.ModelDownloader
import ru.haraev.localllmchat.data.rag.OnDeviceTextEmbedder
import ru.haraev.localllmchat.data.rag.RagIndex
import ru.haraev.localllmchat.data.repository.ChatRepositoryImpl
import ru.haraev.localllmchat.data.repository.ModelRepositoryImpl
import ru.haraev.localllmchat.data.repository.RagRepositoryImpl
import ru.haraev.localllmchat.domain.repository.ChatRepository
import ru.haraev.localllmchat.domain.repository.ModelRepository
import ru.haraev.localllmchat.domain.repository.RagRepository
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
object AppModule {

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        return OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    fun provideModelConfig(): ModelConfig {
        return ModelConfig()
    }

    @Provides
    @Singleton
    fun provideModelFileManager(@ApplicationContext context: Context): ModelFileManager {
        return ModelFileManager(context)
    }

    @Provides
    @Singleton
    fun provideHfTokenManager(@ApplicationContext context: Context): HfTokenManager {
        return HfTokenManager(context)
    }

    @Provides
    @Singleton
    fun provideModelDownloader(okHttpClient: OkHttpClient): ModelDownloader {
        return ModelDownloader(okHttpClient)
    }

    @Provides
    @Singleton
    fun provideMediaPipeInferenceEngine(@ApplicationContext context: Context): MediaPipeInferenceEngine {
        return MediaPipeInferenceEngine(context)
    }

    @Provides
    @Singleton
    fun provideModelRepository(
        @ApplicationContext context: Context,
        modelConfig: ModelConfig,
        modelFileManager: ModelFileManager,
        hfTokenManager: HfTokenManager
    ): ModelRepository {
        return ModelRepositoryImpl(context, modelConfig, modelFileManager, hfTokenManager)
    }

    @Provides
    @Singleton
    fun provideChatRepository(
        inferenceEngine: MediaPipeInferenceEngine
    ): ChatRepository {
        return ChatRepositoryImpl(inferenceEngine)
    }

    @Provides
    @Singleton
    fun provideRagIndex(@ApplicationContext context: Context): RagIndex {
        return RagIndex(context)
    }

    @Provides
    @Singleton
    fun provideOnDeviceTextEmbedder(@ApplicationContext context: Context): OnDeviceTextEmbedder {
        return OnDeviceTextEmbedder(context)
    }

    @Provides
    @Singleton
    fun provideRagRepository(
        ragIndex: RagIndex,
        textEmbedder: OnDeviceTextEmbedder
    ): RagRepository {
        return RagRepositoryImpl(ragIndex, textEmbedder)
    }
}
