package com.whiteout.task.game.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.whiteout.task.R

val TitanOne = FontFamily(Font(R.font.titan_one_regular))

@OptIn(ExperimentalTextApi::class)
@Composable
fun OutlineText(
    text: String,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 24.sp,
    textAlign: TextAlign = TextAlign.Center,
    outlineColor: Color = Color.Black,
    fillColors: List<Color> = listOf(Color.White, Color.White, Color.White),
    strokeWidth: Float = 4f
) {
    val density = LocalDensity.current
    val strokeWidthPx = with(density) { strokeWidth.dp.toPx() }

    Box(modifier = modifier) {
        Text(
            text = text,
            fontSize = fontSize,
            fontFamily = TitanOne,
            textAlign = textAlign,
            style = TextStyle.Default.copy(
                drawStyle = Stroke(
                    miter = 10f, width = strokeWidthPx, join = StrokeJoin.Round
                ),
                color = outlineColor,
            )
        )
        Text(
            text = text,
            fontSize = fontSize,
            fontFamily = TitanOne,
            textAlign = textAlign,
            style = TextStyle.Default.copy(
                brush = Brush.verticalGradient(fillColors),
            )
        )
    }
}
