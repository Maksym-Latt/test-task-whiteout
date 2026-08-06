package com.whiteout.task.game.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp

@Composable
fun GameTitle(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally
    ) {
        OutlineText(
            text = "MINE",
            fontSize = 60.sp,
            outlineColor = Color.Black,
            fillColors = listOf(Color(0xFF3D403D), Color(0xFF5B5D5B), Color(0xFF7E7F7E)),
            strokeWidth = 10f
        )
        OutlineText(
            text = "BLOCK",
            fontSize = 60.sp,
            outlineColor = Color.Black,
            fillColors = listOf(Color(0xFFFFFFFF), Color(0xFFFFFFFF), Color(0xFFFFFFFF)),
            strokeWidth = 10f
        )
    }
}
