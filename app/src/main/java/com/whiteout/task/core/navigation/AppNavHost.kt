package com.whiteout.task.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.whiteout.task.main.ui.splash.SplashScreen
import com.whiteout.task.game.ui.screens.MenuScreen
import com.whiteout.task.game.ui.screens.GameScreen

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
    }
}
