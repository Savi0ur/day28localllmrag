package ru.haraev.localllmchat.di

import android.content.Context
import dagger.BindsInstance
import dagger.Component
import ru.haraev.localllmchat.presentation.chat.ChatViewModel
import ru.haraev.localllmchat.presentation.models.ModelsViewModel
import ru.haraev.localllmchat.worker.ModelDownloadWorker
import javax.inject.Singleton

@Singleton
@Component(modules = [AppModule::class])
interface AppComponent {

    fun modelsViewModel(): ModelsViewModel
    fun chatViewModel(): ChatViewModel

    fun inject(worker: ModelDownloadWorker)

    @Component.Factory
    interface Factory {
        fun create(@BindsInstance @ApplicationContext context: Context): AppComponent
    }
}
