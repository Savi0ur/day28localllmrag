package ru.haraev.localllmchat

import android.app.Application
import ru.haraev.localllmchat.di.AppComponent
import ru.haraev.localllmchat.di.DaggerAppComponent

class App : Application() {

    lateinit var appComponent: AppComponent
        private set

    override fun onCreate() {
        super.onCreate()
        appComponent = DaggerAppComponent.factory().create(this)
    }
}
