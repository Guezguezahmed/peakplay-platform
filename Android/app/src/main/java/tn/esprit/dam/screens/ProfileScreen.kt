package tn.esprit.dam.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight // FIX: Use AutoMirrored version
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flare
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Scoreboard
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.SportsSoccer
import androidx.compose.material.icons.outlined.Timeline
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.launch
import tn.esprit.dam.components.HomeBottomNavigationBar

// --- 1. Custom Colors and Data Models ---

// Custom colors based on the images (STATIC COLORS - used for branding)
val PrimaryGreen = Color(0xFF4CAF50) // For the main profile card and 'W'
val PurpleAccent = Color(0xFF673AB7) // For Assists icon
val BlueAccent = Color(0xFF2196F3) // For Goals Scored icon
val OrangeAccent = Color(0xFFFF9800) // For Clean Sheets icon and Hat Trick achievement
val RedLoss = Color(0xFFF44336) // For 'L' match result
val GrayDraw = Color(0xFF9E9E9E) // For 'D' match result
// LightGrayCard will be dynamically defined based on theme using colorScheme.surfaceVariant

data class UserProfile(
    val initials: String,
    val name: String,
    val handle: String,
    val level: Int,
    val wins: Int,
    val losses: Int,
    val winRate: String,
    val goalsScored: Int,
    val assists: Int,
    val cleanSheets: Int,
    val totalMatches: Int,
    val favoriteStadium: String,
    val memberSince: String
)

data class Achievement(
    val icon: ImageVector,
    val iconColor: Color,
    val title: String,
    val description: String,
    val unlocked: Boolean = true // Assuming the visible ones are unlocked
)

data class MatchResult(
    val status: String, // "W", "L", "D"
    val title: String,
    val date: String,
    val score: String
)

// Mock Data for the screen (Unchanged)
val mockUserProfile = UserProfile(
    initials = "AR",
    name = "Alex Rodriguez",
    handle = "alexrod",
    level = 12,
    wins = 28,
    losses = 12,
    winRate = "62%",
    goalsScored = 84,
    assists = 32,
    cleanSheets = 15,
    totalMatches = 45,
    favoriteStadium = "Arena Sports Complex",
    memberSince = "January 2024"
)

val mockAchievements = listOf(
    Achievement(Icons.Filled.MilitaryTech, OrangeAccent, "Hat Trick Hero", "Score 3 goals in one match"),
    Achievement(Icons.Filled.Flare, OrangeAccent, "Winning Streak", "Win 5 matches in a row"),
    Achievement(Icons.Filled.EmojiEvents, OrangeAccent, "Tournament Champion", "Win a tournament"),
    Achievement(Icons.Filled.Star, PrimaryGreen, "Perfect Season", "Win all league matches", unlocked = false)
)

val mockMatches = listOf(
    MatchResult("W", "Champions Cup", "Nov 5", "3-1"),
    MatchResult("W", "Sunday League", "Nov 3", "2-0"),
    MatchResult("L", "Quick Match", "Nov 1", "1-2"),
    MatchResult("W", "Elite Knockout", "Oct 28", "4-2"),
    MatchResult("D", "Weekend Warriors", "Oct 25", "2-2")
)

// --- 2. Reusable Composable Components ---

// NOTE: ProfileTopBar function was removed as requested.

@Composable
fun MainProfileCard(user: UserProfile) {
    Card(
        shape = RoundedCornerShape(20.dp),
        // Use the fixed PrimaryGreen for the dominant color of the card
        colors = CardDefaults.cardColors(containerColor = PrimaryGreen),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                // Initials Circle (Avatar)
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.3f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = user.initials,
                        color = Color.White,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(Modifier.width(16.dp))

                Column {
                    Text(
                        text = user.name,
                        color = Color.White,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold)
                    )
                    Text(
                        text = "@${user.handle}",
                        color = Color.White.copy(alpha = 0.7f),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(Modifier.height(4.dp))
                    // Level Badge
                    Card(
                        shape = RoundedCornerShape(8.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.8f)),
                    ) {
                        Text(
                            text = "Level ${user.level}",
                            // Use PrimaryGreen for contrast on the light badge
                            color = PrimaryGreen,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            // Stats Row (Wins, Losses, Win Rate)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                ProfileStatCircle(value = user.wins.toString(), label = "Wins", color = Color.White.copy(alpha = 0.1f))
                ProfileStatCircle(value = user.losses.toString(), label = "Losses", color = Color.White.copy(alpha = 0.1f))
                ProfileStatCircle(value = user.winRate, label = "Win Rate", color = Color.White.copy(alpha = 0.1f))
            }
        }
    }
}

@Composable
fun ProfileStatCircle(value: String, label: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(70.dp)
                .clip(CircleShape)
                .background(color),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = value,
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.9f),
            fontSize = 12.sp
        )
    }
}

@Composable
fun QuickStatsGrid(user: UserProfile) {
    // Use surfaceVariant for secondary card backgrounds
    val cardBackground = MaterialTheme.colorScheme.surfaceVariant
    val textPrimary = MaterialTheme.colorScheme.onSurface
    val textSecondary = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)

    val stats = listOf(
        Triple(Icons.Outlined.SportsSoccer, BlueAccent, user.goalsScored.toString() to "Goals Scored"),
        Triple(Icons.Outlined.Timeline, PurpleAccent, user.assists.toString() to "Assists"),
        Triple(Icons.Filled.Scoreboard, OrangeAccent, user.cleanSheets.toString() to "Clean Sheets"),
        Triple(Icons.Filled.People, PrimaryGreen, user.totalMatches.toString() to "Total Matches"),
    )

    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        // 2x2 Grid Layout
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            QuickStatCard(stats[0].first, stats[0].second, stats[0].third.first, stats[0].third.second, cardBackground, textPrimary, textSecondary, Modifier.weight(1f))
            Spacer(Modifier.width(16.dp))
            QuickStatCard(stats[1].first, stats[1].second, stats[1].third.first, stats[1].third.second, cardBackground, textPrimary, textSecondary, Modifier.weight(1f))
        }
        Spacer(Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            QuickStatCard(stats[2].first, stats[2].second, stats[2].third.first, stats[2].third.second, cardBackground, textPrimary, textSecondary, Modifier.weight(1f))
            Spacer(Modifier.width(16.dp))
            QuickStatCard(stats[3].first, stats[3].second, stats[3].third.first, stats[3].third.second, cardBackground, textPrimary, textSecondary, Modifier.weight(1f))
        }
    }
}

@Composable
fun QuickStatCard(
    icon: ImageVector,
    iconColor: Color,
    value: String,
    label: String,
    cardColor: Color,
    textPrimaryColor: Color,
    textSecondaryColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardColor),
        modifier = modifier.height(110.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Icon(
                icon,
                contentDescription = label,
                tint = iconColor,
                modifier = Modifier.size(24.dp)
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = textPrimaryColor
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = textSecondaryColor
            )
        }
    }
}

@Composable
fun SectionHeader(title: String, showViewAll: Boolean = true) {
    val textPrimary = MaterialTheme.colorScheme.onBackground
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
            color = textPrimary
        )
        if (showViewAll) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.offset(x = 8.dp) // Offset to visually align the right edge
            ) {
                Text(
                    text = "View All",
                    color = PrimaryGreen,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                    modifier = Modifier.clickable { /* Handle view all click */ }
                )
                Icon(
                    // FIX: Replaced deprecated Icons.Filled.KeyboardArrowRight with AutoMirrored version
                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "View All",
                    tint = PrimaryGreen,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun AchievementCard(achievement: Achievement) {
    val cardBackground = MaterialTheme.colorScheme.surfaceVariant
    val textPrimary = MaterialTheme.colorScheme.onSurface
    val textSecondary = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardBackground),
        modifier = Modifier
            .width(150.dp)
            .height(120.dp)
            .padding(end = 12.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // Icon
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(achievement.iconColor.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    achievement.icon,
                    contentDescription = achievement.title,
                    tint = achievement.iconColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = achievement.title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = textPrimary,
                lineHeight = 16.sp
            )
            Text(
                text = achievement.description,
                style = MaterialTheme.typography.labelSmall,
                color = textSecondary
            )
        }
    }
}

@Composable
fun MatchRow(match: MatchResult) {
    val textPrimary = MaterialTheme.colorScheme.onBackground
    val textSecondary = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)

    val (statusColor, statusText) = when (match.status) {
        "W" -> PrimaryGreen to "W"
        "L" -> RedLoss to "L"
        "D" -> GrayDraw to "D"
        else -> Color.Black to "?"
    }

    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Status indicator
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(statusColor),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = statusText,
                    color = Color.White, // Always white text on W/L/D boxes
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp
                )
            }

            Spacer(Modifier.width(16.dp))

            // Match Details
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = match.title,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = textPrimary
                )
                Text(
                    text = match.date,
                    style = MaterialTheme.typography.bodySmall,
                    color = textSecondary
                )
            }

            // Score
            Text(
                text = match.score,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = textPrimary
            )
        }
        // FIX: Replace deprecated Divider with HorizontalDivider
        HorizontalDivider(
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 4.dp),
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
        )
    }
}

@Composable
fun FooterDetailRow(icon: ImageVector, title: String, value: String) {
    val textPrimary = MaterialTheme.colorScheme.onBackground
    val textSecondary = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            icon,
            contentDescription = title,
            tint = PrimaryGreen,
            modifier = Modifier.size(24.dp)
        )
        Spacer(Modifier.width(16.dp))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                color = textSecondary
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                color = textPrimary
            )
        }
    }
}

// --- 3. Main Screen Composable ---

@Composable
fun ProfileScreen(
    navController: NavHostController,
    darkTheme: Boolean,
    onThemeToggle: () -> Unit,
    user: UserProfile = mockUserProfile,
    achievements: List<Achievement> = mockAchievements,
    matches: List<MatchResult> = mockMatches
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val authRepo = remember { tn.esprit.dam.data.AuthRepository(context.applicationContext as android.app.Application) }
    val coroutineScope = androidx.compose.runtime.rememberCoroutineScope()
    
    var userRole by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<String?>(null) }
    var isLoading by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(true) }
    
    // Fetch user role
    androidx.compose.runtime.LaunchedEffect(Unit) {
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            try {
                // Get actual user role from AuthRepository
                val currentUser = authRepo.getUser()
                userRole = currentUser?.role
                android.util.Log.d("ProfileScreen", "Loaded user role: $userRole")
            } catch (e: Exception) {
                android.util.Log.e("ProfileScreen", "Error loading user role", e)
            }
            isLoading = false
        }
    }
    
    if (isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
    } else if (userRole == "OWNER") {
        // Show OWNER profile design
        OwnerProfileContent(navController)
    } else if (userRole == "ARBITRE") {
        // Show REFEREE profile design
        RefereeProfileContent(navController)
    } else if (userRole == "COACH") {
        // Show COACH profile design
        CoachProfileContent(navController)
    } else {
        // Show regular player profile design
        PlayerProfileContent(navController, darkTheme, onThemeToggle, user, achievements, matches)
    }
}

// COACH Profile Design (Orange Gradient)
@Composable
fun CoachProfileContent(navController: NavHostController) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val authRepo = androidx.compose.runtime.remember { tn.esprit.dam.data.AuthRepository(context.applicationContext as android.app.Application) }
    
    // Dynamic data state
    var currentUser by remember { mutableStateOf<tn.esprit.dam.models.User?>(null) }
    var teamsCount by remember { mutableIntStateOf(0) }
    var matchesCount by remember { mutableIntStateOf(0) }
    var playersCount by remember { mutableIntStateOf(0) }
    var winRate by remember { mutableStateOf("0%") }
    var isLoading by remember { mutableStateOf(true) }
    
    // Fetch dynamic data
    LaunchedEffect(Unit) {
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            try {
                // Get current user
                currentUser = authRepo.getUser()
                val userId = currentUser?._id ?: return@withContext
                
                // Call StaffApiService.getCoachStats
                val retrofit = tn.esprit.dam.data.RetrofitClient.getRetrofit(context)
                val staffApi = retrofit.create(tn.esprit.dam.api.StaffApiService::class.java)
                
                try {
                    val statsResponse = staffApi.getCoachStats(userId)
                    if (statsResponse.isSuccessful) {
                        val stats = statsResponse.body()
                        if (stats != null) {
                            teamsCount = stats.teams
                            matchesCount = stats.matches
                            playersCount = stats.players
                            winRate = stats.winRate
                        }
                    } else {
                        android.util.Log.e("CoachProfile", "Error fetching stats: ${statsResponse.code()}")
                    }
                } catch (e: Exception) {
                    android.util.Log.e("CoachProfile", "Error calling getCoachStats", e)
                }
                
                isLoading = false
            } catch (e: Exception) {
                android.util.Log.e("CoachProfile", "Error fetching data", e)
                isLoading = false
            }
        }
    }
    
    val userName = "${currentUser?.prenom ?: ""} ${currentUser?.nom ?: ""}".trim().ifEmpty { "Coach" }
    var avatarUrl by remember { mutableStateOf(currentUser?.avatar) }
    val level = "Level 18 • Head Coach"

    val Orange1 = Color(0xFFFFAB40) // Light Orange
    val Orange2 = Color(0xFFFF5252) // Red/Orange
    val LimeGreen = tn.esprit.dam.ui.theme.LimeGreen
    val Cyan = tn.esprit.dam.ui.theme.Cyan
    
    val BackgroundColor = Color(0xFF0A0E27)
    
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundColor)
                .verticalScroll(rememberScrollState())
        ) {
            // Orange Gradient Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp)
            ) {
                // Background Gradient
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(bottomStart = 40.dp, bottomEnd = 40.dp))
                        .background(
                            androidx.compose.ui.graphics.Brush.verticalGradient(
                                colors = listOf(Orange1, Orange2)
                            )
                        )
                )

                // Background Pattern (Circles)
                androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
                   drawCircle(
                       color = Color.White.copy(alpha = 0.05f),
                       radius = 300f,
                       center = androidx.compose.ui.geometry.Offset(size.width * 0.8f, size.height * 0.2f)
                   )
                   drawCircle(
                       color = Color.White.copy(alpha = 0.05f),
                       radius = 200f,
                       center = androidx.compose.ui.geometry.Offset(size.width * 0.1f, size.height * 0.6f)
                   )
                }

                // Content
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 40.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Header Bar
                    Row(
                       modifier = Modifier
                           .fillMaxWidth()
                           .padding(horizontal = 20.dp),
                       horizontalArrangement = Arrangement.End
                    ) {
                         // Settings Button
                         Box(
                             modifier = Modifier
                                 .size(40.dp)
                                 .clip(CircleShape)
                                 .background(Color.White.copy(alpha = 0.2f))
                                 .clickable { navController.navigate("profile_settings") },
                             contentAlignment = Alignment.Center
                         ) {
                             Icon(
                                 imageVector = Icons.Filled.Settings,
                                 contentDescription = "Settings",
                                 tint = Color.White
                             )
                         }
                    }
                    
                    Spacer(modifier = Modifier.height(10.dp))
                    
                    // Avatar with Glow
                     Box(
                         contentAlignment = Alignment.Center
                     ) {
                         // Glow
                         Box(
                             modifier = Modifier
                                 .size(110.dp)
                                 .clip(CircleShape)
                                 .background(Color.White.copy(alpha = 0.3f))
                         )
                         Box(
                             modifier = Modifier
                                 .size(100.dp)
                                 .clip(CircleShape)
                                 .background(Color.White)
                                 .border(3.dp, Color.White, CircleShape)
                         ) {
                            if (!avatarUrl.isNullOrEmpty()) {
                                 tn.esprit.dam.components.UserAvatar(
                                     avatarUrl = avatarUrl,
                                     userName = userName,
                                     size = 100.dp,
                                     showBorder = false
                                 )
                            } else {
                                Box(modifier = Modifier.fillMaxSize().background(Color.Gray), contentAlignment = Alignment.Center) {
                                    Text(
                                         text = userName.take(1).uppercase(),
                                         fontSize = 40.sp,
                                         fontWeight = FontWeight.Bold,
                                         color = Color.White
                                     )
                                }
                            }
                         }
                     }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Text(
                        text = userName,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    
                    Text(
                        text = "@${currentUser?.email?.substringBefore("@") ?: "coach"}",
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Level Badge
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color.Black.copy(alpha = 0.2f))
                            .padding(horizontal = 20.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = level,
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
            
            // Content Body (Overlapping)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp)
                    .offset(y = (-40).dp)
            ) {
                // Stats Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color(0xFF131728).copy(alpha = 0.95f))
                        .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(24.dp))
                        .padding(24.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            // Teams
                            Column(horizontalAlignment = Alignment.Start) {
                                Row(verticalAlignment = Alignment.Bottom) {
                                    Text(
                                        text = "$teamsCount",
                                        color = Color(0xFFB388FF),
                                        fontSize = 32.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "+1",
                                        color = LimeGreen,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(bottom = 6.dp)
                                    )
                                }
                                Text(
                                    text = "Teams",
                                    color = Color(0xFF8B92B0),
                                    fontSize = 14.sp
                                )
                            }
                            
                            // Win Rate
                            Column(horizontalAlignment = Alignment.End) {
                                Row(verticalAlignment = Alignment.Bottom) {
                                    Text(
                                        text = winRate,
                                        color = LimeGreen,
                                        fontSize = 32.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "+5%",
                                        color = LimeGreen,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(bottom = 6.dp)
                                    )
                                }
                                Text(
                                    text = "Win Rate",
                                    color = Color(0xFF8B92B0),
                                    fontSize = 14.sp
                                )
                            }
                        }
                        
                        Divider(color = Color.White.copy(alpha = 0.05f))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            // Matches
                            Column(horizontalAlignment = Alignment.Start) {
                                Row(verticalAlignment = Alignment.Bottom) {
                                    Text(
                                        text = "$matchesCount",
                                        color = Color(0xFF80D8FF),
                                        fontSize = 32.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "+8",
                                        color = LimeGreen,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(bottom = 6.dp)
                                    )
                                }
                                Text(
                                    text = "Matches",
                                    color = Color(0xFF8B92B0),
                                    fontSize = 14.sp
                                )
                            }
                            
                            // Players
                            Column(horizontalAlignment = Alignment.End) {
                                Row(verticalAlignment = Alignment.Bottom) {
                                    Text(
                                        text = "$playersCount",
                                        color = Color(0xFFFFCC80),
                                        fontSize = 32.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "+12",
                                        color = LimeGreen,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(bottom = 6.dp)
                                    )
                                }
                                Text(
                                    text = "Players",
                                    color = Color(0xFF8B92B0),
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(32.dp))
                
                // Performance Stats (Static)
                Text(
                    text = "Performance Stats",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFF131728))
                        .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(20.dp))
                        .padding(20.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                         // Reusing OwnerPerformanceBar as it matches the design request
                         OwnerPerformanceBar("Tactics", 0.88f, listOf(Color(0xFF69F0AE), Color(0xFF69F0AE)))
                         OwnerPerformanceBar("Leadership", 0.92f, listOf(Color(0xFFFF80AB), Color(0xFFFF80AB)))
                         OwnerPerformanceBar("Training", 0.85f, listOf(Color(0xFFFF9E80), Color(0xFFFF9E80)))
                         OwnerPerformanceBar("Motivation", 0.90f, listOf(Color(0xFF80D8FF), Color(0xFF80D8FF)))
                    }
                }
                
                Spacer(modifier = Modifier.height(32.dp))
                
                // Achievements (Static)
                Text(
                     text = "Achievements",
                     color = Color.White,
                     fontSize = 20.sp,
                     fontWeight = FontWeight.Black
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Box(
                        modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFF131728))
                        .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(20.dp))
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        AchievementItem(Icons.Default.EmojiEvents, "Coach of Year", Color(0xFFFF9E80))
                        AchievementItem(Icons.Default.MilitaryTech, "Tactician", Color(0xFFFFAB40))
                        AchievementItem(Icons.Default.Flare, "Mentor", Color(0xFFFF8A65))
                        AchievementItem(Icons.Default.Scoreboard, "Legend", Color.Gray)
                    }
                }
                
                Spacer(modifier = Modifier.height(100.dp)) // Bottom padding
            }
        }
    }
    
    // Bottom Navigation Bar
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.BottomCenter
    ) {
        HomeBottomNavigationBar(navController = navController)
    }
}

@Composable
fun RefereeProfileContent(navController: NavHostController) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val authRepo = androidx.compose.runtime.remember { tn.esprit.dam.data.AuthRepository(context.applicationContext as android.app.Application) }
    
    // Dynamic data state
    var currentUser by remember { mutableStateOf<tn.esprit.dam.models.User?>(null) }
    var matchesCount by remember { mutableIntStateOf(0) }
    var tournamentsCount by remember { mutableIntStateOf(0) }
    var cardsCount by remember { mutableIntStateOf(0) }
    var rating by remember { mutableDoubleStateOf(0.0) }
    var licenseYear by remember { mutableStateOf("2024") }
    var isLoading by remember { mutableStateOf(true) }
    
    // Fetch dynamic data
    LaunchedEffect(Unit) {
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            try {
                // Get current user
                currentUser = authRepo.getUser()
                val userId = currentUser?._id ?: return@withContext
                val token = authRepo.getToken() ?: return@withContext
                
                // Set License Date from CreatedAt
                currentUser?.createdAt?.let {
                    try {
                        // Assuming format contains YYYY (e.g., ISO string "2024-01-01T...")
                        if (it.length >= 4) {
                            licenseYear = it.substring(0, 4)
                        }
                    } catch (e: Exception) { }
                }

                // Call MatchApiService.getRefereeStats
                val retrofit = tn.esprit.dam.data.RetrofitClient.getRetrofit(context)
                val matchApi = retrofit.create(tn.esprit.dam.api.MatchApiService::class.java)
                
                try {
                    val statsResponse = matchApi.getRefereeStats(userId, "Bearer $token")
                    if (statsResponse.isSuccessful) {
                        val stats = statsResponse.body()
                        if (stats != null) {
                            matchesCount = stats.matches
                            tournamentsCount = stats.tournaments
                            cardsCount = stats.cards
                            rating = (currentUser?.rating?.toDouble() ?: 50.0) / 10 // backend returns 50-100, UI often usually 5.0 scale but image shows 4.7
                            // If backend rating is like 85, convert to 8.5 or map properly.
                            // Image shows "4.7 Rating". If our rating is 0-100 (e.g. 95), then 9.5? Or 4.7/5?
                            // Let's assume standard 5 star scale. user.rating is int (e.g. 50).
                            rating = (currentUser?.rating ?: 50) / 10.0 // 50 -> 5.0, 47 -> 4.7
                        }
                    }
                } catch (e: Exception) {
                    android.util.Log.e("RefereeProfile", "Error calling getRefereeStats", e)
                }
                
                isLoading = false
            } catch (e: Exception) {
                android.util.Log.e("RefereeProfile", "Error fetching data", e)
                isLoading = false
            }
        }
    }
    
    val userName = "${currentUser?.prenom ?: ""} ${currentUser?.nom ?: ""}".trim().ifEmpty { "Referee" }
    var avatarUrl by remember { mutableStateOf(currentUser?.avatar) }
    
    val Cyan = Color(0xFF00E5FF) // Main blue/cyan from image
    val DarkBlue = Color(0xFF2979FF) // Secondary gradient color
    val BackgroundColor = Color(0xFF0A0E27)
    val LimeGreen = Color(0xFFC0FF03) // Bright Lime Green
    
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundColor)
                .verticalScroll(rememberScrollState())
        ) {
            // Cyan Gradient Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp)
                    .background(
                        androidx.compose.ui.graphics.Brush.verticalGradient(
                            colors = listOf(Cyan, DarkBlue),
                            startY = 0f,
                            endY = 900f
                        )
                    )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                        .padding(top = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Settings Icon
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Settings,
                            contentDescription = "Settings",
                            tint = Color.White,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.2f))
                                .clickable { navController.navigate("ProfileScreenSettings") }
                                .padding(8.dp)
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Avatar Ring
                    Box(
                         modifier = Modifier
                             .size(130.dp)
                             .clip(CircleShape)
                             .background(Color.White.copy(alpha = 0.3f)), // Outer glow
                         contentAlignment = Alignment.Center
                    ) {
                        tn.esprit.dam.components.UserAvatar(
                            avatarUrl = avatarUrl,
                            userName = userName,
                            size = 120.dp,
                            showBorder = true // Usually adds white border
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Text(
                        text = userName,
                        color = Color.White,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black
                    )
                    
                    Text(
                        text = "@${currentUser?.email?.split("@")?.firstOrNull() ?: "referee"}",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 14.sp
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color(0xFF3B82F6)) // Darker blue pill
                            .padding(horizontal = 24.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "Level ${(currentUser?.rating ?: 50) / 5} • Elite Referee", // Fake level calc
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            
            // Stats Grid (Matches, Tournaments, Rating, Cards)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = (-50).dp) // Overlap header
                    .padding(horizontal = 24.dp)
            ) {
                // Main Stats Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color(0xFF1A1F3A)) // Dark card bg
                        .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(24.dp))
                        .padding(24.dp)
                ) {
                    Column {
                        // Top Row: Matches & Tournaments
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            // Matches
                            Column {
                                Row(verticalAlignment = Alignment.Bottom) {
                                    Text(
                                        text = "$matchesCount",
                                        color = Cyan,
                                        fontSize = 32.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "+15", // Static growth indicator
                                        color = LimeGreen,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(bottom = 6.dp)
                                    )
                                }
                                Text(
                                    text = "Matches",
                                    color = Color(0xFF8B92B0), // Greyish text
                                    fontSize = 14.sp
                                )
                            }
                            
                            // Tournaments
                            Column(horizontalAlignment = Alignment.End) {
                                Row(verticalAlignment = Alignment.Bottom) {
                                    Text(
                                        text = "$tournamentsCount",
                                        color = PurpleAccent,
                                        fontSize = 32.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "+2",
                                        color = LimeGreen,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(bottom = 6.dp)
                                    )
                                }
                                Text(
                                    text = "Tournaments",
                                    color = Color(0xFF8B92B0),
                                    fontSize = 14.sp
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(24.dp))
                        
                        // Bottom Row: Rating & Cards
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            // Rating
                            Column {
                                Row(verticalAlignment = Alignment.Bottom) {
                                    Text(
                                        text = String.format("%.1f", rating),
                                        color = LimeGreen,
                                        fontSize = 32.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "+0.2",
                                        color = LimeGreen,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(bottom = 6.dp)
                                    )
                                }
                                Text(
                                    text = "Rating",
                                    color = Color(0xFF8B92B0),
                                    fontSize = 14.sp
                                )
                            }
                            
                            // Cards
                            Column(horizontalAlignment = Alignment.End) {
                                Row(verticalAlignment = Alignment.Bottom) {
                                    Text(
                                        text = "$cardsCount",
                                        color = OrangeAccent,
                                        fontSize = 32.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "+8",
                                        color = LimeGreen,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(bottom = 6.dp)
                                    )
                                }
                                Text(
                                    text = "Cards",
                                    color = Color(0xFF8B92B0),
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(32.dp))
                
                // Performance Stats (Static)
                Text(
                    text = "Performance Stats",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Using existing bar (or creating slightly different one if needed, looks same as Owner)
                 Box(
                        modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFF131728))
                        .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(20.dp))
                        .padding(20.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                         OwnerPerformanceBar("Decision Making", 0.95f, listOf(Cyan, Cyan))
                         OwnerPerformanceBar("Fair Play", 0.98f, listOf(Color(0xFFF472B6), Color(0xFFF472B6))) // Pinkish
                         OwnerPerformanceBar("Control", 0.89f, listOf(Color(0xFFFF9800), Color(0xFFFF9800))) // OrangeAccent might not be visible, use hex
                         OwnerPerformanceBar("Consistency", 0.92f, listOf(Cyan, Cyan))
                    }
                }
                
                Spacer(modifier = Modifier.height(32.dp))
                
                // Achievements (Static)
                Text(
                     text = "Achievements",
                     color = Color.White,
                     fontSize = 20.sp,
                     fontWeight = FontWeight.Black
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Box(
                        modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFF131728))
                        .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(20.dp))
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        AchievementItem(Icons.Filled.Flag, "Fair Play", Cyan)
                        AchievementItem(Icons.Filled.MilitaryTech, "Elite Referee", Cyan)
                        AchievementItem(Icons.Filled.EmojiEvents, "Finals Official", Cyan)
                        AchievementItem(Icons.Filled.Flare, "Legend", Cyan)
                    }
                }
                
                Spacer(modifier = Modifier.height(32.dp))
                
                // Licensed Since (Dynamic)
                Box(
                     modifier = Modifier
                         .fillMaxWidth()
                         .clip(RoundedCornerShape(16.dp))
                         .background(Color(0xFF131728))
                         .padding(horizontal = 20.dp, vertical = 16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                         Icon(
                             imageVector = Icons.Filled.CalendarMonth,
                             contentDescription = null,
                             tint = PurpleAccent
                         )
                         Spacer(modifier = Modifier.width(16.dp))
                         Text(
                             text = "Licensed Since $licenseYear",
                             color = Color.White,
                             fontSize = 16.sp,
                             fontWeight = FontWeight.Bold
                         )
                    }
                }
                
                Spacer(modifier = Modifier.height(100.dp)) // Bottom padding
            }
        }
    }
}

@Composable
fun AchievementItem(icon: ImageVector, label: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(
                    androidx.compose.ui.graphics.Brush.linearGradient(
                         colors = listOf(color, color.copy(alpha=0.6f))
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(28.dp)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = label,
            color = Color.White,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 12.sp,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}

// OWNER Profile Design (Purple Gradient)
@Composable
fun OwnerProfileContent(navController: NavHostController) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val authRepo = androidx.compose.runtime.remember { tn.esprit.dam.data.AuthRepository(context.applicationContext as android.app.Application) }
    
    // Dynamic data state
    var currentUser by remember { mutableStateOf<tn.esprit.dam.models.User?>(null) }
    var trophiesCount by remember { mutableIntStateOf(0) }
    var playersCount by remember { mutableIntStateOf(0) }
    var teamsCount by remember { mutableIntStateOf(0) }
    var stadiumsCount by remember { mutableIntStateOf(0) }
    var staffCount by remember { mutableIntStateOf(0) }
    var isLoading by remember { mutableStateOf(true) }
    
    // Fetch dynamic data
    LaunchedEffect(Unit) {
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            try {
                // Get current user
                currentUser = authRepo.getUser()
                val userId = currentUser?._id ?: return@withContext
                val token = authRepo.getToken() ?: return@withContext
                
                // Fetch all equipes for this academy
                val retrofit = tn.esprit.dam.data.RetrofitClient.getRetrofit(context)
                val equipeApi = retrofit.create(tn.esprit.dam.api.equipe.EquipeApiService::class.java)
                val equipesResponse = equipeApi.getAllEquipesByAcademy(userId, "Bearer $token")
                
                if (equipesResponse.isSuccessful) {
                    val equipes = equipesResponse.body() ?: emptyList()
                    teamsCount = equipes.size
                    var totalTrophies = 0
                    var totalPlayers = 0
                    for (equipe in equipes) {
                        totalTrophies += equipe.stats?.trophies_won ?: 0
                        totalPlayers += equipe.members?.size ?: 0
                    }
                    trophiesCount = totalTrophies
                    playersCount = totalPlayers
                }
                
                // Fetch stadiums
                val terrainApi = retrofit.create(tn.esprit.dam.api.TerrainApiService::class.java)
                val terrainsResponse = terrainApi.getTerrainsByAcademieId(userId, "Bearer $token")
                
                if (terrainsResponse.isSuccessful) {
                    stadiumsCount = terrainsResponse.body()?.size ?: 0
                }
                
                // Fetch staff count (arbitres + coaches)
                try {
                    val staffApi = retrofit.create(tn.esprit.dam.api.StaffApiService::class.java)
                    val arbitresCount = try { staffApi.getArbitres(userId).size } catch (e: Exception) { 0 }
                    val coachesCount = try { staffApi.getCoachs(userId).size } catch (e: Exception) { 0 }
                    staffCount = arbitresCount + coachesCount
                } catch (e: Exception) {
                    android.util.Log.e("OwnerProfile", "Error fetching staff", e)
                }
                
                isLoading = false
            } catch (e: Exception) {
                android.util.Log.e("OwnerProfile", "Error fetching data", e)
                isLoading = false
            }
        }
    }
    
    val userName = "${currentUser?.prenom ?: ""} ${currentUser?.nom ?: ""}".trim().ifEmpty { "Academy Owner" }
    var avatarUrl by remember { mutableStateOf(currentUser?.avatar) }
    val academyName = "Football Academy"
    
    val Purple = Color(0xFFB794F6)
    val Pink = Color(0xFFEC4899)
    val LimeGreen = tn.esprit.dam.ui.theme.LimeGreen
    val Cyan = tn.esprit.dam.ui.theme.Cyan
    
    val BackgroundColor = Color(0xFF0A0E27)
    
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundColor)
                .verticalScroll(rememberScrollState())
        ) {
            // Purple Gradient Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(320.dp)
                    .background(
                        androidx.compose.ui.graphics.Brush.verticalGradient(
                            colors = listOf(Purple, Pink),
                            startY = 0f,
                            endY = 800f
                        )
                    )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                        .padding(top = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Settings Icon
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Settings,
                            contentDescription = "Settings",
                            tint = Color.White,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.2f))
                                .clickable { navController.navigate("ProfileScreenSettings") }
                                .padding(8.dp)
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    // Avatar
                    tn.esprit.dam.components.UserAvatar(
                        avatarUrl = avatarUrl,
                        userName = userName,
                        size = 120.dp,
                        showBorder = true
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Text(
                        text = userName,
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black
                    )
                    
                    Text(
                        text = "@madridacademy",
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 14.sp
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color.White.copy(alpha = 0.25f))
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "Academy Owner",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            
            // Content with Stats Cards
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = (-40).dp)
                    .padding(horizontal = 24.dp)
            ) {
                // Stats Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFF1A1F3A))
                        .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(20.dp))
                        .padding(20.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            // Trophies
                            Column {
                                Row(verticalAlignment = Alignment.Bottom) {
                                    Text(
                                        text = "$trophiesCount",
                                        color = Color(0xFFFFD700),
                                        fontSize = 28.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                }
                                Text(
                                    text = "Trophies",
                                    color = Color.White.copy(alpha = 0.6f),
                                    fontSize = 12.sp
                                )
                            }
                            
                            // Players
                            Column(horizontalAlignment = Alignment.End) {
                                Row(verticalAlignment = Alignment.Bottom) {
                                    Text(
                                        text = "$playersCount",
                                        color = Cyan,
                                        fontSize = 28.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                }
                                Text(
                                    text = "Players",
                                    color = Color.White.copy(alpha = 0.6f),
                                    fontSize = 12.sp
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(20.dp))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            // Teams
                            Column {
                                Text(
                                    text = "$teamsCount",
                                    color = Color.White,
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.Black
                                )
                                Text(
                                    text = "Teams",
                                    color = Color.White.copy(alpha = 0.6f),
                                    fontSize = 12.sp
                                )
                            }
                            
                            // Stadiums
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "$stadiumsCount",
                                    color = Color.White,
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.Black
                                )
                                Text(
                                    text = "Stadiums",
                                    color = Color.White.copy(alpha = 0.6f),
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Performance Stats
                Text(
                    text = "Performance Stats",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                OwnerPerformanceBar(
                    label = "Win Rate",
                    percentage = 0.78f,
                    colors = listOf(LimeGreen, Cyan)
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                OwnerPerformanceBar(
                    label = "Academy Rating",
                    percentage = 0.85f,
                    colors = listOf(Pink, Purple)
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                OwnerPerformanceBar(
                    label = "Player Development",
                    percentage = 0.82f,
                    colors = listOf(Color(0xFFFFA500), Color(0xFFFFD700))
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                OwnerPerformanceBar(
                    label = "Management",
                    percentage = 0.88f,
                    colors = listOf(Cyan, Color(0xFF00D9FF))
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Achievements
                Text(
                    text = "Achievements",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OwnerAchievementBadge(
                        icon = Icons.Default.EmojiEvents,
                        label = "Championship",
                        modifier = Modifier.weight(1f),
                        color = Purple
                    )
                    OwnerAchievementBadge(
                        icon = Icons.Default.Star,
                        label = "Best Academy",
                        modifier = Modifier.weight(1f),
                        color = Pink
                    )
                    OwnerAchievementBadge(
                        icon = Icons.Default.EmojiEvents,
                        label = "Top League",
                        modifier = Modifier.weight(1f),
                        color = Purple
                    )
                    OwnerAchievementBadge(
                        icon = Icons.Default.Star,
                        label = "Elite",
                        modifier = Modifier.weight(1f),
                        color = Pink
                    )
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Academy Info
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.Black.copy(alpha = 0.3f))
                        .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OwnerInfoRow(icon = Icons.Default.Email, text = currentUser?.email ?: "No email", color = LimeGreen)
                    OwnerInfoRow(icon = Icons.Default.People, text = "$staffCount Staff Members", color = Cyan)
                    
                    val memberSince = currentUser?.createdAt?.let { dateStr ->
                        try {
                            val year = dateStr.substring(0, 4)
                            "Member since $year"
                        } catch (e: Exception) {
                            "Member since 2024"
                        }
                    } ?: "Member since 2024"
                    OwnerInfoRow(icon = Icons.Default.CalendarMonth, text = memberSince, color = Purple)
                }
                
                Spacer(modifier = Modifier.height(100.dp))
            }
        }
        
        Box(modifier = Modifier.align(Alignment.BottomCenter)) {
            HomeBottomNavigationBar(navController = navController)
        }
    }
}

// Player Profile Design (Original)
@Composable
fun PlayerProfileContent(
    navController: NavHostController,
    darkTheme: Boolean,
    onThemeToggle: () -> Unit,
    user: UserProfile,
    achievements: List<Achievement>,
    matches: List<MatchResult>
) {
    val onSettingsClick: () -> Unit = {
        navController.navigate("ProfileScreenSettings")
    }

    Scaffold(
        bottomBar = { HomeBottomNavigationBar(navController = navController) },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp)
                    .padding(top = 16.dp, bottom = 8.dp)
            ) {
                Text(
                    text = "Profile",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.align(Alignment.CenterStart)
                )

                IconButton(
                    onClick = onSettingsClick,
                    modifier = Modifier.align(Alignment.CenterEnd)
                ) {
                    Icon(
                        Icons.Filled.Settings,
                        contentDescription = "Settings",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
            }

            MainProfileCard(user = user)
            Spacer(Modifier.height(16.dp))
            QuickStatsGrid(user = user)
            Spacer(Modifier.height(8.dp))
            SectionHeader(title = "Achievements")
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(achievements) { achievement ->
                    AchievementCard(achievement = achievement)
                }
            }

            Spacer(Modifier.height(8.dp))
            SectionHeader(title = "Recent Matches")
            matches.forEach { match ->
                MatchRow(match = match)
            }

            Spacer(Modifier.height(16.dp))
            FooterDetailRow(
                icon = Icons.Filled.LocationOn,
                title = "Favorite Stadium",
                value = user.favoriteStadium
            )
            FooterDetailRow(
                icon = Icons.Filled.CalendarMonth,
                title = "Member Since",
                value = user.memberSince
            )

            Spacer(Modifier.height(32.dp))
        }
    }
}

// Helper Composables for Owner Profile
@Composable
fun OwnerPerformanceBar(
    label: String,
    percentage: Float,
    colors: List<Color>
) {
    val animatedProgress by androidx.compose.animation.core.animateFloatAsState(
        targetValue = percentage,
        animationSpec = androidx.compose.animation.core.tween(1000)
    )
    
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = "${(percentage * 100).toInt()}%",
                color = tn.esprit.dam.ui.theme.LimeGreen,
                fontSize = 16.sp,
                fontWeight = FontWeight.Black
            )
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color.White.copy(alpha = 0.1f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedProgress)
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(androidx.compose.ui.graphics.Brush.horizontalGradient(colors))
            )
        }
    }
}

@Composable
fun OwnerAchievementBadge(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(color.copy(alpha = 0.3f))
                .border(1.dp, color.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = color,
                modifier = Modifier.size(32.dp)
            )
        }
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.7f),
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun OwnerInfoRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    color: Color
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = text,
            color = Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

// --- 4. Preview (Optional, for development environment) ---

@Preview(showBackground = true)
@Composable
fun PreviewProfileScreen() {
    MaterialTheme {
        ProfileScreen(
            navController = rememberNavController(),
            darkTheme = false,
            onThemeToggle = {}
        )
    }
}