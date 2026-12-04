package tn.esprit.dam.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import tn.esprit.dam.ui.theme.*

/**
 * Animated gradient background with floating orbs
 * Used on splash, login, signup, and other auth screens
 */
@Composable
fun AnimatedBackground(
    modifier: Modifier = Modifier,
    gradientColors: List<Color> = listOf(DarkNavy, LighterNavy, DarkNavy)
) {
    // Animated background position for gradient
    val infiniteTransition = rememberInfiniteTransition(label = "gradient_animation")
    val gradientOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ), label = "gradient_offset"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.linearGradient(
                    colors = gradientColors,
                    start = androidx.compose.ui.geometry.Offset(0f, gradientOffset * 1000),
                    end = androidx.compose.ui.geometry.Offset(1000f, (1 - gradientOffset) * 1000)
                )
            )
    ) {
        // Floating orb 1 - Lime
        FloatingOrb(
            color = LimeGreen.copy(alpha = 0.1f),
            size = 320.dp,
            offsetX = 80.dp,
            offsetY = 160.dp,
            duration = 6000,
            delay = 0
        )
        
        // Floating orb 2 - Cyan
        FloatingOrb(
            color = Cyan.copy(alpha = 0.1f),
            size = 280.dp,
            offsetX = -40.dp,
            offsetY = -100.dp,
            duration = 7000,
            delay = 1000
        )
        
        // Floating orb 3 - Purple
        FloatingOrb(
            color = Purple.copy(alpha = 0.1f),
            size = 240.dp,
            offsetX = -80.dp,
            offsetY = 400.dp,
            duration = 5500,
            delay = 2000
        )
        
        // Floating orb 4 - Pink
        FloatingOrb(
            color = Pink.copy(alpha = 0.1f),
            size = 200.dp,
            offsetX = 120.dp,
            offsetY = -160.dp,
            duration = 6500,
            delay = 1500
        )
    }
}

/**
 * Individual floating orb with animation
 */
@Composable
private fun FloatingOrb(
    color: Color,
    size: androidx.compose.ui.unit.Dp,
    offsetX: androidx.compose.ui.unit.Dp,
    offsetY: androidx.compose.ui.unit.Dp,
    duration: Int,
    delay: Int
) {
    val infiniteTransition = rememberInfiniteTransition(label = "orb_animation_${color.hashCode()}")
    
    val animatedOffsetY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -40f,
        animationSpec = infiniteRepeatable(
            animation = tween(duration, easing = LinearEasing, delayMillis = delay),
            repeatMode = RepeatMode.Reverse
        ), label = "orb_offset_y"
    )

    Box(
        modifier = Modifier
            .offset(x = offsetX, y = offsetY + animatedOffsetY.dp)
            .size(size)
            .background(color = color, shape = CircleShape)
            .blur(64.dp)
    )
}
