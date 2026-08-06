package com.whiteout.task.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.whiteout.task.main.ui.splash.SplashScreen
import com.whiteout.task.game.ui.screens.MenuScreen
import com.whiteout.task.game.ui.screens.GameScreen
import com.whiteout.task.webview.ui.screens.WebViewScreen

@Composable
fun AppNavHost() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH,
        modifier = Modifier
    ) {
        composable(Routes.SPLASH) { SplashScreen(navController) }
        composable(Routes.MENU) { MenuScreen(navController) }
        composable(Routes.GAME) { GameScreen(navController) }
        composable(
            route = "${Routes.CONTENT}?url={url}",
            arguments = listOf(navArgument("url") {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            })
        ) { backStackEntry ->
            val url = backStackEntry.arguments?.getString("url")?.let {
                java.net.URLDecoder.decode(it, "UTF-8")
            } ?: "https://google.com"
            WebViewScreen(url = url)
        }
    }
}
