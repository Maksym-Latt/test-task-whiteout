package com.whiteout.task.main.ui.splash

import android.app.Activity
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.whiteout.task.core.navigation.Routes
import com.whiteout.task.game.ui.screens.GameSplashScreenUI
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    navController: NavController,
    viewModel: SplashViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(state) {
        when (val current = state) {
            SplashNavigationTarget.Initializing -> Unit
            SplashNavigationTarget.ProceedToGame -> {
                navController.navigate(Routes.MENU) {
                    popUpTo(Routes.SPLASH) { inclusive = true }
                }
            }
            is SplashNavigationTarget.RedirectToWeb -> {
                val encodedUrl = java.net.URLEncoder.encode(current.url, "UTF-8")
                navController.navigate("${Routes.CONTENT}?url=$encodedUrl") {
                    popUpTo(Routes.SPLASH) { inclusive = true }
                }
            }
        }
    }

    GameSplashScreenUI()
}
