package tn.esprit.dam.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import tn.esprit.dam.api.TournamentBracketApiService
import tn.esprit.dam.data.AuthRepository
import tn.esprit.dam.data.RetrofitClient
import tn.esprit.dam.models.FullMatchData
import tn.esprit.dam.ui.theme.*

private val BackgroundColor = Color(0xFF0A0E27)
private val CardBackground = Color(0xFF1A1F3A)
private val BorderColor = Color.White.copy(alpha = 0.1f)
private val TextSecondary = Color(0xFF8B92B0)

@Composable
fun MatchReportScreen(
    navController: NavHostController,
    matchId: String
) {
    val context = LocalContext.current
    var matchData by remember { mutableStateOf<FullMatchData?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var shouldShowOfficiateScreen by remember { mutableStateOf(false) }

    fun getTeamName(teamData: Any?): String {
        return when (teamData) {
            is String -> teamData
            is Map<*, *> -> (teamData["nom"] as? String) ?: "Team"
            else -> "Team"
        }
    }
    
    LaunchedEffect(matchId) {
        try {
            val app = context.applicationContext as android.app.Application
            val repo = AuthRepository(app)
            val jwt = withContext(Dispatchers.IO) { repo.getToken() }
            val user = withContext(Dispatchers.IO) { repo.getUser() }
            val currentUserId = user?._id
            val userRole = user?.role
            
            val api = RetrofitClient.getRetrofit(context).create(TournamentBracketApiService::class.java)
            val response = api.getFullMatchData(matchId, "Bearer $jwt")
            
            if (response.isSuccessful) {
                matchData = response.body()
                
                // Check if user is referee for this tournament
                if (userRole == "ARBITRE" && currentUserId != null && matchData?.match?.coupeId != null) {
                    // Fetch tournament data to check referee array
                    val tournamentApi = tn.esprit.dam.data.RetrofitClient.getRetrofit(context)
                        .create(tn.esprit.dam.api.TournamentApiService::class.java)
                    val coupesResponse = tournamentApi.getCoupesWithAuth("Bearer $jwt")
                    
                    if (coupesResponse.isSuccessful) {
                        val coupe = coupesResponse.body()?.find { it._id == matchData?.match?.coupeId }
                        
                        // Check if current user is in referee array
                        val isReferee = coupe?.referee?.any { refereeId ->
                            when (refereeId) {
                                is String -> refereeId == currentUserId
                                is Map<*, *> -> (refereeId["_id"] as? String) == currentUserId || (refereeId["\$oid"] as? String) == currentUserId
                                else -> refereeId.toString() == currentUserId
                            }
                        } ?: false
                        
                        if (isReferee) {
                            // Navigate to officiate screen instead
                            shouldShowOfficiateScreen = true
                        }
                    }
                }
            }
            isLoading = false
        } catch (e: Exception) {
            android.util.Log.e("MatchReport", "Error: ${e.message}")
            isLoading = false
        }
    }
    
    // If user is referee, navigate to officiate screen
    if (shouldShowOfficiateScreen && !isLoading) {
        LaunchedEffect(Unit) {
            navController.navigate("match_officiate/$matchId") {
                popUpTo("match_report/$matchId") { inclusive = true }
            }
        }
        return
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(CardBackground, BackgroundColor),
                    radius = 1000f
                )
            )
    ) {
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = LimeGreen)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                Spacer(modifier = Modifier.height(56.dp))
                
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { navController.popBackStack() },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.Black.copy(alpha = 0.3f))
                            .border(1.dp, BorderColor, RoundedCornerShape(16.dp))
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            "Back",
                            tint = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            "Match Report",
                            color = Color.White,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            matchData?.match?.roundName ?: "",
                            color = TextSecondary,
                            fontSize = 14.sp
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Match Info Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(CardBackground)
                        .border(1.dp, BorderColor, RoundedCornerShape(24.dp))
                        .padding(20.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.CalendarToday,
                                    contentDescription = null,
                                    tint = Cyan,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    matchData?.match?.date?.take(10) ?: "",
                                    color = Color.White,
                                    fontSize = 14.sp
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.Schedule,
                                    contentDescription = null,
                                    tint = Cyan,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    matchData?.match?.date?.substringAfter("T")?.take(5) ?: "14:00",
                                    color = Color.White,
                                    fontSize = 14.sp
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Stadium,
                                contentDescription = null,
                                tint = Cyan,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                matchData?.match?.id_terrain?.toString() ?: "TBD",
                                color = Color.White,
                                fontSize = 14.sp
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Person,
                                contentDescription = null,
                                tint = Cyan,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "Referee: ${matchData?.match?.id_arbitre?.toString() ?: "TBD"}",
                                color = Color.White,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Match Status Badge
                val isLive = matchData?.match?.matchStatus in listOf("FIRST_HALF", "SECOND_HALF", "HALF_TIME")
                val isScheduled = matchData?.match?.matchStatus == "SCHEDULED"
                
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            when {
                                isLive -> Color(0xFFDC2626) // Red for live
                                matchData?.match?.matchStatus == "COMPLETED" -> LimeGreen
                                else -> TextSecondary
                            }
                        )
                        .padding(horizontal = 24.dp, vertical = 8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (isLive) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(Color.White, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Text(
                            when {
                                isLive -> "LIVE"
                                matchData?.match?.matchStatus == "COMPLETED" -> "FULL TIME"
                                isScheduled -> "SCHEDULED"
                                else -> matchData?.match?.matchStatus ?: "SCHEDULED"
                            },
                            color = if (isLive || matchData?.match?.matchStatus == "COMPLETED") BackgroundColor else Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Score Display or "Not Started" Message
                if (matchData?.match?.matchStatus == "SCHEDULED") {
                    // Match hasn't started yet
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(CardBackground)
                            .border(1.dp, BorderColor, RoundedCornerShape(24.dp))
                            .padding(48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Default.Schedule,
                                contentDescription = null,
                                tint = Cyan,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                "Match hasn't started yet",
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "Check back later for live updates",
                                color = TextSecondary,
                                fontSize = 14.sp
                            )
                        }
                    }
                } else {
                    // Score Display
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(CardBackground)
                            .border(1.dp, BorderColor, RoundedCornerShape(24.dp))
                            .padding(32.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Team 1
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier
                                        .size(72.dp)
                                        .background(
                                            Brush.linearGradient(listOf(Color(0xFF10B981), Cyan)),
                                            CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        getTeamName(matchData?.match?.id_equipe1).take(2).uppercase(),
                                        color = BackgroundColor,
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    getTeamName(matchData?.match?.id_equipe1),
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    "${matchData?.match?.score_eq1 ?: 0}",
                                    color = LimeGreen,
                                    fontSize = 48.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                            
                            Text(
                                "-",
                                color = TextSecondary,
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Bold
                            )
                            
                            // Team 2
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier
                                        .size(72.dp)
                                        .background(
                                            Brush.linearGradient(listOf(Color(0xFFFF6B35), Color(0xFFF59E0B))),
                                            CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        getTeamName(matchData?.match?.id_equipe2).take(2).uppercase(),
                                        color = BackgroundColor,
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    getTeamName(matchData?.match?.id_equipe2),
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    "${matchData?.match?.score_eq2 ?: 0}",
                                    color = Color(0xFFFF6B35),
                                    fontSize = 48.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(32.dp))
                
                // Match Statistics
                Text(
                    "Match Statistics",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                matchData?.statistics?.let { stats ->
                    StatItem("Possession %", stats.team1Stats.possession, stats.team2Stats.possession, LimeGreen, Color(0xFFFF6B35))
                    StatItem("Shots", stats.team1Stats.shots, stats.team2Stats.shots, LimeGreen, Color(0xFFFF6B35))
                    StatItem("Shots on Target", stats.team1Stats.shotsOnTarget, stats.team2Stats.shotsOnTarget, LimeGreen, Color(0xFFFF6B35))
                    StatItem("Corners", stats.team1Stats.corners, stats.team2Stats.corners, LimeGreen, Color(0xFFFF6B35))
                    StatItem("Fouls", stats.team1Stats.fouls, stats.team2Stats.fouls, LimeGreen, Color(0xFFFF6B35))
                }
                
                Spacer(modifier = Modifier.height(48.dp))
            }
        }
    }
}

@Composable
fun StatItem(label: String, value1: Int, value2: Int, color1: Color, color2: Color) {
    Column(modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 24.dp, vertical = 8.dp)
    ) {
        Text(
            label,
            color = Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                value1.toString(),
                color = color1,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                value2.toString(),
                color = color2,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // Progress bars
        val total = (value1 + value2).takeIf { it > 0 } ?: 1
        val percent1 = (value1.toFloat() / total)
        val percent2 = (value2.toFloat() / total)
        
        Row(modifier = Modifier.fillMaxWidth()) {
            if (percent1 > 0f) {
                Box(
                    modifier = Modifier
                        .weight(percent1)
                        .height(8.dp)
                        .background(color1, RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp))
                )
            }
            if (percent2 > 0f) {
                Box(
                    modifier = Modifier
                        .weight(percent2)
                        .height(8.dp)
                        .background(color2, RoundedCornerShape(topEnd = 4.dp, bottomEnd = 4.dp))
                )
            }
        }
    }
}
