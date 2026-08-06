package com.whiteout.task.game.ui.screens

import android.content.pm.ActivityInfo
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.whiteout.task.R
import com.whiteout.task.core.navigation.Routes
import com.whiteout.task.game.ui.GameViewModel
import com.whiteout.task.game.ui.components.GameButton
import com.whiteout.task.game.ui.components.GameTitle
import com.whiteout.task.game.ui.overlays.ScoreOverlay

@Composable
fun MenuScreen(
    navController: NavController, viewModel: GameViewModel = hiltViewModel()
) {
    var showScoreOverlay by remember { mutableStateOf(false) }
    val state by viewModel.gameState.collectAsState()

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.bg),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(WindowInsets.safeDrawing.asPaddingValues())
                .padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.weight(2f))

            GameTitle()

            Spacer(modifier = Modifier.weight(2f))

            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxWidth(0.6f)
            ) {
                GameButton(
                    text = "PLAY",
                    onClick = { navController.navigate(Routes.GAME) },
                    iconRes = R.drawable.ic_play
                )

                GameButton(
                    text = "SCORE",
                    onClick = { showScoreOverlay = true },
                    iconRes = R.drawable.ic_cup
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            Image(
                painter = painterResource(id = R.drawable.logo_cow),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .weight(4f, fill = true),
                contentScale = ContentScale.Fit
            )
        }
    }

    if (showScoreOverlay) {
        ScoreOverlay(highScore = state.highScore, onDismiss = { showScoreOverlay = false })
    }
}
