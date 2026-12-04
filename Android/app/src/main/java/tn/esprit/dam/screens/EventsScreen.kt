package tn.esprit.dam.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import tn.esprit.dam.R
import tn.esprit.dam.components.HomeBottomNavigationBar
import tn.esprit.dam.ui.theme.*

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

data class TournamentEvent(
    val _id: String,
    val id: Int,
    val title: String,
    val host: String,
    val date: String,
    val time: String,
    val location: String,
    val teams: Int,
    val maxTeams: Int,
    val category: String,
    val status: String,
    val gradient: List<Color>,
    val image: Int
)

@Composable
fun EventsScreen(navController: NavHostController) {
    val context = LocalContext.current
    var activeTab by remember { mutableStateOf("all") }
    var searchQuery by remember { mutableStateOf("") }
    var events by remember { mutableStateOf<List<TournamentEvent>>(emptyList()) }
    var featuredEvents by remember { mutableStateOf<List<TournamentEvent>>(emptyList()) } // For ARBITRE referee matches
    var userRole by remember { mutableStateOf("OWNER") }
    var isLoading by remember { mutableStateOf(true) }
    
    // Fetch events from backend
    LaunchedEffect(Unit) {
        try {
            val app = context.applicationContext as android.app.Application
            val repo = tn.esprit.dam.data.AuthRepository(app)
            val user = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { repo.getUser() }
            val currentUserId = user?._id ?: ""
            userRole = user?.role ?: "OWNER"
            android.util.Log.d("EventsScreen", "User role from backend: ${user?.role}, userRole state: $userRole")
            
            val jwt = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { repo.getToken() }
            val api = tn.esprit.dam.data.RetrofitClient.getRetrofit(context).create(tn.esprit.dam.api.TournamentApiService::class.java)
            val response = api.getCoupesWithAuth("Bearer $jwt")
            
            if (response.isSuccessful) {
                val coupes = response.body() ?: emptyList()
                
                // Split events based on user role
                if (userRole == "ARBITRE") {
                    android.util.Log.d("EventsScreen", "Filtering for ARBITRE: $currentUserId")
                    android.util.Log.d("EventsScreen", "Total coupes: ${coupes.size}")
                    
                    // For ARBITRE: Split into referee matches (featured) and other tournaments (all)
                    val refereeCoupes = coupes.filter { coupe ->
                        android.util.Log.d("EventsScreen", "Checking coupe: ${coupe.tournamentName}, referee array: ${coupe.referee}")
                        
                        val isReferee = coupe.referee.any { refereeId ->
                            val extractedId = when (refereeId) {
                                is String -> {
                                    android.util.Log.d("EventsScreen", "Referee is String: $refereeId")
                                    refereeId
                                }
                                is Map<*, *> -> {
                                    val id = (refereeId["_id"] as? String) ?: (refereeId["\$oid"] as? String) ?: refereeId.toString()
                                    android.util.Log.d("EventsScreen", "Referee is Map, extracted ID: $id")
                                    id
                                }
                                else -> {
                                    val id = refereeId.toString()
                                    android.util.Log.d("EventsScreen", "Referee is other type, toString: $id")
                                    id
                                }
                            }
                            val matches = extractedId == currentUserId
                            android.util.Log.d("EventsScreen", "Comparing $extractedId == $currentUserId: $matches")
                            matches
                        }
                        android.util.Log.d("EventsScreen", "Is referee in ${coupe.tournamentName}? $isReferee")
                        isReferee
                    }
                    
                    android.util.Log.d("EventsScreen", "Referee coupes count: ${refereeCoupes.size}")
                    
                    val otherCoupes = coupes.filter { coupe ->
                        !coupe.referee.any { refereeId ->
                            val extractedId = when (refereeId) {
                                is String -> refereeId
                                is Map<*, *> -> (refereeId["_id"] as? String) ?: (refereeId["\$oid"] as? String) ?: refereeId.toString()
                                else -> refereeId.toString()
                            }
                            extractedId == currentUserId
                        }
                    }
                    
                    // Featured: Tournaments where they are referee
                    featuredEvents = refereeCoupes.mapIndexed { index, coupe ->
                        val fillPercentage = coupe.participants.size.toFloat() / coupe.maxParticipants.toFloat()
                        val status = when {
                            fillPercentage > 0.9 -> "hot"
                            fillPercentage > 0.7 -> "trending"
                            index < 2 -> "new"
                            else -> "filling"
                        }
                        val gradient = when (index % 4) {
                            0 -> listOf(Purple, Color(0xFF673AB7))
                            1 -> listOf(Color(0xFF2196F3), Cyan)
                            2 -> listOf(Orange, Red)
                            else -> listOf(LimeGreen, Color(0xFF4CAF50))
                        }
                        TournamentEvent(
                            _id = coupe._id,
                            id = index + 1,
                            title = coupe.tournamentName,
                            host = listOfNotNull(coupe.id_organisateur.prenom, coupe.id_organisateur.nom).joinToString(" "),
                            date = coupe.date.take(10),
                            time = coupe.time,
                            location = coupe.stadium,
                            teams = coupe.participants.size,
                            maxTeams = coupe.maxParticipants,
                            category = coupe.categorie,
                            status = status,
                            gradient = gradient,
                            image = getEventImage(index)
                        )
                    }
                    
                    // All: Tournaments where they are NOT referee
                    events = otherCoupes.mapIndexed { index, coupe ->
                        val fillPercentage = coupe.participants.size.toFloat() / coupe.maxParticipants.toFloat()
                        val status = when {
                            fillPercentage > 0.9 -> "hot"
                            fillPercentage > 0.7 -> "trending"
                            index < 2 -> "new"
                            else -> "filling"
                        }
                        val gradient = when (index % 4) {
                            0 -> listOf(Purple, Color(0xFF673AB7))
                            1 -> listOf(Color(0xFF2196F3), Cyan)
                            2 -> listOf(Orange, Red)
                            else -> listOf(LimeGreen, Color(0xFF4CAF50))
                        }
                        TournamentEvent(
                            _id = coupe._id,
                            id = index + 1,
                            title = coupe.tournamentName,
                            host = listOfNotNull(coupe.id_organisateur.prenom, coupe.id_organisateur.nom).joinToString(" "),
                            date = coupe.date.take(10),
                            time = coupe.time,
                            location = coupe.stadium,
                            teams = coupe.participants.size,
                            maxTeams = coupe.maxParticipants,
                            category = coupe.categorie,
                            status = status,
                            gradient = gradient,
                            image = if (index % 2 == 0) R.drawable.stade1 else R.drawable.stade2
                        )
                    }
                } else {
                    // For OWNER: All tournaments in events, featured is first one
                    events = coupes.mapIndexed { index, coupe ->
                    val fillPercentage = coupe.participants.size.toFloat() / coupe.maxParticipants.toFloat()
                    val status = when {
                        fillPercentage > 0.9 -> "hot"
                        fillPercentage > 0.7 -> "trending"
                        index < 2 -> "new"
                        else -> "filling"
                    }
                    val gradient = when (index % 4) {
                        0 -> listOf(Purple, Color(0xFF673AB7))
                        1 -> listOf(Color(0xFF2196F3), Cyan)
                        2 -> listOf(Orange, Red)
                        else -> listOf(LimeGreen, Color(0xFF4CAF50))
                    }
                    TournamentEvent(
                        _id = coupe._id,
                        id = index + 1,
                        title = coupe.tournamentName,
                        host = listOfNotNull(coupe.id_organisateur.prenom, coupe.id_organisateur.nom).joinToString(" "),
                        date = coupe.date.take(10),
                        time = coupe.time,
                        location = coupe.stadium,
                        teams = coupe.participants.size,
                        maxTeams = coupe.maxParticipants,
                        category = coupe.categorie,
                        status = status,
                        gradient = gradient,
                        image = getEventImage(index)
                    )
                }
                }
            }
            isLoading = false
        } catch (e: Exception) {
            isLoading = false
        }
    }
    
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
        
        // Floating animated background blobs - exact CSS: purple-400/5 and cyan-400/5 with blur-3xl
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
        
        Scaffold(
            containerColor = Color.Transparent,
            bottomBar = { HomeBottomNavigationBar(navController = navController) }
        ) { paddingValues ->
            EventsContent(
                paddingValues = paddingValues,
                activeTab = activeTab,
                searchQuery = searchQuery,
                onTabChange = { activeTab = it },
                onSearchChange = { searchQuery = it },
                events = events,
                featuredEvents = featuredEvents,
                userRole = userRole,
                isLoading = isLoading,
                onCreateClick = { navController.navigate("TournamentCreateForumScreen") },
                onEventClick = { event -> navController.navigate("EventDetailScreen/${event._id}") }
            )
        }
    }
}

@Composable
fun EventsContent(
    paddingValues: PaddingValues,
    activeTab: String,
    searchQuery: String,
    onTabChange: (String) -> Unit,
    onSearchChange: (String) -> Unit,
    events: List<TournamentEvent>,
    featuredEvents: List<TournamentEvent> = emptyList(),
    userRole: String = "OWNER",
    isLoading: Boolean,
    onCreateClick: () -> Unit,
    onEventClick: (TournamentEvent) -> Unit
) {
    val eventCounts = mapOf(
        "all" to 28,
        "myEvents" to 12,
        "ongoing" to 8,
        "upcoming" to 15
    )
    
    val tabs = listOf(
        "all" to "All",
        "myEvents" to "My Events",
        "ongoing" to "Live",
        "upcoming" to "Upcoming"
    )
    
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
                    text = "Tournaments",
                    color = Color.White,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Black
                )
                Text(
                    text = "Discover & join events",
                    color = Color(0xFF8B92B0),
                    fontSize = 14.sp
                )
            }
            
            // Create button - exact CSS: from-lime-400 to-cyan-400 gradient with shadow-neon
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
                    )
                    .clickable(onClick = onCreateClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Create",
                    tint = BackgroundColor,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Search Bar - glass-dark effect
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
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
                    onValueChange = onSearchChange,
                    modifier = Modifier.weight(1f),
                    textStyle = LocalTextStyle.current.copy(
                        color = Color.White,
                        fontSize = 14.sp
                    ),
                    decorationBox = { innerTextField ->
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = "Search tournaments...",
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
        
        // Tabs - exact CSS styling
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 24.dp)
        ) {
            items(tabs) { (id, label) ->
                val isActive = id == activeTab
                val count = eventCounts[id] ?: 0
                
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            if (isActive) {
                                Brush.linearGradient(
                                    colors = listOf(LimeAccent, CyanAccent)
                                )
                            } else {
                                Brush.linearGradient(
                                    colors = listOf(Color.Black.copy(alpha = 0.3f), Color.Black.copy(alpha = 0.3f))
                                )
                            }
                        )
                        .then(
                            if (isActive) {
                                Modifier.shadow(
                                    elevation = 0.dp,
                                    shape = RoundedCornerShape(16.dp),
                                    ambientColor = LimeAccent.copy(alpha = 0.3f),
                                    spotColor = LimeAccent.copy(alpha = 0.3f)
                                )
                            } else {
                                Modifier.border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
                            }
                        )
                        .clickable { onTabChange(id) }
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = label,
                            color = if (isActive) BackgroundColor else Color(0xFF8B92B0),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "($count)",
                            color = if (isActive) BackgroundColor.copy(alpha = 0.7f) else Color(0xFF6B7280),
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Featured Section
        Column(modifier = Modifier.padding(horizontal = 24.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Whatshot,
                    contentDescription = null,
                    tint = OrangeAccent,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Featured",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            
            
            // Show loading, empty, or content
            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxWidth().height(300.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = LimeGreen)
                }
            } else if (events.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxWidth().height(300.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.EventBusy,
                            contentDescription = null,
                            tint = Color(0xFF8B92B0),
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "No tournaments available",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Check back later",
                            color = Color(0xFF8B92B0),
                            fontSize = 14.sp
                        )
                    }
                }
            } else {
                // For ARBITRE: Show their referee matches in featured
                // For OWNER: Show first event
                val displayEvents = if (userRole == "ARBITRE") featuredEvents else events
                
                if (displayEvents.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxWidth().height(300.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.EventBusy,
                                contentDescription = null,
                                tint = Color(0xFF8B92B0),
                                modifier = Modifier.size(64.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = if (userRole == "ARBITRE") "No referee assignments" else "No tournaments available",
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Check back later",
                                color = Color(0xFF8B92B0),
                                fontSize = 14.sp
                            )
                        }
                    }
                } else {
                    // For ARBITRE: Display ALL referee matches as featured cards
                    // For OWNER: Display just first event
                    if (userRole == "ARBITRE") {
                        // Show all referee matches with spacing
                        android.util.Log.d("EventsScreen", "UI: Displaying ${displayEvents.size} featured cards for ARBITRE")
                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            displayEvents.forEachIndexed { index, featuredEvent ->
                                android.util.Log.d("EventsScreen", "UI: Rendering card $index: ${featuredEvent.title}")
                                FeaturedEventCard(event = featuredEvent, onClick = { onEventClick(featuredEvent) })
                            }
                        }
                    } else {
                        // OWNER: Just show first one
                        displayEvents.firstOrNull()?.let { featuredEvent ->
                            FeaturedEventCard(event = featuredEvent, onClick = { onEventClick(featuredEvent) })
                        }
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(28.dp))
        
        // All Tournaments Section
        Column(modifier = Modifier.padding(horizontal = 24.dp)) {
            Text(
                text = "All Tournaments",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            
            events.drop(1).forEach { event ->
                TournamentCard(event = event, onClick = { onEventClick(event) })
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun FeaturedEventCard(event: TournamentEvent, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(224.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(Color.Black.copy(alpha = 0.3f))
            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
    ) {
        // Background Image
        Image(
            painter = painterResource(id = event.image),
            contentDescription = event.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        
        // Gradient overlay - exact from CSS
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            BackgroundColor.copy(alpha = 0f),
                            BackgroundColor.copy(alpha = 0.7f),
                            BackgroundColor
                        )
                    )
                )
        )
        
        // HOT Badge - exact CSS: from-orange-500 to-red-500 with shadow-neon-pink
        if (event.status == "hot") {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
                    .shadow(
                        elevation = 0.dp,
                        shape = RoundedCornerShape(20.dp),
                        ambientColor = Color(0xFFFF6B9D).copy(alpha = 0.3f),
                        spotColor = Color(0xFFFF6B9D).copy(alpha = 0.3f)
                    )
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(OrangeAccent, RedAccent)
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
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "HOT",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        
        // Category Badge - glass-dark
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(16.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Color.Black.copy(alpha = 0.3f))
                .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(20.dp))
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Text(
                text = event.category,
                color = LimeAccent,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
        
        // Bottom content
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(20.dp)
        ) {
            Text(
                text = event.title,
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Black
            )
            Text(
                text = event.host,
                color = Color(0xFFD1D5DB),
                fontSize = 14.sp,
                modifier = Modifier.padding(top = 8.dp, bottom = 12.dp)
            )
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.CalendarToday,
                            contentDescription = null,
                            tint = LimeAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${event.date} • ${event.time}",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = CyanAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = event.location,
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(LimeAccent.copy(alpha = 0.2f))
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "${event.teams}/${event.maxTeams}",
                            color = LimeAccent,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Group,
                            contentDescription = null,
                            tint = Color(0xFF8B92B0),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Teams",
                            color = Color(0xFF8B92B0),
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TournamentCard(event: TournamentEvent, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Color.Black.copy(alpha = 0.3f))
            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .padding(20.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            // Image with status indicator
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(RoundedCornerShape(16.dp))
            ) {
                Image(
                    painter = painterResource(id = event.image),
                    contentDescription = event.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.5f))
                            )
                        )
                )
                
                // Status icons
                when (event.status) {
                    "trending" -> {
                        Icon(
                            imageVector = Icons.Default.TrendingUp,
                            contentDescription = "Trending",
                            tint = LimeAccent,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(8.dp)
                                .size(16.dp)
                        )
                    }
                    "new" -> {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "New",
                            tint = CyanAccent,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(8.dp)
                                .size(16.dp)
                        )
                    }
                }
            }
            
            // Content
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = event.title,
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = event.host,
                            color = Color(0xFF8B92B0),
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(Brush.linearGradient(event.gradient))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = event.category,
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AccessTime,
                            contentDescription = null,
                            tint = Color(0xFF8B92B0),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${event.date} • ${event.time}",
                            color = Color(0xFFD1D5DB),
                            fontSize = 12.sp
                        )
                    }
                    
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = Color(0xFF8B92B0),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = event.location,
                            color = Color(0xFFD1D5DB),
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Group,
                            contentDescription = null,
                            tint = LimeAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${event.teams}/${event.maxTeams}",
                            color = LimeAccent,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "teams",
                            color = Color(0xFF6B7280),
                            fontSize = 12.sp
                        )
                    }
                    
                    // Progress bar
                    Box(
                        modifier = Modifier
                            .width(80.dp)
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(Color.White.copy(alpha = 0.1f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(event.teams.toFloat() / event.maxTeams.toFloat())
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(LimeAccent, CyanAccent)
                                    )
                                )
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0E27)
@Composable
fun EventsScreenPreview() {
    DAMTheme(darkTheme = true) {
        EventsScreen(navController = rememberNavController())
    }
}
