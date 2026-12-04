package tn.esprit.dam.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import tn.esprit.dam.R
import tn.esprit.dam.ui.theme.*

@Composable
fun WelcomeScreen3(navController: NavController) {
    // Premium Design Background
    val BackgroundColor = Color(0xFF0A0E27)
    val BackgroundGradientEnd = Color(0xFF1A1F3A)
    val LimeAccent = Color(0xFFA3FF12)
    val CyanAccent = Color(0xFF00D9FF)
    val PrimaryText = Color.White
    val SecondaryText = Color(0xFFB0B8C1)

    Box(modifier = Modifier.fillMaxSize()) {
        // 1. Background Gradient
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(BackgroundGradientEnd, BackgroundColor, BackgroundColor),
                        radius = 1000f
                    )
                )
        )

        // 2. Floating Blobs (Decoration)
        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(288.dp)
                    .offset(x = 100.dp, y = (-50).dp)
                    .background(LimeAccent.copy(alpha = 0.05f), CircleShape)
                    .blur(64.dp)
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .size(256.dp)
                    .offset(x = (-50).dp, y = 100.dp)
                    .background(CyanAccent.copy(alpha = 0.05f), CircleShape)
                    .blur(64.dp)
            )
        }

        // 3. Content Box
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 40.dp)
        ) {
            // SKIP BUTTON (Optional on last screen, but keeping for consistency)
            Text(
                text = "skip",
                fontSize = 16.sp,
                color = SecondaryText,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 40.dp)
                    .clickable {
                        navController.navigate("LoginScreen") {
                            popUpTo(navController.graph.startDestinationId) { inclusive = true }
                        }
                    }
            )

            // ILLUSTRATION
            Image(
                painter = painterResource(id = R.drawable.third_page_illustration),
                contentDescription = "Soccer Illustration for page 3",
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .heightIn(max = 450.dp)
                    .padding(top = 120.dp)
            )

            // TEXT CONTENT
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(bottom = 130.dp)
            ) {
                Text(
                    text = "See the final",
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryText
                )
                Text(
                    text = "score",
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryText
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Find and Win the trophy",
                    fontSize = 18.sp,
                    color = SecondaryText
                )
                Spacer(modifier = Modifier.height(32.dp))

                // DOTS
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    WelcomeDot3(isSelected = false, activeColor = LimeAccent)
                    WelcomeDot3(isSelected = false, activeColor = LimeAccent)
                    WelcomeDot3(isSelected = true, activeColor = LimeAccent)
                }
            }

            // NEXT BUTTON (Navigates to Login)
            IconButton(
                onClick = {
                    navController.navigate("LoginScreen") {
                        popUpTo(navController.graph.startDestinationId) { inclusive = true }
                    }
                },
                modifier = Modifier
                    .size(64.dp)
                    .align(Alignment.BottomEnd)
                    .shadow(16.dp, CircleShape, spotColor = LimeAccent.copy(alpha = 0.5f))
                    .background(
                        Brush.linearGradient(listOf(LimeAccent, Color(0xFF00E676))),
                        CircleShape
                    )
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.arrow_icon),
                    contentDescription = "Go to Login Screen",
                    tint = Color(0xFF0A0E27)
                )
            }
        }
    }
}

// Reuse Dot Composable
@Composable
private fun WelcomeDot3(isSelected: Boolean, activeColor: Color) {
    Box(
        modifier = Modifier
            .width(if (isSelected) 32.dp else 10.dp)
            .height(10.dp)
            .clip(CircleShape)
            .background(if (isSelected) activeColor else Color.White.copy(alpha = 0.2f))
    )
}

@Preview(showBackground = true)
@Composable
fun WelcomeScreen3Preview() {
    WelcomeScreen3(navController = rememberNavController())
}