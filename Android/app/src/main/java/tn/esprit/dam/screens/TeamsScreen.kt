package tn.esprit.dam.screens

import android.util.Log
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import tn.esprit.dam.R
import tn.esprit.dam.components.HomeBottomNavigationBar
import tn.esprit.dam.ui.theme.*

// Color constants
private val BackgroundColor = Color(0xFF0A0E27)
private val BackgroundGradientEnd = Color(0xFF1A1F3A)

// Data models
data class TeamData(
    val category: String,
    val teamName: String,
    val wins: Int,
    val losses: Int,
    val playersCount: Int,
    val trophies: Int,
    val rating: Double,
    val gradient: List<Color>,
    val image: Int
)

data class PlayerData(
    val id: String,
    val name: String,
    val team: String,
    val position: String,
    val number: String,
    val overall: Int,
    val gradient: List<Color>
)

@Composable
fun TeamsScreen(navController: NavHostController) {
    val context = LocalContext.current
    var activeTab by remember { mutableStateOf("My Teams") }
    var searchQuery by remember { mutableStateOf("") }
    var teams by remember { mutableStateOf<List<TeamData>>(emptyList()) }
    var players by remember { mutableStateOf<List<PlayerData>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    
    // Fetch teams and players from backend
    LaunchedEffect(Unit) {
        try {
            val app = context.applicationContext as android.app.Application
            val repo = tn.esprit.dam.data.AuthRepository(app)
            val user = withContext(Dispatchers.IO) { repo.getUser() }
            val jwt = withContext(Dispatchers.IO) { repo.getToken() }
            val currentUserId = user?._id ?: ""
            
            val equipeApi = tn.esprit.dam.data.RetrofitClient.getRetrofit(context)
                .create(tn.esprit.dam.api.equipe.EquipeApiService::class.java)
            
            val categories = listOf("KIDS", "YOUTH", "JUNIOR", "SENIOR")
            val teamList = mutableListOf<TeamData>()
            val playerList = mutableListOf<PlayerData>()
            
            categories.forEachIndexed { index, category ->
                try {
                    // Fetch full equipe data with stats
                    val equipeResponse = equipeApi.getEquipeByAcademyAndCategory(currentUserId, category, "Bearer $jwt")
                    if (equipeResponse.isSuccessful) {
                        val equipe = equipeResponse.body()
                        if (equipe != null) {
                            // Fetch members to get player data
                            val membersResponse = equipeApi.getMembres(currentUserId, category, "Bearer $jwt")
                            val members = membersResponse.body() ?: emptyList()
                            
                            val teamGradient = when(index % 4) {
                                0 -> listOf(Color(0xFF4F46E5), Color(0xFF7C3AED)) // Blue-Purple
                                1 -> listOf(Color(0xFFF97316), Color(0xFFEF4444)) // Orange-Red
                                2 -> listOf(Color(0xFF0EA5E9), Color(0xFF06B6D4)) // Blue-Cyan
                                else -> listOf(Color(0xFF10B981), Color(0xFF14B8A6)) // Green-Teal
                            }
                            
                            teamList.add(TeamData(
                                category = category,
                                teamName = equipe.nom,
                                wins = equipe.stats?.wins ?: 0,
                                losses = equipe.stats?.losses ?: 0,
                                playersCount = members.size,
                                trophies = equipe.stats?.trophies_won ?: 0,
                                rating = equipe.stats?.rating ?: 2.5,
                                gradient = teamGradient,
                                image = 0 // Not using images anymore
                            ))
                            
                            // Add players
                            members.forEach { member ->
                                val fullName = listOfNotNull(member.prenom, member.nom).joinToString(" ").ifBlank { "Player" }
                                val position = member.poste ?: "Forward"
                                val number = member.numero ?: "10"
                                
                                val playerGradient = when(position.lowercase()) {
                                    "forward", "attaquant" -> listOf(LimeGreen, Cyan)
                                    "striker", "buteur" -> listOf(Purple, Color(0xFFEC4899))
                                    "defender", "défenseur" -> listOf(Color(0xFF3B82F6), Cyan)
                                    "goalkeeper", "gardien" -> listOf(Orange, Red)
                                    "midfielder", "milieu" -> listOf(Color(0xFFFFB300), Color(0xFFFDD835))
                                    else -> listOf(LimeGreen, Cyan)
                                }
                                
                                playerList.add(PlayerData(
                                    id = member._id,
                                    name = fullName,
                                    team = equipe.nom,
                                    position = position,
                                    number = number,
                                    overall = member.rating ?: 50,
                                    gradient = playerGradient
                                ))
                            }
                        }
                    }
                } catch (e: Exception) {
                    Log.e("TeamsScreen", "Error fetching category $category", e)
                }
            }
            
            teams = teamList
            players = playerList
            isLoading = false
        } catch (e: Exception) {
            Log.e("TeamsScreen", "Error loading teams", e)
            isLoading = false
        }
    }
    
    Box(modifier = Modifier.fillMaxSize()) {
        // Background gradient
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
        
        // Animated background blobs
        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(288.dp)
                    .offset(x = 50.dp, y = (-50).dp)
                    .background(Purple.copy(alpha = 0.05f), CircleShape)
                    .blur(64.dp)
            )
            
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .size(256.dp)
                    .offset(x = (-50).dp, y = 50.dp)
                    .background(LimeGreen.copy(alpha = 0.05f), CircleShape)
                    .blur(64.dp)
            )
        }
        
        Scaffold(
            containerColor = Color.Transparent,
            bottomBar = { HomeBottomNavigationBar(navController = navController) }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
            ) {
                Spacer(modifier = Modifier.height(56.dp))
                
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Teams",
                            color = Color.White,
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            text = "Manage your squads",
                            color = Color(0xFF9CA3AF),
                            fontSize = 14.sp
                        )
                    }
                    
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Brush.linearGradient(listOf(LimeGreen, Cyan)))
                            .clickable { /* Add team */ },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add",
                            tint = BackgroundColor,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Search Bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.Black.copy(alpha = 0.3f))
                            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
                            .padding(horizontal = 20.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = Color(0xFF9CA3AF),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = if (searchQuery.isEmpty()) "Search teams or players..." else searchQuery,
                            color = if (searchQuery.isEmpty()) Color(0xFF6B7280) else Color.White,
                            fontSize = 14.sp
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Tabs
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("My Teams", "Players", "Discover").forEach { tab ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .then(
                                    if (activeTab == tab)
                                        Modifier.background(Brush.linearGradient(listOf(LimeGreen, Cyan)))
                                    else
                                        Modifier.background(Color.Black.copy(alpha = 0.3f))
                                )
                                .border(
                                    1.dp,
                                    if (activeTab == tab) Color.Transparent else Color.White.copy(alpha = 0.1f),
                                    RoundedCornerShape(16.dp)
                                )
                                .clickable { activeTab = tab }
                                .padding(horizontal = 24.dp, vertical = 12.dp)
                        ) {
                            Text(
                                text = tab,
                                color = if (activeTab == tab) BackgroundColor else Color(0xFF9CA3AF),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Content
                when (activeTab) {
                    "My Teams" -> MyTeamsTab(teams, isLoading)
                    "Players" -> PlayersTab(players, isLoading)
                    "Discover" -> DiscoverTab()
                }
                
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun MyTeamsTab(teams: List<TeamData>, isLoading: Boolean) {
    if (isLoading) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = LimeGreen)
        }
    } else if (teams.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("No teams found", color = Color(0xFF9CA3AF))
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            teams.forEach { team ->
                TeamCard(team)
            }
        }
    }
}

@Composable
fun TeamCard(team: TeamData) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(192.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.linearGradient(team.gradient))
            .clickable { /* Navigate to team detail */ }
    ) {
        // Decorative circles
        Box(
            modifier = Modifier
                .size(120.dp)
                .offset(x = 250.dp, y = (-30).dp)
                .background(Color.White.copy(alpha = 0.1f), CircleShape)
        )
        Box(
            modifier = Modifier
                .size(80.dp)
                .offset(x = (-20).dp, y = 140.dp)
                .background(Color.White.copy(alpha = 0.1f), CircleShape)
        )
        
        
        
        // Trophies badge (top-right)
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
                .clip(RoundedCornerShape(50))
                .background(Color.Black.copy(alpha = 0.3f))
                .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(50))
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "🏆",
                    fontSize = 16.sp
                )
                Text(
                    text = "${team.trophies}",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        
        // Category badge (top-left)
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(16.dp)
                .clip(RoundedCornerShape(50))
                .background(LimeGreen)
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Text(
                text = team.category,
                color = Color.Black,
                fontSize = 12.sp,
                fontWeight = FontWeight.Black
            )
        }
        
        
        // Content
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(20.dp)
        ) {
            Text(
                text = team.teamName,
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Black
            )
            Text(
                text = "Strike Fast, Win Hard",
                color = Color(0xFFD1D5DB),
                fontSize = 14.sp
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                // Wins
                Column {
                    Text(
                        text = "${team.wins}",
                        color = LimeGreen,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = "Wins",
                        color = Color(0xFF9CA3AF),
                        fontSize = 12.sp
                    )
                }
                
                // Losses
                Column {
                    Text(
                        text = "${team.losses}",
                        color = Red,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = "Losses",
                        color = Color(0xFF9CA3AF),
                        fontSize = 12.sp
                    )
                }
                
                // Players
                Column {
                    Text(
                        text = "${team.playersCount}",
                        color = Cyan,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = "Players",
                        color = Color(0xFF9CA3AF),
                        fontSize = 12.sp
                    )
                }
                
                Spacer(modifier = Modifier.weight(1f))
                
                // Rating
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = LimeGreen,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "%.1f".format(team.rating),
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun PlayersTab(players: List<PlayerData>, isLoading: Boolean) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
    ) {
        Text(
            text = "Select Players",
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
        
        Spacer(modifier = Modifier.height(12.dp))
        
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = LimeGreen)
            }
        } else if (players.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("No players found", color = Color(0xFF9CA3AF))
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                players.forEach { player ->
                    PlayerCard(player)
                }
            }
        }
    }
}

@Composable
fun PlayerCard(player: PlayerData) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Color.Black.copy(alpha = 0.3f))
            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(24.dp))
            .clickable { /* Player detail */ }
            .padding(20.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Player image with number badge
            Box {
                // Glow effect
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .background(Brush.linearGradient(player.gradient), RoundedCornerShape(16.dp))
                        .blur(16.dp)
                )
                
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF374151))
                ) {
                    // Jersey number badge
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(6.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.White.copy(alpha = 0.2f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "#${player.number}",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }
            
            // Player info
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = player.name,
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        tint = Color(0xFF9CA3AF),
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = player.team,
                        color = Color(0xFF9CA3AF),
                        fontSize = 14.sp
                    )
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Position badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Brush.linearGradient(player.gradient))
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = player.position,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            
            // Overall rating
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Brush.linearGradient(player.gradient)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${player.overall}",
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black
                    )
                }
                Text(
                    text = "Overall",
                    color = Color(0xFF9CA3AF),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun DiscoverTab() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 80.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(80.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(LimeGreen, Cyan))),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Explore,
                contentDescription = null,
                tint = BackgroundColor,
                modifier = Modifier.size(40.dp)
            )
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Text(
            text = "Discover New Teams",
            color = Color.White,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Find and join teams in your area",
            color = Color(0xFF9CA3AF),
            fontSize = 14.sp
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Button(
            onClick = { /* Explore teams */ },
            modifier = Modifier
                .fillMaxWidth(0.7f)
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
            shape = RoundedCornerShape(16.dp),
            contentPadding = PaddingValues(0.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.linearGradient(listOf(LimeGreen, Cyan))),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Explore Teams",
                    color = BackgroundColor,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black
                )
            }
        }
    }
}