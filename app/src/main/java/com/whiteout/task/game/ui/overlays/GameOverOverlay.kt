package com.whiteout.task.game.ui.overlays

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.whiteout.task.game.ui.components.GameButton
import com.whiteout.task.game.ui.components.OutlineText

@Composable
fun GameOverOverlay(
    score: Int,
    highScore: Int,
    onRestart: () -> Unit,
    onHome: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.6f))
            .pointerInput(Unit) {},
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(32.dp)
        ) {
            OutlineText(
                text = "GAME OVER",
                fontSize = 40.sp,
                fillColors = listOf(Color(0xFFFF4D4D), Color(0xFF990000))
            )

            Spacer(modifier = Modifier.height(24.dp))

            OutlineText(
                text = "Score: $score",
                fontSize = 28.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlineText(
                text = "Best: $highScore",
                fontSize = 24.sp,
                fillColors = listOf(Color(0xFFFFD700), Color(0xFFFFA500))
            )

            Spacer(modifier = Modifier.height(32.dp))

            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxWidth(0.6f)
            ) {
                GameButton(
                    text = "TRY AGAIN",
                    onClick = onRestart
                )

                GameButton(
                    text = "MENU",
                    onClick = onHome
                )
            }
        }
    }
}
