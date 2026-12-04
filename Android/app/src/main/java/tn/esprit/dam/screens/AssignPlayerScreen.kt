package tn.esprit.dam.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import tn.esprit.dam.api.equipe.EquipeApiService
import tn.esprit.dam.api.equipe.EquipeDto
import tn.esprit.dam.api.equipe.MembreDto
import tn.esprit.dam.data.AuthRepository
import tn.esprit.dam.data.RetrofitClient
import tn.esprit.dam.ui.theme.*

private val BackgroundColor = Color(0xFF0A0E27)
private val BackgroundGradientEnd = Color(0xFF1A1F3A)

@Composable
fun AssignPlayerScreen(navController: NavHostController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    
    var searchQuery by remember { mutableStateOf("") }
    var allPlayers by remember { mutableStateOf<List<MembreDto>>(emptyList()) }
    var ownerTeams by remember { mutableStateOf<List<EquipeDto>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var selectedPlayer by remember { mutableStateOf<MembreDto?>(null) }
    var showTeamDialog by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }
    var currentUserId by remember { mutableStateOf("") }
    
    // Load data on launch
    LaunchedEffect(Unit) {
        try {
            val app = context.applicationContext as android.app.Application
            val repo = AuthRepository(app)
            val user = withContext(Dispatchers.IO) { repo.getUser() }
            currentUserId = user?._id ?: ""
            val jwt = withContext(Dispatchers.IO) { repo.getToken() }
            val equipeApi = RetrofitClient.getRetrofit(context).create(EquipeApiService::class.java)
            
            // Fetch all players from all categories
            val categories = listOf("KIDS", "YOUTH", "JUNIOR", "SENIOR")
            val playersList = mutableListOf<MembreDto>()
            
            categories.forEach { category ->
                try {
                    val response = equipeApi.getMembres(currentUserId, category, "Bearer $jwt")
                    if (response.isSuccessful) {
                        response.body()?.let { playersList.addAll(it) }
                    }
                } catch (e: Exception) {
                    android.util.Log.e("AssignPlayer", "Error fetching $category", e)
                }
            }
            
            allPlayers = playersList
            
            // Fetch owner's teams
            val teamsResponse = equipeApi.getAllEquipesByAcademy(currentUserId, "Bearer $jwt")
            if (teamsResponse.isSuccessful) {
                ownerTeams = teamsResponse.body() ?: emptyList()
            }
            
            isLoading = false
        } catch (e: Exception) {
            android.util.Log.e("AssignPlayer", "Error loading data", e)
            errorMessage = "Failed to load data"
            isLoading = false
        }
    }
    
    // Filter players based on search
    val filteredPlayers = remember(searchQuery, allPlayers) {
        if (searchQuery.isBlank()) {
            allPlayers
        } else {
            allPlayers.filter { player ->
                val fullName = "${player.prenom} ${player.nom}".lowercase()
                fullName.contains(searchQuery.lowercase())
            }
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
        
        // Floating background blobs
        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(288.dp)
                    .offset(x = 100.dp, y = (-50).dp)
                    .background(Purple.copy(alpha = 0.05f), CircleShape)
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
        
        // Main content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
        ) {
            Spacer(modifier = Modifier.height(56.dp))
            
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Assign Players",
                        color = Color.White,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = "Add players to your teams",
                        color = Color(0xFF8B92B0),
                        fontSize = 14.sp
                    )
                }
                
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = Color.White
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Search Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.Black.copy(alpha = 0.3f))
                    .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = Color(0xFF8B92B0),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier.weight(1f),
                        textStyle = LocalTextStyle.current.copy(
                            color = Color.White,
                            fontSize = 14.sp
                        ),
                        decorationBox = { innerTextField ->
                            if (searchQuery.isEmpty()) {
                                Text(
                                    text = "Search players by name...",
                                    color = Color(0xFF8B92B0),
                                    fontSize = 14.sp
                                )
                            }
                            innerTextField()
                        }
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Players list or loading/empty states
            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = LimeGreen)
                }
            } else if (filteredPlayers.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.PersonSearch,
                            contentDescription = null,
                            tint = Color(0xFF8B92B0),
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = if (searchQuery.isBlank()) "No players found" else "No results",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (searchQuery.isBlank()) "Add players to your academy first" else "Try a different search",
                            color = Color(0xFF8B92B0),
                            fontSize = 14.sp
                        )
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredPlayers) { player ->
                        PlayerCard(
                            player = player,
                            onClick = {
                                selectedPlayer = player
                                showTeamDialog = true
                            }
                        )
                    }
                }
            }
        }
        
        // Team selection dialog
        if (showTeamDialog && selectedPlayer != null) {
            TeamSelectionDialog(
                player = selectedPlayer!!,
                teams = ownerTeams,
                onDismiss = { showTeamDialog = false },
                onTeamSelected = { team ->
                    scope.launch {
                        try {
                            // TODO: Implement API call to assign player to team
                            successMessage = "${selectedPlayer!!.prenom} ${selectedPlayer!!.nom} assigned to ${team.categorie}"
                            showTeamDialog = false
                            // Refresh data after 2 seconds
                            kotlinx.coroutines.delay(2000)
                            successMessage = null
                        } catch (e: Exception) {
                            errorMessage = "Failed to assign player"
                            kotlinx.coroutines.delay(2000)
                            errorMessage = null
                        }
                    }
                }
            )
        }
        
        // Success/Error messages
        if (successMessage != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 100.dp)
            ) {
                Surface(
                    modifier = Modifier.shadow(8.dp, RoundedCornerShape(12.dp)),
                    shape = RoundedCornerShape(12.dp),
                    color = LimeGreen.copy(alpha = 0.9f)
                ) {
                    Text(
                        text = successMessage!!,
                        color = BackgroundColor,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }
        
        if (errorMessage != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 100.dp)
            ) {
                Surface(
                    modifier = Modifier.shadow(8.dp, RoundedCornerShape(12.dp)),
                    shape = RoundedCornerShape(12.dp),
                    color = RedAccent.copy(alpha = 0.9f)
                ) {
                    Text(
                        text = errorMessage!!,
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun PlayerCard(
    player: MembreDto,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.Black.copy(alpha = 0.3f))
            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            // Avatar
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(LimeAccent, CyanAccent)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${player.prenom?.firstOrNull()?.uppercaseChar() ?: ""}${player.nom?.firstOrNull()?.uppercaseChar() ?: ""}",
                    color = BackgroundColor,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            // Player info
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${player.prenom ?: ""} ${player.nom ?: ""}",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Poste: ${player.poste ?: "Not specified"}",
                    color = Color(0xFF8B92B0),
                    fontSize = 14.sp
                )
            }
            
            // Arrow icon
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = LimeAccent,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
fun TeamSelectionDialog(
    player: MembreDto,
    teams: List<EquipeDto>,
    onDismiss: () -> Unit,
    onTeamSelected: (EquipeDto) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF1A1F3A),
        title = {
            Text(
                text = "Select Team",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column {
                Text(
                    text = "Assign ${player.prenom ?: ""} ${player.nom ?: ""} to:",
                    color = Color(0xFF8B92B0),
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(16.dp))
                
                if (teams.isEmpty()) {
                    Text(
                        text = "No teams available. Create a team first.",
                        color = Color(0xFF8B92B0),
                        fontSize = 14.sp
                    )
                } else {
                    teams.forEach { team ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.Black.copy(alpha = 0.3f))
                                .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                                .clickable { onTeamSelected(team) }
                                .padding(16.dp)
                        ) {
                            Column {
                                Text(
                                    text = team.categorie,
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${team.members?.size ?: 0} players",
                                    color = Color(0xFF8B92B0),
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = LimeAccent)
            }
        }
    )
}
