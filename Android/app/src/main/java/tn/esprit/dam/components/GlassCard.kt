package tn.esprit.dam.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import tn.esprit.dam.ui.theme.GlassBorder
import tn.esprit.dam.ui.theme.GlassDark
import tn.esprit.dam.ui.theme.GlassLight

/**
 * Glass morphism card component with backdrop blur effect
 * Used throughout the app for modern, elevated UI elements
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    isDark: Boolean = true,
    cornerRadius: Dp = 24.dp,
    borderWidth: Dp = 1.dp,
    padding: Dp = 16.dp,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(
                color = if (isDark) GlassDark else GlassLight
            )
            .border(
                width = borderWidth,
                color = GlassBorder,
                shape = RoundedCornerShape(cornerRadius)
            )
            .padding(padding)
    ) {
        content()
    }
}

/**
 * Glass card with gradient background for special emphasis
 */
@Composable
fun GradientGlassCard(
    modifier: Modifier = Modifier,
    gradientColors: List<Color>,
    cornerRadius: Dp = 24.dp,
    borderWidth: Dp = 1.dp,
    padding: Dp = 16.dp,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(
                brush = Brush.linearGradient(gradientColors)
            )
            .border(
                width = borderWidth,
                color = GlassBorder,
                shape = RoundedCornerShape(cornerRadius)
            )
            .padding(padding)
    ) {
        content()
    }
}
