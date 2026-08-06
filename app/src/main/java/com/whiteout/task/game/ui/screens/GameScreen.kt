package com.whiteout.task.game.ui.screens

import android.content.pm.ActivityInfo
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.navigation.NavController
import com.whiteout.task.R
import com.whiteout.task.core.navigation.Routes
import com.whiteout.task.game.ui.GameViewModel
import com.whiteout.task.game.ui.components.GameIconButton
import com.whiteout.task.game.ui.components.OutlineText
import com.whiteout.task.game.ui.overlays.GameOverOverlay
import com.whiteout.task.game.ui.overlays.PauseOverlay

@Composable
fun GameScreen(
    navController: NavController, viewModel: GameViewModel = hiltViewModel()
) {
    val state by viewModel.gameState.collectAsState()
    val lifecycleOwner = LocalLifecycleOwner.current

    BackHandler {
        if (!state.isPaused && !state.isGameOver) {
            viewModel.pauseGame()
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE) {
                viewModel.pauseGame()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(Unit) { viewModel.startGame() }

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.bg),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(WindowInsets.safeDrawing.asPaddingValues())
        ) {
            val width = maxWidth.value
            val height = maxHeight.value

            state.items.forEach { item ->
                key(item.id) {
                    val scale by animateFloatAsState(
                        targetValue = if (item.isClicked) 0f else 1f,
                        animationSpec = tween(durationMillis = 300),
                        finishedListener = {
                            if (item.isClicked) {
                                viewModel.removeBlock(
                                    item.id
                                )
                            }
                        },
                        label = "scale"
                    )
                    val alpha by animateFloatAsState(
                        targetValue = if (item.isClicked) 0f else 1f,
                        animationSpec = tween(durationMillis = 300),
                        label = "alpha"
                    )

                    val itemSize = 80
                    val offsetX = (item.x * (width - itemSize)).dp
                    val offsetY = (item.y * (height - itemSize)).dp

                    Image(
                        painter = painterResource(id = item.imageRes),
                        contentDescription = null,
                        modifier = Modifier
                            .size(itemSize.dp)
                            .offset(x = offsetX, y = offsetY)
                            .graphicsLayer {
                                rotationZ = item.rotation
                                scaleX = scale
                                scaleY = scale
                                this.alpha = alpha
                            }
                            .clickable {
                                viewModel.onItemClicked(
                                    item.id
                                )
                            })
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(WindowInsets.safeDrawing.asPaddingValues())
                .padding(16.dp), verticalAlignment = Alignment.CenterVertically
        ) {
            GameIconButton(
                iconRes = R.drawable.ic_settings, onClick = { viewModel.pauseGame() })

            Spacer(modifier = Modifier.weight(1f))

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .border(
                        2.dp, Color.Black, RoundedCornerShape(12.dp)
                    )
                    .background(Color.White.copy(alpha = 0.8f))
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                OutlineText(
                    text = "Blocks: ${state.score}", fontSize = 20.sp, strokeWidth = 4f
                )
            }
        }

        if (state.isPaused && !state.isGameOver) {
            PauseOverlay(
                onResume = { viewModel.resumeGame() },
                onRestart = { viewModel.restartGame() },
                onHome = {
                    navController.navigate(Routes.MENU) {
                        popUpTo(Routes.GAME) { inclusive = true }
                    }
                })
        }

        if (state.isGameOver) {
            GameOverOverlay(
                score = state.score,
                highScore = state.highScore,
                onRestart = { viewModel.restartGame() },
                onHome = {
                    navController.navigate(Routes.MENU) {
                        popUpTo(Routes.GAME) { inclusive = true }
                    }
                })
        }
    }
}
