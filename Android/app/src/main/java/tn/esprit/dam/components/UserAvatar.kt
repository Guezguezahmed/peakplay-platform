package tn.esprit.dam.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import coil.request.ImageRequest
import tn.esprit.dam.ui.theme.Cyan
import tn.esprit.dam.ui.theme.LimeGreen

/**
 * Reusable User Avatar Component
 * Displays user's avatar from database URL, or falls back to initials
 * 
 * @param avatarUrl - URL of the user's avatar from database (can be null)
 * @param userName - User's name for generating initials
 * @param size - Size of the avatar (default 48.dp)
 * @param showBorder - Whether to show gradient border (default true)
 */
@Composable
fun UserAvatar(
    avatarUrl: String?,
    userName: String,
    size: Dp = 48.dp,
    showBorder: Boolean = true
) {
    Box(
        modifier = Modifier
            .size(size)
            .let { modifier ->
                if (showBorder) {
                    modifier.border(2.dp, Brush.linearGradient(listOf(LimeGreen, Cyan)), CircleShape)
                } else {
                    modifier
                }
            }
            .clip(CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (!avatarUrl.isNullOrBlank()) {
            // Load image from URL using Coil
            coil.compose.SubcomposeAsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(avatarUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = "Avatar of $userName",
                modifier = Modifier
                    .size(size)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop,
                loading = {
                    // Show initials while loading
                    Box(
                        modifier = Modifier
                            .size(size)
                            .background(
                                Brush.linearGradient(listOf(LimeGreen, Cyan)),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = getInitials(userName),
                            color = Color.White,
                            fontSize = (size.value / 3).sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                },
                error = {
                    // Fallback to initials if image fails to load
                    Box(
                        modifier = Modifier
                            .size(size)
                            .background(
                                Brush.linearGradient(listOf(LimeGreen, Cyan)),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = getInitials(userName),
                            color = Color.White,
                            fontSize = (size.value / 3).sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            )
        } else {
            // Fallback to initials
            Box(
                modifier = Modifier
                    .size(size)
                    .background(
                        Brush.linearGradient(listOf(LimeGreen, Cyan)),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = getInitials(userName),
                    color = Color.White,
                    fontSize = (size.value / 3).sp,
                    fontWeight = FontWeight.Black
                )
            }
        }
    }
}

/**
 * Extract initials from full name
 * Example: "John Doe" -> "JD"
 */
private fun getInitials(name: String): String {
    val parts = name.trim().split(" ")
    return when {
        parts.size >= 2 -> "${parts[0].first()}${parts[1].first()}".uppercase()
        parts.size == 1 && parts[0].isNotEmpty() -> parts[0].take(2).uppercase()
        else -> "?"
    }
}
