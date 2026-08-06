package com.whiteout.task.main.ui.splash

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavController
import com.whiteout.task.core.navigation.Routes
import com.whiteout.task.game.ui.screens.GameSplashScreenUI
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(navController: NavController) {
    LaunchedEffect(Unit) {
        delay(1500)
        navController.navigate(Routes.MENU) {
            popUpTo(Routes.SPLASH) { inclusive = true }
        }
    }

    GameSplashScreenUI()
}
