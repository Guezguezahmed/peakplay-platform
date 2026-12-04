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
import androidx.compose.ui.draw.blur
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
import tn.esprit.dam.models.BracketRound
import tn.esprit.dam.models.TournamentMatch
import tn.esprit.dam.ui.theme.*

private val BackgroundColor = Color(0xFF0A0E27)
private val CardBackground = Color(0xFF1A1F3A)
private val BorderColor = Color.White.copy(alpha = 0.1f)
private val TextSecondary = Color(0xFF8B92B0)

@Composable
fun TournamentBracketScreen(
    navController: NavHostController,
    coupeId: String
) {
    val context = LocalContext.current
    var rounds by remember { mutableStateOf<List<BracketRound>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    
    LaunchedEffect(coupeId) {
        try {
            val app = context.applicationContext as android.app.Application
            val repo = AuthRepository(app)
            val jwt = withContext(Dispatchers.IO) { repo.getToken() }
            
            val api = RetrofitClient.getRetrofit(context).create(TournamentBracketApiService::class.java)
            val response = api.getBracket(coupeId, "Bearer $jwt")
            
            if (response.isSuccessful) {
                rounds = response.body() ?: emptyList()
            }
            isLoading = false
        } catch (e: Exception) {
            android.util.Log.e("Bracket", "Error: ${e.message}")
            isLoading = false
        }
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
        Column(modifier = Modifier.fillMaxSize()) {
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
                        "Tournament Bracket",
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        "View match progression",
                        color = TextSecondary,
                        fontSize = 14.sp
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = LimeGreen)
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp)
                ) {
                    rounds.forEach { round ->
                        RoundSection(round, navController)
                        Spacer(modifier = Modifier.height(24.dp))
                    }
                    Spacer(modifier = Modifier.height(48.dp))
                }
            }
        }
    }
}

@Composable
fun RoundSection(round: BracketRound, navController: NavHostController) {
    val roundColor = when (round.name) {
        "Quarter Finals" -> Color(0xFF3B82F6)
        "Semi Finals" -> Color(0xFFA855F7)
        "Final" -> Color(0xFFF59E0B)
        else -> LimeGreen
    }
    
    Column {
        // Round Header
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(24.dp)
                    .background(roundColor, RoundedCornerShape(2.dp))
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                round.name,
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Black
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Matches
        round.matches.forEach { match ->
            MatchCard(match, roundColor, navController)
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
fun MatchCard(match: TournamentMatch, accentColor: Color, navController: NavHostController) {
    val team1Name = when (val team1 = match.id_equipe1) {
        is Map<*, *> -> team1["nom"] as? String ?: "TBD"
        else -> "TBD"
    }
    val team2Name = when (val team2 = match.id_equipe2) {
        is Map<*, *> -> team2["nom"] as? String ?: "TBD"
        else -> "TBD"
    }
    
    val statusBadgeColor = when (match.matchStatus) {
        "FIRST_HALF", "SECOND_HALF" -> Color(0xFF10B981)
        "HALF_TIME" -> Color(0xFF84CC16)
        "COMPLETED" -> accentColor
        else -> Color(0xFF06B6D4)
    }
    
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(CardBackground)
            .border(1.dp, BorderColor, RoundedCornerShape(20.dp))
            .clickable {
                navController.navigate("match_report/${match.id}")
            }
            .padding(20.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "${match.roundName} ${match.matchNumber}",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(statusBadgeColor.copy(alpha = 0.2f))
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(
                        match.matchStatus ?: "SCHEDULED",
                        color = statusBadgeColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Team 1
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    team1Name,
                    color = if (match.winnerId != null && match.winnerId == match.id_equipe1.toString()) LimeGreen else Color.White,
                    fontSize = 18.sp,
                    fontWeight = if (match.score_eq1 > match.score_eq2) FontWeight.Bold else FontWeight.Normal
                )
                Text(
                    match.score_eq1.toString(),
                    color = if (match.score_eq1 > match.score_eq2) LimeGreen else Color.White,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Black
                )
            }
            
            Divider(
                color = BorderColor,
                modifier = Modifier.padding(vertical = 8.dp)
            )
            
            // Team 2
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    team2Name,
                    color = if (match.winnerId != null && match.winnerId == match.id_equipe2.toString()) LimeGreen else Color.White,
                    fontSize = 18.sp,
                    fontWeight = if (match.score_eq2 > match.score_eq1) FontWeight.Bold else FontWeight.Normal
                )
                Text(
                    match.score_eq2.toString(),
                    color = if (match.score_eq2 > match.score_eq1) LimeGreen else Color.White,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Black
                )
            }
        }
    }
}
