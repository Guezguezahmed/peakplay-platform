package tn.esprit.dam.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import tn.esprit.dam.R
import tn.esprit.dam.components.AnimatedBackground
import tn.esprit.dam.ui.theme.*

data class WelcomeSlide(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val image: Int,
    val gradient: List<Color>,
    val bgGradient: List<Color>
)

@Composable
fun WelcomeScreen(navController: NavController) {
    var currentSlideIndex by remember { mutableIntStateOf(0) }

    val slides = remember {
        listOf(
            WelcomeSlide(
                title = "Manage Tournaments",
                description = "Create and manage football tournaments with ease. Track teams, schedule matches, and crown champions.",
                icon = Icons.Default.EmojiEvents,
                image = R.drawable.event_stadium_sunset,
                gradient = GradientLimeToCyan,
                bgGradient = listOf(LimeGreen.copy(alpha = 0.2f), Color.Transparent, Cyan.copy(alpha = 0.2f))
            ),
            WelcomeSlide(
                title = "Build Your Team",
                description = "Recruit players, hire coaches, and manage your academy staff. Create a winning team from the ground up.",
                icon = Icons.Default.Group,
                image = R.drawable.event_trophy_winner,
                gradient = GradientPurpleToIndigo,
                bgGradient = listOf(Purple.copy(alpha = 0.2f), Color.Transparent, Indigo.copy(alpha = 0.2f))
            ),
            WelcomeSlide(
                title = "Track Performance",
                description = "Monitor stats, analyze performance, and climb the leaderboards. Become the ultimate football academy.",
                icon = Icons.Default.Star,
                image = R.drawable.event_player_skill,
                gradient = GradientOrangeToRed,
                bgGradient = listOf(Orange.copy(alpha = 0.2f), Color.Transparent, Red.copy(alpha = 0.2f))
            )
        )
    }

    val currentSlide = slides[currentSlideIndex]

    Box(modifier = Modifier.fillMaxSize()) {
        // Animated Background
        AnimatedBackground()
        
        // Slide Background Gradient Overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.linearGradient(currentSlide.bgGradient))
        )

        // Skip Button
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 48.dp, end = 24.dp)
                .background(GlassLight, CircleShape)
                .clickable {
                    navController.navigate("LoginScreen") {
                        popUpTo("welcome_screen") { inclusive = true }
                    }
                }
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Text(
                text = "Skip",
                color = SecondaryText,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
        }

        // Content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
                .padding(top = 100.dp, bottom = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Image Section with Animation
            AnimatedContent(
                targetState = currentSlide,
                transitionSpec = {
                    fadeIn(animationSpec = tween(500)) + scaleIn(initialScale = 0.9f) togetherWith
                            fadeOut(animationSpec = tween(500))
                },
                label = "image_transition"
            ) { slide ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(320.dp),
                    contentAlignment = Alignment.Center
                ) {
                    // Background Glow
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp)
                            .blur(40.dp)
                            .background(Brush.linearGradient(slide.gradient), RoundedCornerShape(40.dp))
                    )

                    // Image Container
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(10.dp)
                            .shadow(20.dp, RoundedCornerShape(40.dp), spotColor = slide.gradient.first())
                            .clip(RoundedCornerShape(40.dp))
                    ) {
                        Image(
                            painter = painterResource(id = slide.image),
                            contentDescription = slide.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        
                        // Gradient Overlay
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color.Transparent, DarkNavy.copy(alpha = 0.5f))
                                    )
                                )
                        )
                    }

                    // Icon Badge
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .offset(y = 30.dp)
                            .size(80.dp)
                            .rotate(6f)
                            .shadow(10.dp, RoundedCornerShape(20.dp))
                            .background(Brush.linearGradient(slide.gradient), RoundedCornerShape(20.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = slide.icon,
                            contentDescription = null,
                            tint = DarkNavy,
                            modifier = Modifier.size(40.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Text Content
            AnimatedContent(
                targetState = currentSlide,
                transitionSpec = {
                    slideInVertically { height -> height } + fadeIn() togetherWith
                            slideOutVertically { height -> -height } + fadeOut()
                },
                label = "text_transition"
            ) { slide ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = slide.title,
                        color = PrimaryText,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Black,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = slide.description,
                        color = SecondaryText,
                        fontSize = 16.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 24.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(48.dp))

            // Pagination Dots
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 32.dp)
            ) {
                slides.forEachIndexed { index, slide ->
                    val isSelected = index == currentSlideIndex
                    val width by animateDpAsState(if (isSelected) 32.dp else 8.dp, label = "dot_width")
                    
                    Box(
                        modifier = Modifier
                            .height(8.dp)
                            .width(width)
                            .clip(CircleShape)
                            .background(
                                if (isSelected) Brush.linearGradient(slide.gradient)
                                else androidx.compose.ui.graphics.SolidColor(Color.White.copy(alpha = 0.2f))
                            )
                    )
                }
            }

            // Next/Get Started Button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .shadow(
                        elevation = 20.dp,
                        shape = RoundedCornerShape(16.dp),
                        spotColor = currentSlide.gradient.first().copy(alpha = 0.5f)
                    )
                    .background(Brush.linearGradient(currentSlide.gradient), RoundedCornerShape(16.dp))
                    .clickable {
                        if (currentSlideIndex < slides.size - 1) {
                            currentSlideIndex++
                        } else {
                            navController.navigate("LoginScreen") {
                                popUpTo("welcome_screen") { inclusive = true }
                            }
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (currentSlideIndex < slides.size - 1) "Next" else "Get Started",
                        color = DarkNavy,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = DarkNavy,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun WelcomeScreenPreview() {
    DAMTheme {
        WelcomeScreen(navController = rememberNavController())
    }
}
