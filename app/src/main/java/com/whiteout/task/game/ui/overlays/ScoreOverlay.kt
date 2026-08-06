package com.whiteout.task.game.ui.overlays

import androidx.compose.foundation.background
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
fun ScoreOverlay(
    highScore: Int,
    onDismiss: () -> Unit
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
                text = "HIGH SCORE",
                fontSize = 40.sp,
                fillColors = listOf(Color(0xFFFFD700), Color(0xFFFFA500))
            )

            Spacer(modifier = Modifier.height(32.dp))

            OutlineText(
                text = "$highScore",
                fontSize = 48.sp,
                fillColors = listOf(Color(0xFFFFD700), Color(0xFFFFA500))
            )

            Spacer(modifier = Modifier.height(32.dp))

            GameButton(
                text = "BACK",
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(0.6f)
            )
        }
    }
}
