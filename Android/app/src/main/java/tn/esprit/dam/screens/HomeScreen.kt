package tn.esprit.dam.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.*
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import tn.esprit.dam.R
import tn.esprit.dam.components.HomeBottomNavigationBar
import tn.esprit.dam.ui.theme.*
import java.util.*

// Using exact CSS colors from Soccer App Design Guide via theme
private val BackgroundColor = Color(0xFF0A0E27)
private val BackgroundGradientEnd = Color(0xFF1A1F3A)

// Helper function to get event images in rotation
private fun getEventImage(index: Int): Int {
    val eventImages = listOf(
        R.drawable.event_stadium_night,
        R.drawable.event_action_shot,
        R.drawable.event_crowd_atmosphere,
        R.drawable.event_goal_celebration,
        R.drawable.event_stadium_sunset,
        R.drawable.event_penalty_kick,
        R.drawable.event_trophy_winner,
        R.drawable.event_player_skill,
        R.drawable.event_stadium_aerial,
        R.drawable.event_corner_kick
    )
    return eventImages[index % eventImages.size]
}

@Composable
fun HomeScreen(navController: NavHostController) {
    Box(modifier = Modifier.fillMaxSize()) {
        // Background gradient - exact from CSS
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
        
        // Floating animated background blobs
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
        
        Scaffold(
            containerColor = Color.Transparent,
            bottomBar = { HomeBottomNavigationBar(navController = navController) },
            modifier = Modifier.fillMaxSize()
        ) { paddingValues ->
            HomeContent(
                paddingValues = paddingValues,
                navController = navController
            )
        }
    }
}

@Composable
fun HomeContent(
    paddingValues: PaddingValues = PaddingValues(0.dp),
    navController: NavHostController? = null
) {
    val context = LocalContext.current
    var userName by remember { mutableStateOf("John Doe") }
    var userRole by remember { mutableStateOf("OWNER") } // Default to OWNER
    var userId by remember { mutableStateOf("") }
    var userNom by remember { mutableStateOf("") }
    var userPrenom by remember { mutableStateOf("") }
    var coupes by remember { mutableStateOf<List<tn.esprit.dam.api.CoupeDto>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var activeEvents by remember { mutableStateOf(0) }
    var playersCount by remember { mutableStateOf(0) }
    var staffCount by remember { mutableStateOf(0) }
    var risingStars by remember { mutableStateOf<List<tn.esprit.dam.api.equipe.MembreDto>>(emptyList()) }
    
    LaunchedEffect(Unit) {
        try {
            val app = context.applicationContext as android.app.Application
            val repo = tn.esprit.dam.data.AuthRepository(app)
            val user = withContext(Dispatchers.IO) { repo.getUser() }
            userName = if (user != null) {
                listOfNotNull(user.prenom, user.nom).joinToString(" ").ifBlank { "John Doe" }
            } else {
                "John Doe"
            }
            // Store user details for navigation
            userId = user?._id ?: ""
            userNom = user?.nom ?: ""
            userPrenom = user?.prenom ?: ""
            // Get user role
            userRole = user?.role ?: "OWNER"
            
            val currentUserId = user?._id ?: ""
            val jwt = withContext(Dispatchers.IO) { repo.getToken() }
            val tournamentApi = tn.esprit.dam.data.RetrofitClient.getRetrofit(context).create(tn.esprit.dam.api.TournamentApiService::class.java)
            val equipeApi = tn.esprit.dam.data.RetrofitClient.getRetrofit(context).create(tn.esprit.dam.api.equipe.EquipeApiService::class.java)
            val staffApi = tn.esprit.dam.data.RetrofitClient.getRetrofit(context).create(tn.esprit.dam.api.StaffApiService::class.java)
            
            // Fetch coupes from backend
            val coupesResponse = tournamentApi.getCoupesWithAuth("Bearer $jwt")
            if (coupesResponse.isSuccessful) {
                coupes = coupesResponse.body() ?: emptyList()
                // Count only coupes organized by current user
                activeEvents = coupes.count { it.id_organisateur._id == currentUserId }
            }
            
            // Fetch players count from all equipe categories for user's academy
            // Backend uses UPPERCASE categories: KIDS, YOUTH, JUNIOR, SENIOR
            val categories = listOf("KIDS", "YOUTH", "JUNIOR", "SENIOR")
            var totalPlayers = 0
            val allPlayers = mutableListOf<tn.esprit.dam.api.equipe.MembreDto>()
            categories.forEach { categorie ->
                try {
                    val membersResponse = equipeApi.getMembres(currentUserId, categorie, "Bearer $jwt")
                    if (membersResponse.isSuccessful) {
                        val members = membersResponse.body() ?: emptyList()
                        totalPlayers += members.size
                        allPlayers.addAll(members)
                        android.util.Log.d("HomeScreen", "Category $categorie: ${members.size} members")
                    } else {
                        android.util.Log.e("HomeScreen", "Failed for $categorie: ${membersResponse.code()}")
                    }
                } catch (e: Exception) {
                    android.util.Log.e("HomeScreen", "Error for $categorie", e)
                }
            }
            playersCount = totalPlayers
            // Select 3 random players for Rising Stars
            risingStars = allPlayers.shuffled().take(3)
            android.util.Log.d("HomeScreen", "Total players: $totalPlayers, Rising stars: ${risingStars.size}")
            
            // Fetch staff count (arbitres + coaches) for user's academy
            try {
                val arbitresResponse = staffApi.getArbitres(currentUserId)
                val coachsResponse = staffApi.getCoachs(currentUserId)
                val arbitresCount = arbitresResponse.size
                val coachsCount = coachsResponse.size
                staffCount = arbitresCount + coachsCount
                android.util.Log.d("HomeScreen", "Staff: $arbitresCount arbitres + $coachsCount coaches = $staffCount")
            } catch (e: Exception) {
                android.util.Log.e("HomeScreen", "Error fetching staff", e)
                staffCount = 0
            }
            
            isLoading = false
        } catch (_: Exception) {
            userName = "John Doe"
            isLoading = false
        }
    }
    
    if (isLoading) {
        Box(modifier = Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = LimeGreen)
        }
        return
    }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
    ) {
        Spacer(modifier = Modifier.height(56.dp))
        
        HeaderSection(userName = userName)
        
        Spacer(modifier = Modifier.height(32.dp))
        
        TodaysOverviewCard(
            activeEvents = activeEvents,
            playersCount = playersCount,
            staffCount = staffCount
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Text(
            text = "Quick Actions",
            color = Color.White,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        QuickActionsGrid(
            userRole = userRole, // Pass role to filter visible actions
            userId = userId,
            userNom = userNom,
            userPrenom = userPrenom,
            navController = navController,
            onCalendarClick = { navController?.navigate("CalendarScreen") },
            onStadiumsClick = { navController?.navigate("StadiumsListScreen") },
            onStaffClick = { navController?.navigate("MyStaffScreen") },
            onStatsClick = { navController?.navigate("AssignPlayerScreen") }
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Featured Event - first coupe from backend
        val featuredCoupe = coupes.firstOrNull()
        if (featuredCoupe != null) {
            FeaturedEventCard(
                eventTitle = featuredCoupe.tournamentName,
                eventImage = getEventImage(0),
                isHot = featuredCoupe.participants.size > (featuredCoupe.maxParticipants * 0.7),
                time = featuredCoupe.time,
                teams = "${featuredCoupe.participants.size}/${featuredCoupe.maxParticipants}",
                onClick = { navController?.navigate("EventDetailScreen/${featuredCoupe._id}") }
            )
        }
        
        Spacer(modifier = Modifier.height(28.dp))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Upcoming Tournaments",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { navController?.navigate("EventsScreen") }
            ) {
                Text(
                    text = "See all",
                    color = LimeAccent,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = LimeAccent,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Second tournament from backend
        val secondCoupe = coupes.getOrNull(1)
        if (secondCoupe != null) {
            UpcomingTournamentCard(
                tournamentName = secondCoupe.tournamentName,
                location = secondCoupe.stadium,
                time = secondCoupe.time,
                participants = "${secondCoupe.participants.size}/${secondCoupe.maxParticipants}",
                date = secondCoupe.date.take(10),
                image = getEventImage(1)
            )
        }
        
        Spacer(modifier = Modifier.height(28.dp))
        
        // Rising Stars - Only visible for OWNER role
        if (userRole == "OWNER") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Rising Stars",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "⭐", fontSize = 20.sp)
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            RisingStarsSection(players = risingStars)
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun HeaderSection(userName: String) {
    val greeting = getGreeting()
    
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Column {
            Text(
                text = "$greeting 👋",
                color = Color(0xFF8B92B0),
                fontSize = 14.sp,
                fontWeight = FontWeight.Normal
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = userName,
                color = Color.White,
                fontSize = 30.sp,
                fontWeight = FontWeight.Black
            )
        }
        
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            // Glass effect buttons - exact CSS: rgba(255,255,255,0.05) + blur(10px)
            IconButton(
                onClick = { /* Messages */ },
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White.copy(alpha = 0.05f))
                    .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
            ) {
                Icon(
                    imageVector = Icons.Default.MailOutline,
                    contentDescription = "Messages",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
            
            IconButton(
                onClick = { /* Notifications */ },
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White.copy(alpha = 0.05f))
                    .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
            ) {
                Icon(
                    imageVector = Icons.Default.Notifications,
                    contentDescription = "Notifications",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
fun TodaysOverviewCard(
    activeEvents: Int,
    playersCount: Int,
    staffCount: Int
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
    ) {
        // Outer glow - CSS: box-shadow: 0 0 30px rgba(163,255,18,0.3)
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(y = 2.dp)
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            LimeAccent.copy(alpha = 0.2f),
                            CyanAccent.copy(alpha = 0.2f)
                        )
                    ),
                    RoundedCornerShape(24.dp)
                )
                .blur(24.dp)
        )
        
        // Glass-dark effect - CSS: rgba(0,0,0,0.3) + backdrop-filter: blur(10px)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.Black.copy(alpha = 0.3f), RoundedCornerShape(24.dp))
                .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(24.dp))
                .padding(24.dp)
        ) {
            // Floating glow orb
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 20.dp, y = (-20).dp)
                    .size(128.dp)
                    .background(LimeAccent.copy(alpha = 0.1f), CircleShape)
                    .blur(40.dp)
            )
            
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Today's Overview",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    
                    // Fire icon with gradient and shadow-neon
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .shadow(
                                elevation = 0.dp,
                                shape = RoundedCornerShape(16.dp),
                                ambientColor = LimeAccent.copy(alpha = 0.3f),
                                spotColor = LimeAccent.copy(alpha = 0.3f)
                            )
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(LimeAccent, CyanAccent)
                                ),
                                RoundedCornerShape(16.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Whatshot,
                            contentDescription = null,
                            tint = BackgroundColor,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    OverviewStat(activeEvents.toString(), "Active Events", LimeAccent)
                    OverviewStat(playersCount.toString(), "Players Count", CyanAccent)
                    OverviewStat(staffCount.toString(), "Staff Count", Purple)
                }
            }
        }
    }
}

@Composable
fun OverviewStat(number: String, label: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = number,
            color = color,
            fontSize = 48.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = (-1).sp
        )
        Text(
            text = label,
            color = Color(0xFF8B92B0),
            fontSize = 12.sp
        )
    }
}

@Composable
fun QuickActionsGrid(
    userRole: String = "OWNER",
    userId: String = "",
    userNom: String = "",
    userPrenom: String = "",
    navController: NavHostController? = null,
    onCalendarClick: () -> Unit,
    onStadiumsClick: () -> Unit,
    onStaffClick: () -> Unit,
    onStatsClick: () -> Unit
) {
    // Define role-specific actions
    val isOwner = userRole == "OWNER"
    val isCoach = userRole == "COACH"
    val isArbitre = userRole == "ARBITRE"
    
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(when {
                isOwner -> 360.dp  // 4 cards (2x2)
                isCoach -> 360.dp  // 3 cards (2+1 row) - needs same height as owner
                else -> 180.dp     // 2 cards (ARBITRE)
            }),
        userScrollEnabled = false
    ) {
        // Calendar - shown for all roles
        item { QuickActionCard("Calendar", Icons.Default.DateRange, Color(0xFF3B82F6), onCalendarClick) }
        
        when {
            isOwner -> {
                // OWNER: Stadiums, Staff, Stats
                item { QuickActionCard("Stadiums", Icons.Default.Stadium, Color(0xFFEF4444), onStadiumsClick) }
                item { QuickActionCard("Staff", Icons.Default.Group, Color(0xFF9C27FF), onStaffClick) }
                item { QuickActionCard("Stats", Icons.Default.TrendingUp, LimeAccent, onStatsClick) }
            }
            isCoach -> {
                // COACH: Game Plan, Player Injuries
                item { 
                    QuickActionCard(
                        "Game Plan", 
                        Icons.Default.MenuBook, 
                        Color(0xFF10B981), 
                        onClick = { 
                            // Navigate to new GamePlanScreen
                            navController?.navigate("GamePlanScreen/$userId") 
                        }
                    ) 
                }
                item { QuickActionCard("Player Injuries", Icons.Default.HealthAndSafety, Color(0xFFEF4444), onClick = { /* TODO: Navigate to Injuries */ }) }
            }
            isArbitre -> {
                // ARBITRE: My Matches
                item { QuickActionCard("My Matches", Icons.Default.TrendingUp, LimeAccent, onStatsClick) }
            }
        }
    }
}

@Composable
fun QuickActionCard(
    title: String,
    icon: ImageVector,
    iconColor: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(170.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(Color.Black.copy(alpha = 0.3f))
            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .padding(20.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .shadow(
                        elevation = 0.dp,
                        shape = RoundedCornerShape(16.dp),
                        ambientColor = iconColor.copy(alpha = 0.3f),
                        spotColor = iconColor.copy(alpha = 0.3f)
                    )
                    .background(iconColor, RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
            
            Text(
                text = title,
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun FeaturedEventCard(
    eventTitle: String,
    eventImage: Int,
    isHot: Boolean,
    time: String,
    teams: String,
    onClick: () -> Unit = {}
) {
    Box(modifier = Modifier.fillMaxWidth().height(192.dp).clip(RoundedCornerShape(24.dp))) {
        // Background glow
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(y = 2.dp)
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xFFFF6B00).copy(alpha = 0.2f), Color(0xFFFF3B30).copy(alpha = 0.2f))
                    ),
                    RoundedCornerShape(24.dp)
                )
                .blur(24.dp)
        )
        
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable { onClick() }
                .background(Color.Black.copy(alpha = 0.3f), RoundedCornerShape(24.dp))
                .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(24.dp))
        ) {
            Image(
                painter = painterResource(id = eventImage),
                contentDescription = eventTitle,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Transparent, BackgroundColor.copy(alpha = 0.9f))
                        )
                    )
            )
            
            if (isHot) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(16.dp)
                        .shadow(
                            elevation = 0.dp,
                            shape = RoundedCornerShape(20.dp),
                            ambientColor = Color(0xFFFF6B00).copy(alpha = 0.3f),
                            spotColor = Color(0xFFFF3B30).copy(alpha = 0.3f)
                        )
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(Color(0xFFFF6B00), Color(0xFFFF3B30))
                            ),
                            RoundedCornerShape(20.dp)
                        )
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Whatshot,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "HOT", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp)
            ) {
                Text(text = eventTitle, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Black)
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AccessTime,
                            contentDescription = null,
                            tint = LimeAccent,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = time, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    }
                    
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Group,
                            contentDescription = null,
                            tint = CyanAccent,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = teams, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
            
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
                    .size(40.dp)
                    .shadow(
                        elevation = 0.dp,
                        shape = RoundedCornerShape(12.dp),
                        ambientColor = LimeAccent.copy(alpha = 0.3f),
                        spotColor = LimeAccent.copy(alpha = 0.3f)
                    )
                    .background(LimeAccent, RoundedCornerShape(12.dp))
                    .clickable { /* Navigate */ },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = BackgroundColor,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun UpcomingTournamentCard(
    tournamentName: String,
    location: String,
    time: String,
    participants: String,
    date: String,
    image: Int
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Color.Black.copy(alpha = 0.3f))
            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(24.dp))
            .clickable { /* Navigate */ }
            .padding(20.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Image(
                painter = painterResource(id = image),
                contentDescription = tournamentName,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(16.dp))
            )
            
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = tournamentName,
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = Color(0xFF8B92B0),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = location, color = Color(0xFF8B92B0), fontSize = 12.sp)
                }
                
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AccessTime,
                            contentDescription = null,
                            tint = Color(0xFF8B92B0),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = time, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }
                    
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Group,
                            contentDescription = null,
                            tint = Color(0xFF8B92B0),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = participants, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
            
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(LimeAccent.copy(alpha = 0.2f))
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text(
                    text = date,
                    color = LimeAccent,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun RisingStarsSection(players: List<tn.esprit.dam.api.equipe.MembreDto>) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        players.forEach { player ->
            val fullName = listOfNotNull(player.prenom, player.nom).joinToString(" ").ifBlank { "Player" }
            val initial = (player.prenom?.firstOrNull() ?: player.nom?.firstOrNull() ?: 'P').toString().uppercase()
            
            Box(modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .offset(y = 2.dp)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(LimeAccent.copy(alpha = 0.2f), CyanAccent.copy(alpha = 0.2f))
                            ),
                            RoundedCornerShape(16.dp)
                        )
                        .blur(16.dp)
                )
                
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.Black.copy(alpha = 0.3f))
                        .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
                        .clickable { /* Profile */ }
                        .padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(LimeAccent, CyanAccent)
                                ),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = initial,
                            color = BackgroundColor,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Text(
                        text = fullName,
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = LimeAccent,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "4.8", color = LimeAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

fun getGreeting(): String {
    return when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
        in 0..11 -> "Good morning"
        in 12..16 -> "Good afternoon"
        else -> "Good evening"
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0E27)
@Composable
fun HomeScreenPreview() {
    DAMTheme(darkTheme = true) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundColor)
        ) {
            HomeContent(navController = null)
        }
    }
}