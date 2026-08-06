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
import com.whiteout.task.webview.ui.WebViewActivity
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
                val intent = Intent(context, WebViewActivity::class.java).apply {
                    putExtra("url", current.url)
                }
                context.startActivity(intent)
                (context as? Activity)?.finish()
            }
        }
    }

    GameSplashScreenUI()
}
