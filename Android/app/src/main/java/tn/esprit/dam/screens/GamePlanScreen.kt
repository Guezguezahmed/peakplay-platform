package tn.esprit.dam.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import tn.esprit.dam.api.equipe.Categorie
import tn.esprit.dam.api.equipe.EquipeApiService
import tn.esprit.dam.api.equipe.JoueurDto
import tn.esprit.dam.components.HomeBottomNavigationBar
import tn.esprit.dam.data.AuthRepository
import tn.esprit.dam.data.RetrofitClient
import tn.esprit.dam.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GamePlanScreen(navController: NavHostController, userId: String) {
    Scaffold(
        containerColor = Color(0xFF0A0E27),
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "Game Plan",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF1A1F3A)
                )
            )
        },
        bottomBar = { HomeBottomNavigationBar(navController = navController) }
    ) { paddingValues ->
        GamePlanContent(
            modifier = Modifier.padding(paddingValues),
            userId = userId
        )
    }
}

@Composable
fun GamePlanContent(modifier: Modifier = Modifier, userId: String) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    // State variables
    var categorie by remember { mutableStateOf(Categorie.KIDS) }
    var selectedTab by remember { mutableStateOf(0) } // 0 = Starters, 1 = Substitutes
    var starters by remember { mutableStateOf<List<JoueurDto>>(emptyList()) }
    var substitutes by remember { mutableStateOf<List<JoueurDto>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    
    // Academy ID state - CRITICAL: need to fetch this first!
    var academieId by remember { mutableStateOf<String?>(null) }
    var isFetchingAcademie by remember { mutableStateOf(true) }
    
    // Swap selection state
    var selectedAId by remember { mutableStateOf<String?>(null) }
    var selectedBId by remember { mutableStateOf<String?>(null) }
    var isSwapping by remember { mutableStateOf(false) }
    var swapMessage by remember { mutableStateOf<String?>(null) }
    
    var catMenuExpanded by remember { mutableStateOf(false) }

    // Function to handle player selection for swapping
    fun selectSwap(id: String?) {
        if (id == null) return
        when {
            selectedAId == null -> selectedAId = id
            selectedAId == id -> selectedAId = null
            selectedBId == null -> {
                selectedBId = id
                // Trigger swap
                if (!isSwapping && selectedAId != null && selectedBId != null && academieId != null) {
                    swapMessage = null
                    scope.launch {
                        swapPlayers(
                            context = context,
                            userId = academieId!!,
                            idA = selectedAId!!,
                            idB = selectedBId!!,
                            categorie = categorie,
                            onState = { isSwapping = it },
                            onError = { swapMessage = it },
                            onSuccess = {
                                swapMessage = "✓ Players swapped!"
                                // Refresh both lists
                                fetchPlayers(context, academieId!!, categorie, true, 
                                    onResult = { starters = it }, 
                                    onState = { isLoading = it }, 
                                    onError = { errorMessage = it }
                                )
                                fetchPlayers(context, academieId!!, categorie, false, 
                                    onResult = { substitutes = it }, 
                                    onState = { isLoading = it }, 
                                    onError = { errorMessage = it }
                                )
                                selectedAId = null
                                selectedBId = null
                            }
                        )
                    }
                }
            }
            selectedBId == id -> selectedBId = null
            else -> { selectedAId = id; selectedBId = null }
        }
    }

    // STEP 1: Fetch academy ID from coach ID
    LaunchedEffect(userId) {
        isFetchingAcademie = true
        try {
            val staffApi = RetrofitClient.getRetrofit(context).create(tn.esprit.dam.api.StaffApiService::class.java)
            val response = staffApi.getAcademyIdByCoachId(userId)
            if (response.isSuccessful && response.body() != null) {
                academieId = response.body()!!.id_academie
            } else {
                errorMessage = "Impossible de trouver votre académie. Code: ${response.code()}"
            }
        } catch (e: Exception) {
            errorMessage = "Erreur: ${e.message}"
        } finally {
            isFetchingAcademie = false
        }
    }

    // STEP 2: Once we have academieId, fetch players
    LaunchedEffect(academieId, categorie) {
        if (academieId != null) {
            fetchPlayers(context, academieId!!, categorie, true, 
                onResult = { starters = it }, 
                onState = { isLoading = it }, 
                onError = { errorMessage = it }
            )
            fetchPlayers(context, academieId!!, categorie, false, 
                onResult = { substitutes = it }, 
                onState = { isLoading = it }, 
                onError = { errorMessage = it }
            )
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0A0E27))
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Category Selection
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Category:", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Box {
                OutlinedButton(
                    onClick = { catMenuExpanded = true },
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = LimeAccent
                    )
                ) { 
                    Text(categorie.name)
                }
                DropdownMenu(
                    expanded = catMenuExpanded,
                    onDismissRequest = { catMenuExpanded = false }
                ) {
                    listOf(Categorie.KIDS, Categorie.YOUTH, Categorie.JUNIOR, Categorie.SENIOR).forEach { cat ->
                        DropdownMenuItem(
                            text = { Text(cat.name) },
                            onClick = {
                                categorie = cat
                                catMenuExpanded = false
                                // LaunchedEffect will automatically fetch when categorie changes
                            }
                        )
                    }
                }
            }
        }

        // Role Tabs (Starters / Substitutes)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            RoleTabButton(
                text = "Starters (${starters.size})",
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 }
            )
            RoleTabButton(
                text = "Substitutes (${substitutes.size})",
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 }
            )
        }

        // Swap message
        swapMessage?.let { msg ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (msg.startsWith("✓")) Color(0xFF065F46) else Color(0xFF991B1B)
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = msg,
                    color = Color.White,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        // Substitutes Preview (when viewing starters)
        if (selectedTab == 0 && substitutes.isNotEmpty()) {
            Column {
                Text(
                    "Substitutes (Tap to swap)",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF9CA3AF)
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    substitutes.take(4).forEach { player ->
                        PlayerBadge(
                            player = player,
                            color = Color(0xFF6B7280),
                            selected = (selectedAId == player._id || selectedBId == player._id),
                            onClick = { selectSwap(player._id) }
                        )
                    }
                }
            }
        }

        // Starters Preview (when viewing substitutes)
        if (selectedTab == 1 && starters.isNotEmpty()) {
            Column {
                Text(
                    "Starters (Tap to swap)",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF9CA3AF)
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    starters.take(4).forEach { player ->
                        PlayerBadge(
                            player = player,
                            color = LimeAccent,
                            selected = (selectedAId == player._id || selectedBId == player._id),
                            onClick = { selectSwap(player._id) }
                        )
                    }
                }
            }
        }

        // Formation Field
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(450.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E3A2B)),
            shape = RoundedCornerShape(20.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                when {
                    isLoading -> {
                        CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.Center),
                            color = LimeAccent
                        )
                    }
                    errorMessage != null -> {
                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                errorMessage!!,
                                color = Color(0xFFF87171),
                                modifier = Modifier.padding(16.dp)
                            )
                            Button(
                                onClick = {
                                    scope.launch {
                                        fetchPlayers(context, userId, categorie, selectedTab == 0, 
                                            onResult = { if (selectedTab == 0) starters = it else substitutes = it }, 
                                            onState = { isLoading = it }, 
                                            onError = { errorMessage = it }
                                        )
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = LimeAccent)
                            ) {
                                Text("Retry", color = Color.Black)
                            }
                        }
                    }
                    selectedTab == 0 && starters.isEmpty() -> {
                        Text(
                            "No starters yet\nAdd players to create your lineup",
                            color = Color(0xFF9CA3AF),
                            modifier = Modifier.align(Alignment.Center),
                            fontSize = 16.sp,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                    selectedTab == 1 && substitutes.isEmpty() -> {
                        Text(
                            "No substitutes yet",
                            color = Color(0xFF9CA3AF),
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                    selectedTab == 0 -> {
                        // Display formation for starters (6 players: GK, 2 DEF, 2 MID, 1 FWD)
                        if (starters.size >= 6) {
                            val gk = starters[0]
                            val defenders = starters.slice(1..2)
                            val midfielders = starters.slice(3..4)
                            val forward = starters[5]

                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.SpaceEvenly
                            ) {
                                // Forward
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    PlayerBadge(
                                        player = forward,
                                        color = Color(0xFFEF4444),
                                        selected = (selectedAId == forward._id || selectedBId == forward._id),
                                        onClick = { selectSwap(forward._id) }
                                    )
                                }

                                // Midfielders
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    midfielders.forEach { player ->
                                        PlayerBadge(
                                            player = player,
                                            color = Color(0xFF10B981),
                                            selected = (selectedAId == player._id || selectedBId == player._id),
                                            onClick = { selectSwap(player._id) }
                                        )
                                    }
                                }

                                // Defenders
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    defenders.forEach { player ->
                                        PlayerBadge(
                                            player = player,
                                            color = Color(0xFF3B82F6),
                                            selected = (selectedAId == player._id || selectedBId == player._id),
                                            onClick = { selectSwap(player._id) }
                                        )
                                    }
                                }

                                // Goalkeeper
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    PlayerBadge(
                                        player = gk,
                                        color = Color(0xFFFBBF24),
                                        selected = (selectedAId == gk._id || selectedBId == gk._id),
                                        onClick = { selectSwap(gk._id) }
                                    )
                                }
                            }
                        } else {
                            Text(
                                "Need at least 6 players for formation\nCurrent: ${starters.size}/6",
                                color = Color(0xFF9CA3AF),
                                modifier = Modifier.align(Alignment.Center),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                    else -> {
                        // Display substitutes as a grid
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            substitutes.chunked(3).forEach { row ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    row.forEach { player ->
                                        PlayerBadge(
                                            player = player,
                                            color = Color(0xFF6B7280),
                                            selected = (selectedAId == player._id || selectedBId == player._id),
                                            onClick = { selectSwap(player._id) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
    }
}

@Composable
fun RoleTabButton(text: String, selected: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected) LimeAccent else Color(0xFF1A1F3A),
            contentColor = if (selected) Color.Black else Color.White
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.height(48.dp)
    ) {
        Text(text, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun PlayerBadge(
    player: JoueurDto,
    color: Color,
    selected: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(color)
                .border(
                    width = if (selected) 4.dp else 2.dp,
                    color = Color.White,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Filled.Person,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(32.dp)
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = player.prenom ?: "Player",
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1
        )
    }
}

// Helper functions
private suspend fun fetchPlayers(
    context: android.content.Context,
    userId: String,
    categorie: Categorie,
    isStarters: Boolean,
    onResult: (List<JoueurDto>) -> Unit,
    onState: (Boolean) -> Unit,
    onError: (String?) -> Unit
) {
    onState(true)
    onError(null)
    try {
        val api = RetrofitClient.getRetrofit(context).create(EquipeApiService::class.java)
        val app = context.applicationContext as android.app.Application
        val repo = AuthRepository(app)
        val jwt = withContext(Dispatchers.IO) { repo.getToken() }
        val authHeader = "Bearer $jwt"
        
        val response = if (isStarters) {
            api.getStarters(userId, categorie.name, authHeader)
        } else {
            api.getSubstitutes(userId, categorie.name, authHeader)
        }

        if (response.isSuccessful) {
            onResult(response.body() ?: emptyList())
        } else {
            if (response.code() == 404) {
                onError("Team doesn't exist or not found")
            } else {
                onError("Error ${response.code()}: ${response.message()}")
            }
            onResult(emptyList())
        }
    } catch (e: Exception) {
        onError(e.message ?: "Unknown error")
        onResult(emptyList())
    } finally {
        onState(false)
    }
}

private suspend fun swapPlayers(
    context: android.content.Context,
    userId: String,
    idA: String,
    idB: String,
    categorie: Categorie,
    onState: (Boolean) -> Unit,
    onError: (String?) -> Unit,
    onSuccess: suspend () -> Unit
) {
    onState(true)
    onError(null)
    try {
        val api = RetrofitClient.getRetrofit(context).create(EquipeApiService::class.java)
        val app = context.applicationContext as android.app.Application
        val repo = AuthRepository(app)
        val jwt = withContext(Dispatchers.IO) { repo.getToken() }
        val authHeader = "Bearer $jwt"
        
        val body = mapOf(
            "idStarter" to idA,
            "idSubstitute" to idB,
            "categorie" to categorie.name
        )
        
        val response = api.toggleTitulaireRemplacent(userId, body, authHeader)
        if (response.isSuccessful) {
            onSuccess()
        } else {
            onError("Swap failed: ${response.code()}")
        }
    } catch (e: Exception) {
        onError(e.message ?: "Swap error")
    } finally {
        onState(false)
    }
}
