package tn.esprit.dam.screens

import android.util.Log
import androidx.compose.animation.*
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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import tn.esprit.dam.R
import tn.esprit.dam.ui.theme.*

// Color constants used in this screen
private val BackgroundColor = Color(0xFF0A0E27)

@Composable
fun EventDetailScreen(
    navController: NavHostController,
    coupeId: String
) {
    val context = LocalContext.current
    var coupe by remember { mutableStateOf<tn.esprit.dam.api.CoupeDto?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var currentUserId by remember { mutableStateOf<String?>(null) }
    var currentUserRole by remember { mutableStateOf("OWNER") }
    
    LaunchedEffect(coupeId) {
        try {
            val app = context.applicationContext as android.app.Application
            val repo = tn.esprit.dam.data.AuthRepository(app)
            val jwt = withContext(Dispatchers.IO) { repo.getToken() }
            
            // Get current user ID and role
            val user = withContext(Dispatchers.IO) { repo.getUser() }
            currentUserId = user?._id
            currentUserRole = user?.role ?: "OWNER"
            val api = tn.esprit.dam.data.RetrofitClient.getRetrofit(context)
                .create(tn.esprit.dam.api.TournamentApiService::class.java)
            
            val response = api.getCoupesWithAuth("Bearer $jwt")
            if (response.isSuccessful) {
                coupe = response.body()?.find { it._id == coupeId }
            }
            isLoading = false
        } catch (e: Exception) {
            Log.e("EventDetail", "Error loading coupe", e)
            isLoading = false
        }
    }
    
    if (isLoading) {
        Box(modifier = Modifier.fillMaxSize().background(BackgroundColor), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = LimeGreen)
        }
        return
    }
    
    if (coupe == null) {
        Box(modifier = Modifier.fillMaxSize().background(BackgroundColor), contentAlignment = Alignment.Center) {
            Text("Event not found", color = Color.White)
        }
        return
    }
    
    EventDetailContent(
        coupe = coupe!!, 
        navController = navController,
        currentUserId = currentUserId,
        currentUserRole = currentUserRole
    )
}

@Composable
fun EventDetailContent(
    coupe: tn.esprit.dam.api.CoupeDto, 
    navController: NavHostController,
    currentUserId: String?,
    currentUserRole: String = "OWNER"
) {
    val context = LocalContext.current
    var isJoining by remember { mutableStateOf(false) }
    var localCoupe by remember(coupe) { mutableStateOf(coupe) }
    val coroutineScope = rememberCoroutineScope()
    
    // Check if current user is a participant
    val isUserParticipant = remember(localCoupe, currentUserId) {
        currentUserId != null && localCoupe.participants.any { 
            participant ->
            when (participant) {
                is String -> participant == currentUserId
                is Map<*, *> -> (participant as? Map<String, Any>)?.get("_id") == currentUserId
                else -> false
            }
        }
    }
    
    // Join tournament function
    suspend fun joinTournament() {
        if (currentUserId == null || isJoining) return
        
        isJoining = true
        try {
            val app = context.applicationContext as android.app.Application
            val repo = tn.esprit.dam.data.AuthRepository(app)
            val jwt = withContext(Dispatchers.IO) { repo.getToken() }
            val api = tn.esprit.dam.data.RetrofitClient.getRetrofit(context)
                .create(tn.esprit.dam.api.TournamentApiService::class.java)
            
            val response = api.addParticipantWithAuth(
                coupeId = localCoupe._id,
                request = tn.esprit.dam.api.AddParticipantRequest(userId = currentUserId),
                authHeader = "Bearer $jwt"
            )
            
            if (response.isSuccessful) {
                // Refresh the coupe data to get updated participants
                val refreshResponse = api.getCoupesWithAuth("Bearer $jwt")
                if (refreshResponse.isSuccessful) {
                    localCoupe = refreshResponse.body()?.find { it._id == localCoupe._id } ?: localCoupe
                }
            } else {
                Log.e("EventDetail", "Failed to join tournament: ${response.code()}")
            }
        } catch (e: Exception) {
            Log.e("EventDetail", "Error joining tournament", e)
        } finally {
            isJoining = false
        }
    }
    Box(modifier = Modifier.fillMaxSize()) {
        // Background gradient - exact from CSS
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF1a1f3a),
                            Color(0xFF0a0e27)
                        ),
                        center = androidx.compose.ui.geometry.Offset(0.5f, 0.5f),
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
                    .background(LimeGreen.copy(alpha = 0.05f), CircleShape)
                    .blur(64.dp)
            )
            
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .size(256.dp)
                    .offset(x = (-50).dp, y = 50.dp)
                    .background(Purple.copy(alpha = 0.05f), CircleShape)
                    .blur(64.dp)
            )
        }
        
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // Hero Image Section with Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(320.dp)
            ) {
                // Stadium image
                Image(
                    painter = painterResource(id = if (localCoupe._id.hashCode() % 2 == 0) R.drawable.stade1 else R.drawable.stade2),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                
                // Gradient overlay
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color(0x800a0e27),
                                    BackgroundColor
                                )
                            )
                        )
                )
                
                // Header buttons
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 56.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = { navController.popBackStack() },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.Black.copy(alpha = 0.3f))
                            .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IconButton(
                            onClick = { /* Share */ },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.Black.copy(alpha = 0.3f))
                                .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = "Share",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        
                        IconButton(
                            onClick = { /* Bookmark */ },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.Black.copy(alpha = 0.3f))
                                .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                        ) {
                            Icon(
                                imageVector = Icons.Default.BookmarkBorder,
                                contentDescription = "Bookmark",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
                
                // Title overlay
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(24.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        // Category badge
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(LimeGreen, Cyan)
                                    )
                                )
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = localCoupe.categorie,
                                color = BackgroundColor,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                        
                        // HOT badge
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(Color.Black.copy(alpha = 0.3f))
                                .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(50))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(
                                    imageVector = Icons.Default.Bolt,
                                    contentDescription = null,
                                    tint = Orange,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = "HOT",
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Text(
                        text = localCoupe.tournamentName,
                        color = Color.White,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Black,
                        lineHeight = 36.sp
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Text(
                        text = listOfNotNull(localCoupe.id_organisateur.prenom, localCoupe.id_organisateur.nom).joinToString(" "),
                        color = Color(0xFFD1D5DB),
                        fontSize = 14.sp
                    )
                }
            }
            
            // Content
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .offset(y = (-24).dp)
            ) {
                // Quick Stats Grid
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatCard(
                        icon = Icons.Default.EmojiEvents,
                        label = "Prize Pool",
                        value = "$${localCoupe.prizePool ?: 0}",
                        gradient = listOf(Color(0xFFFBBF24), Color(0xFFF97316)),
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        icon = Icons.Default.Groups,
                        label = "Teams Joined",
                        value = "${localCoupe.participants.size}/${localCoupe.maxParticipants}",
                        gradient = listOf(Cyan, Color(0xFF3B82F6)),
                        modifier = Modifier.weight(1f)
                    )
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatCard(
                        icon = Icons.Default.FitnessCenter,
                        label = "Format",
                        value = localCoupe.type,
                        gradient = listOf(Purple, Color(0xFFEC4899)),
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        icon = Icons.Default.EmojiEvents,
                        label = "Category",
                        value = localCoupe.categorie,
                        gradient = listOf(LimeGreen, Color(0xFF22C55E)),
                        modifier = Modifier.weight(1f)
                    )
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Tournament Action Buttons
                val isOwner = currentUserId == localCoupe.id_organisateur._id
                val isFull = localCoupe.participants.size == localCoupe.maxParticipants
                val bracketGenerated = localCoupe.isBracketGenerated ?: false
                
                // Show Manage button if owner, full, bracket not generated, AND user is OWNER role
                if (isOwner && isFull && !bracketGenerated && currentUserRole == "OWNER") {
                    androidx.compose.material3.Button(
                        onClick = {
                            navController.navigate("TournamentManageScreen/${localCoupe._id}")
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(64.dp),
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                            containerColor = Color.Transparent
                        ),
                        contentPadding = PaddingValues(0.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(LimeGreen, Cyan)
                                    ),
                                    RoundedCornerShape(16.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.Settings,
                                    contentDescription = null,
                                    tint = BackgroundColor
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    "Manage Tournament",
                                    color = BackgroundColor,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }
                
                // Show View Bracket button if bracket is generated
                if (bracketGenerated) {
                    androidx.compose.material3.Button(
                        onClick = {
                            navController.navigate("TournamentBracketScreen/${localCoupe._id}")
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(64.dp),
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                            containerColor = Color.Transparent
                        ),
                        contentPadding = PaddingValues(0.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(Purple, Color(0xFFEC4899))
                                    ),
                                    RoundedCornerShape(16.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.AccountTree,
                                    contentDescription = null,
                                    tint = Color.White
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    "View Tournament Bracket",
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Event Details Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color.Black.copy(alpha = 0.3f))
                        .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(24.dp))
                        .padding(24.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = LimeGreen,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Event Details",
                                color = Color.White,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        DetailRow(
                            icon = Icons.Default.CalendarToday,
                            iconColor = LimeGreen,
                            label = "Date & Time",
                            value = localCoupe.date.take(10),
                            subtitle = localCoupe.time
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        DetailRow(
                            icon = Icons.Default.LocationOn,
                            iconColor = Cyan,
                            label = "Location",
                            value = localCoupe.stadium,
                            subtitle = "Stadium Address"
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        DetailRow(
                            icon = Icons.Default.AttachMoney,
                            iconColor = Purple,
                            label = "Entry Fee",
                            value = "$${localCoupe.entryFee ?: 0}",
                            subtitle = null
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // About Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color.Black.copy(alpha = 0.3f))
                        .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(24.dp))
                        .padding(24.dp)
                ) {
                    Column {
                        Text(
                            text = "About",
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black
                        )
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        Text(
                            text = "Join us for the most exciting youth tournament of the year! Compete against the best teams, showcase your talent, and win amazing prizes.",
                            color = Color(0xFFD1D5DB),
                            fontSize = 14.sp,
                            lineHeight = 22.sp
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Tournament Rules
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color.Black.copy(alpha = 0.3f))
                        .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(24.dp))
                        .padding(24.dp)
                ) {
                    Column {
                        Text(
                            text = "Tournament Rules",
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        listOf(
                            "Teams must arrive 30 minutes before match time",
                            "Maximum 18 players per team roster",
                            "Each match is 2x30 minutes with 10 min halftime",
                            "Yellow/Red card rules apply as per FIFA standards"
                        ).forEachIndexed { index, rule ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.padding(bottom = if (index < 3) 12.dp else 0.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(LimeGreen.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${index + 1}",
                                        color = LimeGreen,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                
                                Text(
                                    text = rule,
                                    color = Color(0xFFD1D5DB),
                                    fontSize = 14.sp,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Teams Registered Progress
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.Black.copy(alpha = 0.3f))
                        .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
                        .padding(20.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Teams Registered",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${localCoupe.participants.size}/${localCoupe.maxParticipants}",
                                color = LimeGreen,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        // Progress bar
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(12.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color.White.copy(alpha = 0.1f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth((localCoupe.participants.size.toFloat() / localCoupe.maxParticipants.toFloat()).coerceIn(0f, 1f))
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(
                                        Brush.linearGradient(
                                            colors = listOf(LimeGreen, Cyan)
                                        )
                                    )
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Text(
                            text = "${localCoupe.maxParticipants - localCoupe.participants.size} spots remaining",
                            color = Color(0xFF9CA3AF),
                            fontSize = 12.sp,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(100.dp)) // Space for button
            }
        }
        
        // Fixed Bottom Button - Only visible for OWNER role
        if (currentUserRole == "OWNER") {
            Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Color.Black.copy(alpha = 0.3f))
                .border(
                    width = 1.dp,
                    color = Color.White.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(topStart = 0.dp, topEnd = 0.dp)
                )
                .padding(24.dp)
        ) {
            Button(
                onClick = { 
                    if (!isUserParticipant && !isJoining) {
                        coroutineScope.launch {
                            joinTournament()
                        }
                    }
                },
                enabled = !isUserParticipant && !isJoining,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .shadow(
                        elevation = 0.dp,
                        shape = RoundedCornerShape(16.dp),
                        ambientColor = if (isUserParticipant) Color.Gray.copy(alpha = 0.2f) else LimeGreen.copy(alpha = 0.3f),
                        spotColor = if (isUserParticipant) Color.Gray.copy(alpha = 0.2f) else LimeGreen.copy(alpha = 0.3f)
                    ),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                shape = RoundedCornerShape(16.dp),
                contentPadding = PaddingValues(0.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            if (isUserParticipant) {
                                Brush.linearGradient(
                                    colors = listOf(
                                        Color(0xFF6B7280),
                                        Color(0xFF4B5563)
                                    )
                                )
                            } else {
                                Brush.linearGradient(
                                    colors = listOf(LimeGreen, Cyan)
                                )
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isJoining) {
                        CircularProgressIndicator(
                            color = BackgroundColor,
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 3.dp
                        )
                    } else {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (isUserParticipant) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Text(
                                text = if (isUserParticipant) "Joined" else "Join Tournament • $${localCoupe.entryFee ?: 0}",
                                color = if (isUserParticipant) Color.White else BackgroundColor,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }
            }
            }
        }
    }
}

@Composable
fun StatCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    gradient: List<Color>,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color.Black.copy(alpha = 0.3f))
            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .shadow(
                        elevation = 0.dp,
                        shape = RoundedCornerShape(12.dp),
                        ambientColor = gradient[0].copy(alpha = 0.3f),
                        spotColor = gradient[0].copy(alpha = 0.3f)
                    )
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.linearGradient(colors = gradient)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Text(
                text = label,
                color = Color(0xFF9CA3AF),
                fontSize = 12.sp
            )
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Text(
                text = value,
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Black
            )
        }
    }
}

@Composable
fun DetailRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconColor: Color,
    label: String,
    value: String,
    subtitle: String?
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(iconColor.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(20.dp)
            )
        }
        
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                color = Color(0xFF9CA3AF),
                fontSize = 12.sp
            )
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Text(
                text = value,
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            
            if (subtitle != null) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    color = Color(0xFFD1D5DB),
                    fontSize = 14.sp
                )
            }
        }
    }
}
