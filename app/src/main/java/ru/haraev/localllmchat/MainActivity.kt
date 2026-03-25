package ru.haraev.localllmchat

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import ru.haraev.localllmchat.presentation.navigation.AppNavGraph
import ru.haraev.localllmchat.presentation.theme.LocalLlmChatTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val appComponent = (application as App).appComponent

        setContent {
            LocalLlmChatTheme {
                AppNavGraph(appComponent = appComponent)
            }
        }
    }
}
