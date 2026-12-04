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
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import tn.esprit.dam.api.CoupeDto
import tn.esprit.dam.api.TournamentApiService
import tn.esprit.dam.api.TournamentBracketApiService
import tn.esprit.dam.data.AuthRepository
import tn.esprit.dam.data.RetrofitClient
import tn.esprit.dam.ui.theme.*

private val BackgroundColor = Color(0xFF0A0E27)
private val CardBackground = Color(0xFF1A1F3A)
private val BorderColor = Color.White.copy(alpha = 0.1f)
private val TextSecondary = Color(0xFF8B92B0)

@Composable
fun TournamentManageScreen(
    navController: NavHostController,
    coupeId: String
) {
    val context = LocalContext.current
    var coupe by remember { mutableStateOf<CoupeDto?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var isGenerating by remember { mutableStateOf(false) }
    var participantNames by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    
    LaunchedEffect(coupeId) {
        try {
            val app = context.applicationContext as android.app.Application
            val repo = AuthRepository(app)
            val jwt = withContext(Dispatchers.IO) { repo.getToken() }
            
            val api = RetrofitClient.getRetrofit(context).create(TournamentApiService::class.java)
            val response = api.getCoupesWithAuth("Bearer $jwt")
            
            if (response.isSuccessful) {
                coupe = response.body()?.find { it._id == coupeId }
                
                // Fetch participant names (participants are User IDs)
                coupe?.participants?.let { participantIds ->
                    val names = mutableMapOf<String, String>()
                    participantIds.forEach { participantId ->
                        try {
                            // Participant is either a string ID or an object with _id
                            val userId = when (participantId) {
                                is String -> participantId
                                else -> (participantId as? Map<*, *>)?.get("_id")?.toString() ?: participantId.toString()
                            }
                            
                            val userResponse = api.getUserByIdWithAuth(userId, "Bearer $jwt")
                            if (userResponse.isSuccessful) {
                                val user = userResponse.body()
                                val name = "${user?.prenom ?: ""} ${user?.nom ?: ""}".trim()
                                names[userId] = name.ifEmpty { "User $userId" }
                            }
                        } catch (e: Exception) {
                            android.util.Log.e("TournamentManage", "Error fetching user: ${e.message}")
                        }
                    }
                    participantNames = names
                }
            }
            isLoading = false
        } catch (e: Exception) {
            android.util.Log.e("TournamentManage", "Error: ${e.message}")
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
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = LimeGreen)
            }
        } else if (coupe == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Tournament not found", color = Color.White)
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
                            "Manage Tournament",
                            color = Color.White,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            coupe!!.nom,
                            color = TextSecondary,
                            fontSize = 14.sp
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(32.dp))
                
                // Status Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(CardBackground)
                        .border(1.dp, BorderColor, RoundedCornerShape(24.dp))
                        .padding(24.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    "Teams Registered",
                                    color = TextSecondary,
                                    fontSize = 14.sp
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    "${coupe!!.participants.size}/${coupe!!.maxParticipants}",
                                    color = Color.White,
                                    fontSize = 32.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                            
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(LimeGreen)
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    "FULL - Ready!",
                                    color = BackgroundColor,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        
                        Spacer(Modifier.height(16.dp))
                        
                        LinearProgressIndicator(
                            progress = coupe!!.participants.size.toFloat() / coupe!!.maxParticipants,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = LimeGreen,
                            trackColor = Color.White.copy(alpha = 0.1f)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Registered Teams
                Text(
                    "Registered Teams",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                coupe!!.participants.forEachIndexed { index, participant ->
                    val participantId = when (participant) {
                        is String -> participant
                        else -> (participant as? Map<*, *>)?.get("_id")?.toString() ?: participant.toString()
                    }
                    val participantName = participantNames[participantId] ?: "Loading..."
                    ParticipantCard(participantName = participantName, seedNumber = index + 1)
                }
                
                Spacer(modifier = Modifier.height(32.dp))
                
                // Generate Bracket Button
                if (!coupe!!.isBracketGenerated) {
                    Button(
                        onClick = {
                            isGenerating = true
                            kotlinx.coroutines.GlobalScope.launch {
                                try {
                                    val app = context.applicationContext as android.app.Application
                                    val repo = AuthRepository(app)
                                    val jwt = withContext(Dispatchers.IO) { repo.getToken() }
                                    val bracketApi = RetrofitClient.getRetrofit(context)
                                        .create(TournamentBracketApiService::class.java)
                                    
                                    val response = bracketApi.generateBracket(coupeId, "Bearer $jwt")
                                    
                                    withContext(Dispatchers.Main) {
                                        if (response.isSuccessful) {
                                            navController.navigate("TournamentBracketScreen/$coupeId") {
                                                popUpTo("TournamentManageScreen/$coupeId") { inclusive = true }
                                            }
                                        } else {
                                            android.util.Log.e("Generate", "Failed: ${response.code()}")
                                        }
                                        isGenerating = false
                                    }
                                } catch (e: Exception) {
                                    withContext(Dispatchers.Main) {
                                        android.util.Log.e("Generate", "Error: ${e.message}")
                                        isGenerating = false
                                    }
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp)
                            .height(64.dp),
                        enabled = !isGenerating && !coupe!!.isBracketGenerated,
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        contentPadding = PaddingValues(0.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .then(
                                    if (isGenerating) {
                                        Modifier.background(Color.Gray, RoundedCornerShape(16.dp))
                                    } else {
                                        Modifier.background(
                                            Brush.linearGradient(colors = listOf(LimeGreen, Cyan)),
                                            RoundedCornerShape(16.dp)
                                        )
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isGenerating) {
                                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                            } else {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.AccountTree,
                                        contentDescription = null,
                                        tint = BackgroundColor
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        "Generate Matches",
                                        color = BackgroundColor,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFF10B981).copy(alpha = 0.2f))
                            .border(1.dp, Color(0xFF10B981), RoundedCornerShape(16.dp))
                            .padding(20.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = LimeGreen,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                "Bracket Generated - View in Tournament Bracket",
                                color = Color.White,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(48.dp))
            }
        }
    }
}

@Composable
fun ParticipantCard(participantName: String, seedNumber: Int) {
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
                    .size(48.dp)
                    .background(
                        Brush.linearGradient(listOf(LimeGreen, Cyan)),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "#$seedNumber",
                    color = BackgroundColor,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black
                )
            }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    participantName,
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    "Seed #$seedNumber",
                    color = TextSecondary,
                    fontSize = 12.sp
                )
            }
            Icon(
                Icons.Default.CheckCircle,
                contentDescription = null,
                tint = LimeGreen,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
