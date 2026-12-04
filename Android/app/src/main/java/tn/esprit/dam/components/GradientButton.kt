package tn.esprit.dam.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import tn.esprit.dam.ui.theme.*

/**
 * Primary gradient button with lime-cyan gradient
 * Features neon glow shadow and scale animation on press
 */
@Composable
fun GradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    gradientColors: List<Color> = GradientLimeToCyan,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    cornerRadius: Dp = 16.dp,
    fontSize: TextUnit = 18.sp,
    contentPadding: PaddingValues = PaddingValues(vertical = 16.dp, horizontal = 24.dp)
) {
    var isPressed by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ), label = "button_scale"
    )

    Box(
        modifier = modifier
            .scale(scale)
            .shadow(
                elevation = 16.dp,
                shape = RoundedCornerShape(cornerRadius),
                ambientColor = if (enabled) LimeGreen.copy(alpha = 0.3f) else Color.Transparent,
                spotColor = if (enabled) Cyan.copy(alpha = 0.3f) else Color.Transparent
            )
            .clip(RoundedCornerShape(cornerRadius))
            .background(
                brush = if (enabled) {
                    Brush.linearGradient(gradientColors)
                } else {
                    Brush.linearGradient(listOf(Color.Gray, Color.DarkGray))
                }
            )
            .clickable(
                enabled = enabled,
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) {
                isPressed = true
                onClick()
                scope.launch {
                    kotlinx.coroutines.delay(100)
                    isPressed = false
                }
            }
            .padding(contentPadding),
        contentAlignment = Alignment.Center
    ) {
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = TextOnPrimary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                color = TextOnPrimary,
                fontSize = fontSize,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

/**
 * Outlined button with gradient border
 */
@Composable
fun OutlinedGradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    gradientColors: List<Color> = GradientLimeToCyan,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    cornerRadius: Dp = 16.dp,
    fontSize: TextUnit = 16.sp
) {
    var isPressed by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ), label = "outlined_button_scale"
    )

    Box(
        modifier = modifier
            .scale(scale)
            .clip(RoundedCornerShape(cornerRadius))
            .background(Color.Transparent)
            .clickable(
                enabled = enabled,
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) {
                isPressed = true
                onClick()
                scope.launch {
                    kotlinx.coroutines.delay(100)
                    isPressed = false
                }
            }
            .padding(2.dp) // Space for gradient border
    ) {
        // Gradient border
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    brush = if (enabled) {
                        Brush.linearGradient(gradientColors)
                    } else {
                        Brush.linearGradient(listOf(Color.Gray, Color.DarkGray))
                    },
                    shape = RoundedCornerShape(cornerRadius)
                )
        )
        
        // Inner content
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(2.dp)
                .background(
                    color = DarkNavy,
                    shape = RoundedCornerShape(cornerRadius - 2.dp)
                )
                .padding(vertical = 12.dp, horizontal = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (enabled) LimeGreen else Color.Gray,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = text,
                    color = if (enabled) LimeGreen else Color.Gray,
                    fontSize = fontSize,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
