package tn.esprit.dam.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import tn.esprit.dam.ui.theme.GradientLimeToCyan
import tn.esprit.dam.ui.theme.LimeGreen

/**
 * Circular progress indicator showing win rate percentage
 * Uses gradient colors matching the design guide
 */
@Composable
fun WinrateProgress(
    percentage: Float,
    modifier: Modifier = Modifier,
    size: Dp = 120.dp,
    strokeWidth: Dp = 12.dp,
    gradientColors: List<Color> = GradientLimeToCyan,
    backgroundColor: Color = Color.White.copy(alpha = 0.1f),
    animationDuration: Int = 1000
) {
    var animationPlayed by remember { mutableStateOf(false) }
    val currentPercentage by animateFloatAsState(
        targetValue = if (animationPlayed) percentage else 0f,
        animationSpec = tween(durationMillis = animationDuration),
        label = "winrate_animation"
    )

    LaunchedEffect(Unit) {
        animationPlayed = true
    }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        // Background circle
        Canvas(modifier = Modifier.fillMaxSize()) {
            val canvasSize = this.size.minDimension
            val radius = canvasSize / 2f - strokeWidth.toPx() / 2f

            // Background arc
            drawArc(
                color = backgroundColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(
                    x = (this.size.width - canvasSize) / 2f + strokeWidth.toPx() / 2f,
                    y = (this.size.height - canvasSize) / 2f + strokeWidth.toPx() / 2f
                ),
                size = Size(canvasSize - strokeWidth.toPx(), canvasSize - strokeWidth.toPx()),
                style = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
            )

            // Progress arc with gradient
            val sweepAngle = (currentPercentage / 100f) * 360f
            drawArc(
                brush = Brush.linearGradient(gradientColors),
                startAngle = -90f,
                sweepAngle = sweepAngle,
                useCenter = false,
                topLeft = Offset(
                    x = (this.size.width - canvasSize) / 2f + strokeWidth.toPx() / 2f,
                    y = (this.size.height - canvasSize) / 2f + strokeWidth.toPx() / 2f
                ),
                size = Size(canvasSize - strokeWidth.toPx(), canvasSize - strokeWidth.toPx()),
                style = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
            )
        }

        // Percentage text
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "${currentPercentage.toInt()}%",
                fontSize = 28.sp,
                fontWeight = FontWeight.Black,
                color = LimeGreen
            )
            Text(
                text = "Win Rate",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White.copy(alpha = 0.7f)
            )
        }
    }
}
