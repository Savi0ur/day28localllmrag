package ru.haraev.localllmchat.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import ru.haraev.localllmchat.di.AppComponent
import ru.haraev.localllmchat.presentation.chat.ChatScreen
import ru.haraev.localllmchat.presentation.models.ModelsScreen

@Composable
fun AppNavGraph(
    appComponent: AppComponent,
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Routes.MODELS
    ) {
        composable(Routes.MODELS) {
            val viewModel = remember { appComponent.modelsViewModel() }
            ModelsScreen(
                viewModel = viewModel,
                onNavigateToChat = { modelId ->
                    navController.navigate(Routes.chatRoute(modelId))
                }
            )
        }

        composable(
            route = Routes.CHAT,
            arguments = listOf(
                navArgument("modelId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val modelId = backStackEntry.arguments?.getString("modelId") ?: return@composable
            val viewModel = remember { appComponent.chatViewModel() }
            ChatScreen(
                viewModel = viewModel,
                modelId = modelId,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
