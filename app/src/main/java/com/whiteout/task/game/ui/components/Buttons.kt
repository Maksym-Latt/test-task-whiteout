package com.whiteout.task.game.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun GameButton(
    text: String, onClick: () -> Unit, modifier: Modifier = Modifier, iconRes: Int? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1.0f, label = "buttonScale"
    )
    val alpha by animateFloatAsState(
        targetValue = if (isPressed) 0.85f else 1.0f, label = "buttonAlpha"
    )

    val buttonColors = listOf(Color(0xFF6E6E6E), Color(0xFF4A4A4A), Color(0xFF2E2E2E))

    Box(modifier = modifier
        .fillMaxWidth()
        .height(60.dp)
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
            this.alpha = alpha
        }
        .clip(RoundedCornerShape(12.dp))
        .background(Brush.verticalGradient(buttonColors))
        .border(2.dp, Color.Black, RoundedCornerShape(12.dp))
        .clickable(
            interactionSource = interactionSource, indication = null, onClick = onClick
        ), contentAlignment = Alignment.Center) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 16.dp)
        ) {
            if (iconRes != null) {
                Image(
                    painter = painterResource(id = iconRes),
                    contentDescription = null,
                    modifier = Modifier.size(24.dp)
                )
                Box(modifier = Modifier.width(8.dp))
            }
            OutlineText(
                text = text, fontSize = 20.sp
            )
        }
    }
}

@Composable
fun GameIconButton(iconRes: Int, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.90f else 1.0f, label = "iconButtonScale"
    )
    val alpha by animateFloatAsState(
        targetValue = if (isPressed) 0.85f else 1.0f, label = "iconButtonAlpha"
    )

    val buttonColors = listOf(Color(0xFF6E6E6E), Color(0xFF4A4A4A), Color(0xFF2E2E2E))

    Box(modifier = modifier
        .width(70.dp)
        .height(50.dp)
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
            this.alpha = alpha
        }
        .clip(RoundedCornerShape(25.dp))
        .background(Brush.verticalGradient(buttonColors))
        .border(2.dp, Color.Black, RoundedCornerShape(25.dp))
        .clickable(
            interactionSource = interactionSource, indication = null, onClick = onClick
        ), contentAlignment = Alignment.Center) {
        Image(
            painter = painterResource(id = iconRes),
            contentDescription = null,
            modifier = Modifier.size(24.dp)
        )
    }
}
