package tn.esprit.dam.screens

import android.widget.Toast
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.window.Dialog
import androidx.navigation.NavHostController
import kotlinx.coroutines.*
import tn.esprit.dam.api.TournamentBracketApiService
import tn.esprit.dam.api.equipe.EquipeApiService
import tn.esprit.dam.api.equipe.MembreDto
import tn.esprit.dam.data.AuthRepository
import tn.esprit.dam.data.RetrofitClient
import tn.esprit.dam.models.*
import tn.esprit.dam.ui.theme.*

private val BackgroundColor = Color(0xFF0A0E27)
private val CardBackground = Color(0xFF1A1F3A)
private val BorderColor = Color.White.copy(alpha = 0.1f)
private val TextSecondary = Color(0xFF8B92B0)

@Composable
fun MatchOfficiateScreen(
    navController: NavHostController,
    matchId: String
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    
    var matchData by remember { mutableStateOf<FullMatchData?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var currentMinute by remember { mutableStateOf(0) }
    var currentSecond by remember { mutableStateOf(0) }
    var isPaused by remember { mutableStateOf(false) }
    
    var team1Players by remember { mutableStateOf<List<MembreDto>>(emptyList()) }
    var team2Players by remember { mutableStateOf<List<MembreDto>>(emptyList()) }
    var team1Name by remember { mutableStateOf("Team 1") }
    var team2Name by remember { mutableStateOf("Team 2") }
    var team1Id by remember { mutableStateOf("") }
    var team2Id by remember { mutableStateOf("") }
    
    var showGoalDialog by remember { mutableStateOf(false) }
    var showCardDialog by remember { mutableStateOf(false) }
    var showSubDialog by remember { mutableStateOf(false) }
    var showPenaltyDialog by remember { mutableStateOf(false) }
    var selectedTeamForAction by remember { mutableStateOf(1) }
    
    // Timer - runs every second
    LaunchedEffect(matchData?.match?.matchStatus, isPaused) {
        val status = matchData?.match?.matchStatus
        if ((status == "FIRST_HALF" || status == "SECOND_HALF") && !isPaused) {
            while (true) {
                delay(1000) // 1 second
                currentSecond++
                if (currentSecond >= 60) {
                    currentSecond = 0
                    currentMinute++
                }
            }
        }
    }
    
    // Fetch match data and team players
    LaunchedEffect(matchId) {
        try {
            val app = context.applicationContext as android.app.Application
            val repo = AuthRepository(app)
            val jwt = withContext(Dispatchers.IO) { repo.getToken() }
            
            val api = RetrofitClient.getRetrofit(context).create(TournamentBracketApiService::class.java)
            val response = api.getFullMatchData(matchId, "Bearer $jwt")
            
            if (response.isSuccessful) {
                matchData = response.body()
                currentMinute = matchData?.match?.currentMinute ?: 0
                
                // Get team names and players
                val match = matchData?.match
                if (match != null) {
                    val equipeApi = RetrofitClient.getRetrofit(context).create(EquipeApiService::class.java)
                    
                    // Extract team IDs as strings
                    val team1IdLocal = when (val team1 = match.id_equipe1) {
                        is String -> team1
                        is Map<*, *> -> team1["_id"] as? String ?: team1["\$oid"] as? String
                        else -> null
                    }
                    
                    val team2IdLocal = when (val team2 = match.id_equipe2) {
                        is String -> team2
                        is Map<*, *> -> team2["_id"] as? String ?: team2["\$oid"] as? String
                        else -> null
                    }
                    
                    // Fetch team 1 data and players
                    if (team1IdLocal != null) {
                        team1Id = team1IdLocal  // Store in state variable
                        val team1Response = equipeApi.getEquipeById(team1IdLocal, "Bearer $jwt")
                        if (team1Response.isSuccessful) {
                            val team1Data = team1Response.body()
                            team1Name = team1Data?.nom ?: "Team 1"
                            
                            // Fetch team 1 players
                            val team1PlayersResponse = equipeApi.getMembres(team1IdLocal, "Bearer $jwt")
                            if (team1PlayersResponse.isSuccessful) {
                                team1Players = team1PlayersResponse.body() ?: emptyList()
                                android.util.Log.d("MatchOfficiate", "Team 1 players loaded: ${team1Players.size}")
                            }
                        }
                    }
                    
                    // Fetch team 2 data and players
                    if (team2IdLocal != null) {
                        team2Id = team2IdLocal  // Store in state variable
                        val team2Response = equipeApi.getEquipeById(team2IdLocal, "Bearer $jwt")
                        if (team2Response.isSuccessful) {
                            val team2Data = team2Response.body()
                            team2Name = team2Data?.nom ?: "Team 2"
                            
                            // Fetch team 2 players
                            val team2PlayersResponse = equipeApi.getMembres(team2IdLocal, "Bearer $jwt")
                            if (team2PlayersResponse.isSuccessful) {
                                team2Players = team2PlayersResponse.body() ?: emptyList()
                                android.util.Log.d("MatchOfficiate", "Team 2 players loaded: ${team2Players.size}")
                            }
                        }
                    }
                }
            }
            isLoading = false
        } catch (e: Exception) {
            android.util.Log.e("MatchOfficiate", "Error: ${e.message}")
            isLoading = false
        }
    }
    
    // Update currentMinute in database every minute
    LaunchedEffect(currentMinute) {
        val status = matchData?.match?.matchStatus
        if ((status == "FIRST_HALF" || status == "SECOND_HALF") && currentMinute > 0) {
            try {
                val app = context.applicationContext as android.app.Application
                val repo = AuthRepository(app)
                val jwt = withContext(Dispatchers.IO) { repo.getToken() }
                val api = RetrofitClient.getRetrofit(context).create(TournamentBracketApiService::class.java)
                
                api.updateCurrentMinute(matchId, "Bearer $jwt", mapOf("currentMinute" to currentMinute))
                android.util.Log.d("MatchOfficiate", "Updated currentMinute in DB: $currentMinute")
            } catch (e: Exception) {
                android.util.Log.e("MatchOfficiate", "Error updating currentMinute: ${e.message}")
            }
        }
    }
    
    suspend fun addGoalEvent(playerId: String, playerNumber: String, teamId: String) {
        try {
            val app = context.applicationContext as android.app.Application
            val repo = AuthRepository(app)
            val jwt = withContext(Dispatchers.IO) { repo.getToken() }
            val api = RetrofitClient.getRetrofit(context).create(TournamentBracketApiService::class.java)
            
            val request = CreateMatchEventRequest(
                matchId = matchId,
                type = "GOAL",
                teamId = teamId,
                playerId = playerId,
                playerName = "#$playerNumber",
                minute = currentMinute,
                half = matchData?.match?.currentHalf ?: "FIRST_HALF"
            )
            
            val response = api.addGoal(matchId, request, "Bearer $jwt")
            if (response.isSuccessful) {
                // Refresh match data
                val refreshResponse = api.getFullMatchData(matchId, "Bearer $jwt")
                if (refreshResponse.isSuccessful) {
                    matchData = refreshResponse.body()
                }
                Toast.makeText(context, "Goal added!", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            android.util.Log.e("MatchOfficiate", "Error adding goal: ${e.message}")
        }
    }
    
    suspend fun addCardEvent(playerId: String, playerNumber: String, teamId: String, cardType: String) {
        try {
            val app = context.applicationContext as android.app.Application
            val repo = AuthRepository(app)
            val jwt = withContext(Dispatchers.IO) { repo.getToken() }
            val api = RetrofitClient.getRetrofit(context).create(TournamentBracketApiService::class.java)
            
            val request = CreateMatchEventRequest(
                matchId = matchId,
                type = cardType,
                teamId = teamId,
                playerId = playerId,
                playerName = "#$playerNumber",
                minute = currentMinute,
                half = matchData?.match?.currentHalf ?: "FIRST_HALF"
            )
            
            val response = api.addCard(matchId, request, "Bearer $jwt")
            if (response.isSuccessful) {
                val refreshResponse = api.getFullMatchData(matchId, "Bearer $jwt")
                if (refreshResponse.isSuccessful) {
                    matchData = refreshResponse.body()
                }
                Toast.makeText(context, "$cardType issued!", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            android.util.Log.e("MatchOfficiate", "Error adding card: ${e.message}")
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
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        "Summer Championship 2025",
                        color = TextSecondary,
                        fontSize = 14.sp
                    )
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Half Status Badge
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            when (matchData?.match?.matchStatus) {
                                "FIRST_HALF", "SECOND_HALF" -> if (isPaused) Color(0xFFFF6B35) else LimeGreen
                                "HALF_TIME" -> Color(0xFF84CC16)
                                else -> LimeGreen
                            }
                        )
                        .padding(horizontal = 24.dp, vertical = 8.dp)
                ) {
                    Text(
                        when {
                            isPaused -> "PAUSED"
                            matchData?.match?.matchStatus == "FIRST_HALF" -> "1ST HALF"
                            matchData?.match?.matchStatus == "HALF_TIME" -> "HALF TIME"
                            matchData?.match?.matchStatus == "SECOND_HALF" -> "2ND HALF"
                            else -> "SCHEDULED"
                        },
                        color = BackgroundColor,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black
                    )
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Match Timer
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .clip(RoundedCornerShape(20.dp))
                        .background(CardBackground)
                        .border(1.dp, BorderColor, RoundedCornerShape(20.dp))
                        .padding(horizontal = 48.dp, vertical = 24.dp)
                ) {
                    Text(
                        "%02d:%02d".format(currentMinute, currentSecond),
                        color = Color.White,
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 4.sp
                    )
                }
                
                Text(
                    "Match Time",
                    color = TextSecondary,
                    fontSize = 12.sp,
                    modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 4.dp)
                )
                
                Spacer(modifier = Modifier.height(32.dp))
                
                // Score Section
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(CardBackground)
                        .border(1.dp, BorderColor, RoundedCornerShape(24.dp))
                        .padding(24.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Team 1
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                            Text(
                                team1Name,
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                "${matchData?.match?.score_eq1 ?: 0}",
                                color = LimeGreen,
                                fontSize = 56.sp,
                                fontWeight = FontWeight.Black
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            IconButton(
                                onClick = { 
                                    selectedTeamForAction = 1
                                    showGoalDialog = true 
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(LimeGreen.copy(alpha = 0.2f))
                            ) {
                                Icon(
                                    Icons.Default.Add,
                                    contentDescription = "Add Goal",
                                    tint = LimeGreen
                                )
                            }
                        }
                        
                        Text(
                            "-",
                            color = TextSecondary,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold
                        )
                        
                        // Team 2
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                            Text(
                                team2Name,
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                "${matchData?.match?.score_eq2 ?: 0}",
                                color = Color(0xFFFF6B35),
                                fontSize = 56.sp,
                                fontWeight = FontWeight.Black
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            IconButton(
                                onClick = { 
                                    selectedTeamForAction = 2
                                    showGoalDialog = true 
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFFF6B35).copy(alpha = 0.2f))
                            ) {
                                Icon(
                                    Icons.Default.Add,
                                    contentDescription = "Add Goal",
                                    tint = Color(0xFFFF6B35)
                                )
                            }
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Control Buttons
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val status = matchData?.match?.matchStatus
                    
                    if (status == "FIRST_HALF" || status == "SECOND_HALF") {
                        Button(
                            onClick = { isPaused = !isPaused },
                            modifier = Modifier.weight(1f).height(56.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF6B35)),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Icon(if (isPaused) Icons.Default.PlayArrow else Icons.Default.Pause, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(if (isPaused) "Resume" else "Pause", fontWeight = FontWeight.Bold)
                        }
                    }
                    
                    if (status == "FIRST_HALF") {
                        Button(
                            onClick = {
                                coroutineScope.launch {
                                    try {
                                        val app = context.applicationContext as android.app.Application
                                        val repo = AuthRepository(app)
                                        val jwt = withContext(Dispatchers.IO) { repo.getToken() }
                                        val api = RetrofitClient.getRetrofit(context).create(TournamentBracketApiService::class.java)
                                        api.endFirstHalf(matchId, "Bearer $jwt")
                                        val refreshResponse = api.getFullMatchData(matchId, "Bearer $jwt")
                                        if (refreshResponse.isSuccessful) {
                                            matchData = refreshResponse.body()
                                        }
                                    } catch (e: Exception) {
                                        android.util.Log.e("MatchOfficiate", "Error: ${e.message}")
                                    }
                                }
                            },
                            modifier = Modifier.weight(1f).height(56.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.linearGradient(
                                            colors = listOf(Color(0xFFEC4899), Color(0xFFD946EF))
                                        ),
                                        RoundedCornerShape(16.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Timer, contentDescription = null, tint = Color.White)
                                    Spacer(Modifier.width(8.dp))
                                    Text("End First Half", fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }
                        }
                    }
                    
                    if (status == "SECOND_HALF") {
                        Button(
                            onClick = {
                                coroutineScope.launch {
                                    try {
                                        val app = context.applicationContext as android.app.Application
                                        val repo = AuthRepository(app)
                                        val jwt = withContext(Dispatchers.IO) { repo.getToken() }
                                        val api = RetrofitClient.getRetrofit(context).create(TournamentBracketApiService::class.java)
                                        api.endMatch(matchId, "Bearer $jwt")
                                        Toast.makeText(context, "Match completed!", Toast.LENGTH_SHORT).show()
                                        navController.popBackStack()
                                    } catch (e: Exception) {
                                        android.util.Log.e("MatchOfficiate", "Error: ${e.message}")
                                    }
                                }
                            },
                            modifier = Modifier.weight(1f).height(56.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.linearGradient(
                                            colors = listOf(Color(0xFFFB923C), Color(0xFFF97316))
                                        ),
                                        RoundedCornerShape(16.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Description, contentDescription = null, tint = Color.White)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Submit Match Report", fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }
                        }
                    }
                    
                    if (status == "HALF_TIME") {
                        Button(
                            onClick = {
                                coroutineScope.launch {
                                    try {
                                        val app = context.applicationContext as android.app.Application
                                        val repo = AuthRepository(app)
                                        val jwt = withContext(Dispatchers.IO) { repo.getToken() }
                                        val api = RetrofitClient.getRetrofit(context).create(TournamentBracketApiService::class.java)
                                        api.startSecondHalf(matchId, "Bearer $jwt")
                                        val refreshResponse = api.getFullMatchData(matchId, "Bearer $jwt")
                                        if (refreshResponse.isSuccessful) {
                                            matchData = refreshResponse.body()
                                        }
                                    } catch (e: Exception) {
                                        android.util.Log.e("MatchOfficiate", "Error: ${e.message}")
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.linearGradient(colors = listOf(Cyan, Color(0xFF06B6D4))),
                                        RoundedCornerShape(16.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = null, tint = BackgroundColor)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Resume", fontWeight = FontWeight.Bold, color = BackgroundColor)
                                }
                            }
                        }
                    }
                    
                    if (status == "SCHEDULED") {
                        Button(
                            onClick = {
                                coroutineScope.launch {
                                    try {
                                        val app = context.applicationContext as android.app.Application
                                        val repo = AuthRepository(app)
                                        val jwt = withContext(Dispatchers.IO) { repo.getToken() }
                                        val api = RetrofitClient.getRetrofit(context).create(TournamentBracketApiService::class.java)
                                        api.startMatch(matchId, "Bearer $jwt")
                                        val refreshResponse = api.getFullMatchData(matchId, "Bearer $jwt")
                                        if (refreshResponse.isSuccessful) {
                                            matchData = refreshResponse.body()
                                        }
                                    } catch (e: Exception) {
                                        android.util.Log.e("MatchOfficiate", "Error: ${e.message}")
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.linearGradient(colors = listOf(LimeGreen, Cyan)),
                                        RoundedCornerShape(16.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = null, tint = BackgroundColor)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Start Match", fontWeight = FontWeight.Bold, color = BackgroundColor)
                                }
                            }
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Quick Actions
                Text(
                    "Quick Actions",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    QuickActionButton(
                        icon = Icons.Default.Warning,
                        label = "Issue Card",
                        color = Color(0xFFFBBF24),
                        onClick = { showCardDialog = true },
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionButton(
                        icon = Icons.Default.SwapHoriz,
                        label = "Substitution",
                        color = Color(0xFFA855F7),
                        onClick = { showSubDialog = true },
                        modifier = Modifier.weight(1f)
                    )
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Match Events
                Text(
                    "Match Events",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                matchData?.events?.reversed()?.forEach { event ->
                    EventItem(event, team1Name, team2Name, matchData?.match?.id_equipe1, matchData?.match?.id_equipe2)
                }
                
                Spacer(modifier = Modifier.height(48.dp))
            }
        }
        
        // Dialogs
        if (showGoalDialog) {
            AddGoalDialog(
                team1Name = team1Name,
                team2Name = team2Name,
                team1Players = team1Players,
                team2Players = team2Players,
                team1Id = team1Id,
                team2Id = team2Id,
                selectedTeam = selectedTeamForAction,
                onTeamSelect = { selectedTeamForAction = it },
                onDismiss = { showGoalDialog = false },
                onConfirm = { playerId, playerNumber, teamId ->
                    coroutineScope.launch {
                        addGoalEvent(playerId, playerNumber, teamId)
                        showGoalDialog = false
                    }
                }
            )
        }
        
        if (showCardDialog) {
            IssueCardDialog(
                team1Name = team1Name,
                team2Name = team2Name,
                team1Players = team1Players,
                team2Players = team2Players,
                team1Id = team1Id,
                team2Id = team2Id,
                onDismiss = { showCardDialog = false },
                onIssueCard = { playerId, playerNumber, teamId, cardType ->
                    coroutineScope.launch {
                        addCardEvent(playerId, playerNumber, teamId, cardType)
                        showCardDialog = false
                    }
                }
            )
        }
    }
}

@Composable
fun QuickActionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(100.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(CardBackground)
            .border(1.dp, BorderColor, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(32.dp)
            )
            Spacer(Modifier.height(8.dp))
            Text(
                label,
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun EventItem(
    event: MatchEvent,
    team1Name: String,
    team2Name: String,
    team1Id: Any?,
    team2Id: Any?
) {
    val eventColor = when (event.type) {
        "GOAL" -> LimeGreen
        "YELLOW_CARD" -> Color(0xFFFBBF24)
        "RED_CARD" -> Color(0xFFEF4444)
        else -> Cyan
    }
    
    val teamName = when {
        team1Id is Map<*, *> && (team1Id["_id"] as? String) == event.teamId -> team1Name
        team2Id is Map<*, *> && (team2Id["_id"] as? String) == event.teamId -> team2Name
        else -> "Unknown Team"
    }
    
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(CardBackground)
            .border(1.dp, BorderColor, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(eventColor.copy(alpha = 0.2f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    when (event.type) {
                        "GOAL" -> Icons.Default.SportsSoccer
                        "YELLOW_CARD", "RED_CARD" -> Icons.Default.CreditCard
                        else -> Icons.Default.SwapHoriz
                    },
                    contentDescription = null,
                    tint = eventColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    event.playerName ?: "Unknown",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    teamName,
                    color = TextSecondary,
                    fontSize = 12.sp
                )
            }
            Text(
                "%02d:%02d".format(event.minute, 0),
                color = eventColor,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun AddGoalDialog(
    team1Name: String,
    team2Name: String,
    team1Players: List<MembreDto>,
    team2Players: List<MembreDto>,
    team1Id: String,
    team2Id: String,
    selectedTeam: Int,
    onTeamSelect: (Int) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: (playerId: String, playerNumber: String, teamId: String) -> Unit
) {
    val players = if (selectedTeam == 1) team1Players else team2Players
    val teamId = if (selectedTeam == 1) team1Id else team2Id
    
    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.7f)
                .clip(RoundedCornerShape(24.dp))
                .background(CardBackground)
                .border(2.dp, BorderColor, RoundedCornerShape(24.dp))
                .padding(24.dp)
        ) {
            Column {
                Text(
                    "Add Goal",
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black
                )
                
                Spacer(Modifier.height(24.dp))
                
                // Team Tabs
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TeamTab(
                        name = team1Name,
                        isSelected = selectedTeam == 1,
                        onClick = { onTeamSelect(1) },
                        modifier = Modifier.weight(1f)
                    )
                    TeamTab(
                        name = team2Name,
                        isSelected = selectedTeam == 2,
                        onClick = { onTeamSelect(2) },
                        modifier = Modifier.weight(1f)
                    )
                }
                
                Spacer(Modifier.height(24.dp))
                
                Text("Select Scorer", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                
                Spacer(Modifier.height(12.dp))
                
                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(players) { player ->
                        PlayerItem(
                            playerNumber = player.numero ?: "0",
                            onClick = {
                                onConfirm(player._id, player.numero ?: "0", teamId)
                            }
                        )
                    }
                }
                
                Spacer(Modifier.height(16.dp))
                
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF374151)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Cancel", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun IssueCardDialog(
    team1Name: String,
    team2Name: String,
    team1Players: List<MembreDto>,
    team2Players: List<MembreDto>,
    team1Id: String,
    team2Id: String,
    onDismiss: () -> Unit,
    onIssueCard: (playerId: String, playerNumber: String, teamId: String, cardType: String) -> Unit
) {
    var selectedTeam by remember { mutableStateOf(1) }
    val players = if (selectedTeam == 1) team1Players else team2Players
    val teamId = if (selectedTeam == 1) team1Id else team2Id
    
    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.7f)
                .clip(RoundedCornerShape(24.dp))
                .background(CardBackground)
                .border(2.dp, BorderColor, RoundedCornerShape(24.dp))
                .padding(24.dp)
        ) {
            Column {
                Text(
                    "Issue Card",
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black
                )
                
                Spacer(Modifier.height(24.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TeamTab(
                        name = team1Name,
                        isSelected = selectedTeam == 1,
                        onClick = { selectedTeam = 1 },
                        modifier = Modifier.weight(1f)
                    )
                    TeamTab(
                        name = team2Name,
                        isSelected = selectedTeam == 2,
                        onClick = { selectedTeam = 2 },
                        modifier = Modifier.weight(1f)
                    )
                }
                
                Spacer(Modifier.height(24.dp))
                
                Text("Select Player", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                
                Spacer(Modifier.height(12.dp))
                
                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(players) { player ->
                        CardPlayerItem(
                            playerNumber = player.numero ?: "0",
                            onYellowCard = {
                                onIssueCard(player._id, player.numero ?: "0", teamId, "YELLOW_CARD")
                            },
                            onRedCard = {
                                onIssueCard(player._id, player.numero ?: "0", teamId, "RED_CARD")
                            }
                        )
                    }
                }
                
                Spacer(Modifier.height(16.dp))
                
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF374151)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Cancel", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun TeamTab(
    name: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(40.dp)
            .clip(RoundedCornerShape(12.dp))
            .then(
                if (isSelected) {
                    Modifier.background(
                        Brush.linearGradient(colors = listOf(LimeGreen, Cyan)),
                        RoundedCornerShape(12.dp)
                    )
                } else {
                    Modifier.background(Color.Transparent, RoundedCornerShape(12.dp))
                }
            )
            .border(
                1.dp,
                if (isSelected) Color.Transparent else BorderColor,
                RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            name,
            color = if (isSelected) BackgroundColor else Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun PlayerItem(
    playerNumber: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.05f))
            .clickable(onClick = onClick)
            .padding(16.dp)
    ) {
        Text(
            "#$playerNumber",
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun CardPlayerItem(
    playerNumber: String,
    onYellowCard: () -> Unit,
    onRedCard: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.05f))
            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "#$playerNumber",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                IconButton(
                    onClick = onYellowCard,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFBBF24))
                ) {
                    Icon(
                        Icons.Default.CreditCard,
                        contentDescription = "Yellow Card",
                        tint = BackgroundColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(
                    onClick = onRedCard,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFEF4444))
                ) {
                    Icon(
                        Icons.Default.CreditCard,
                        contentDescription = "Red Card",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
