package tn.esprit.dam.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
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
import coil.compose.SubcomposeAsyncImage
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import tn.esprit.dam.R
import tn.esprit.dam.api.post.PostDto
import tn.esprit.dam.api.post.RisingStarDto
import tn.esprit.dam.components.HomeBottomNavigationBar
import tn.esprit.dam.components.UserAvatar
import tn.esprit.dam.ui.theme.*

private val BackgroundColor = Color(0xFF0A0E27)
private val BackgroundGradientEnd = Color(0xFF1A1F3A)

@Composable
fun SocialScreen(navController: NavHostController) {
    val context = LocalContext.current
    var activeTab by remember { mutableStateOf("Feed") }
    var posts by remember { mutableStateOf<List<PostDto>>(emptyList()) }
    var risingStars by remember { mutableStateOf<List<RisingStarDto>>(emptyList()) }
    var sectionTitle by remember { mutableStateOf("Rising Stars") }
    var isLoading by remember { mutableStateOf(true) }
    var userRole by remember { mutableStateOf<String?>(null) }
    var staffIds by remember { mutableStateOf<Set<String>>(emptySet()) } // IDs of staff members for filtering
    val coroutineScope = rememberCoroutineScope()
    
    // Fetch data
    LaunchedEffect(Unit) {
        try {
            val app = context.applicationContext as android.app.Application
            val repo = tn.esprit.dam.data.AuthRepository(app)
            val jwt = withContext(Dispatchers.IO) { repo.getToken() }
            val me = withContext(Dispatchers.IO) { repo.getUser() }
            userRole = me?.role
            
            val postApi = tn.esprit.dam.data.RetrofitClient.getRetrofit(context)
                .create(tn.esprit.dam.api.post.PostApiService::class.java)
                
            val staffApi = tn.esprit.dam.data.RetrofitClient.getRetrofit(context)
                .create(tn.esprit.dam.api.StaffApiService::class.java)
            
            // Fetch posts
            val feedResponse = postApi.getFeed(1, 20, "Bearer $jwt")

            // Fetch sidebar content (Stars or Colleagues) AND staff IDs for Team tab filtering
            if (me?.role == "ARBITRE" || me?.role == "COACH") {
                 try {
                     val staffResponse = staffApi.getMyStaff("Bearer $jwt")
                     if (staffResponse.isSuccessful) {
                         val staffBody = staffResponse.body()
                         val allArbitres = staffBody?.id_arbitres ?: emptyList()
                         val allCoaches = staffBody?.id_coaches ?: emptyList()
                         val allStaffMembers = allArbitres + allCoaches
                         
                         // Collect staff IDs for Team tab filtering (exclude self)
                         staffIds = allStaffMembers.mapNotNull { it._id }.filter { it != me._id }.toSet()
                         
                         // Filter out myself and map to RisingStarDto for UI reuse
                         val colleagues = allStaffMembers
                             .filter { it._id != me._id }
                             .map { user ->
                                 RisingStarDto(
                                     _id = user._id ?: "",
                                     nom = user.nom,
                                     prenom = user.prenom,
                                     picture = user.avatar,
                                     rating = user.rating,
                                     poste = user.role
                                 )
                             }
                         risingStars = colleagues
                         sectionTitle = "My Team"
                     }
                 } catch (e: Exception) {
                     // Fallback to rising stars if staff fetch fails
                     val starsResponse = postApi.getRisingStars(10, "Bearer $jwt")
                     if (starsResponse.isSuccessful) {
                         risingStars = starsResponse.body() ?: emptyList()
                         sectionTitle = "Rising Stars"
                     }
                 }
            } else if (me?.role == "OWNER") {
                // OWNER: Fetch staff members to show their posts in Team tab
                try {
                    val academyId = me.id_academie
                    if (academyId != null) {
                        // These return List directly, not Response
                        val arbitres = try {
                            staffApi.getArbitres(academyId)
                        } catch (e: Exception) {
                            android.util.Log.e("SocialScreen", "Error fetching arbitres", e)
                            emptyList()
                        }
                        
                        val coaches = try {
                            staffApi.getCoachs(academyId)
                        } catch (e: Exception) {
                            android.util.Log.e("SocialScreen", "Error fetching coaches", e)
                            emptyList()
                        }
                        
                        // Collect staff IDs for Team tab filtering
                        staffIds = (arbitres.map { it.id } + coaches.map { it.id }).toSet()
                    }
                } catch (e: Exception) {
                    android.util.Log.e("SocialScreen", "Error fetching owner staff", e)
                }
                
                // Rising stars for sidebar
                val starsResponse = postApi.getRisingStars(10, "Bearer $jwt")
                if (starsResponse.isSuccessful) {
                    risingStars = starsResponse.body() ?: emptyList()
                    sectionTitle = "Rising Stars"
                }
            } else {
                // JOUEUR: Just show rising stars
                val starsResponse = postApi.getRisingStars(10, "Bearer $jwt")
                if (starsResponse.isSuccessful) {
                    risingStars = starsResponse.body() ?: emptyList()
                    sectionTitle = "Rising Stars"
                }
            }
            
            if (feedResponse.isSuccessful) {
                posts = feedResponse.body() ?: emptyList()
            }
            
            isLoading = false
        } catch (e: Exception) {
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
        
        // Floating background blobs
        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(288.dp)
                    .offset(x = 100.dp, y = (-50).dp)
                    .background(Cyan.copy(alpha = 0.05f), CircleShape)
                    .blur(64.dp)
            )
            
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .size(256.dp)
                    .offset(x = (-50).dp, y = 100.dp)
                    .background(Pink.copy(alpha = 0.05f), CircleShape)
                    .blur(64.dp)
            )
        }
        
        Scaffold(
            containerColor = Color.Transparent,
            bottomBar = { HomeBottomNavigationBar(navController = navController) }
        ) { paddingValues ->
            if (isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = LimeGreen)
                }
            } else {
                SocialContent(
                    paddingValues = paddingValues,
                    activeTab = activeTab,
                    onTabChange = { activeTab = it },
                    posts = posts,
                    risingStars = risingStars,
                    sectionTitle = sectionTitle,
                    userRole = userRole,
                    staffIds = staffIds,
                    onCreateClick = { navController.navigate("CreatePost") },
                    onLikeClick = { postId ->
                        // Handle like with backend call
                        coroutineScope.launch {
                            try {
                                val app = context.applicationContext as android.app.Application
                                val repo = tn.esprit.dam.data.AuthRepository(app)
                                val jwt = withContext(Dispatchers.IO) { repo.getToken() }
                                
                                val postApi = tn.esprit.dam.data.RetrofitClient.getRetrofit(context)
                                    .create(tn.esprit.dam.api.post.PostApiService::class.java)
                                
                                val response = postApi.toggleLike(postId, "Bearer $jwt")
                                if (response.isSuccessful) {
                                    // Update UI smoothly
                                    val updatedPost = response.body()
                                    if (updatedPost != null) {
                                        posts = posts.map { if (it._id == postId) updatedPost else it }
                                    }
                                }
                            } catch (e: Exception) {
                                // Silently handle
                            }
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun SocialContent(
    paddingValues: PaddingValues,
    activeTab: String,
    onTabChange: (String) -> Unit,
    posts: List<PostDto>,
    risingStars: List<RisingStarDto>,
    sectionTitle: String,
    userRole: String?,
    staffIds: Set<String>,
    onCreateClick: () -> Unit,
    onLikeClick: (String) -> Unit
) {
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
                    text = "Social",
                    color = Color.White,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Black
                )
                Text(
                    text = if (sectionTitle == "My Team") "Connect with your colleagues" else "Connect with the community",
                    color = Color(0xFF8B92B0),
                    fontSize = 14.sp
                )
            }
            
            // Create post button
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
                            colors = listOf(LimeGreen, Cyan)
                        ),
                        RoundedCornerShape(16.dp)
                    )
                    .clickable(onClick = onCreateClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Create Post",
                    tint = BackgroundColor,
                    modifier = Modifier.size(24.dp)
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
            // Build tabs list based on role
            val tabs = if (userRole == "JOUEUR") {
                listOf("Feed", "Trending") // JOUEUR doesn't see Team tab
            } else {
                listOf("Feed", "Trending", "Team") // Others see Team instead of Following
            }
            
            tabs.forEach { tab ->
                val isActive = tab == activeTab
                
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            if (isActive) {
                                Brush.linearGradient(colors = listOf(LimeGreen, Cyan))
                            } else {
                                Brush.linearGradient(colors = listOf(Color.Black.copy(alpha = 0.3f), Color.Black.copy(alpha = 0.3f)))
                            }
                        )
                        .then(
                            if (isActive) {
                                Modifier.shadow(
                                    elevation = 0.dp,
                                    shape = RoundedCornerShape(16.dp),
                                    ambientColor = LimeGreen.copy(alpha = 0.3f),
                                    spotColor = LimeGreen.copy(alpha = 0.3f)
                                )
                            } else {
                                Modifier.border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
                            }
                        )
                        .clickable { onTabChange(tab) }
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = tab,
                        color = if (isActive) BackgroundColor else Color(0xFF8B92B0),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Rising Stars Section
        if (risingStars.isNotEmpty()) {
            Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 12.dp)
                ) {
                    Icon(
                        imageVector = if (sectionTitle == "My Team") Icons.Default.Person else Icons.Default.Star,
                        contentDescription = null,
                        tint = LimeGreen,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = sectionTitle,
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(risingStars) { star ->
                        RisingStarCard(star, showRating = sectionTitle != "My Team")
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
        }
        
        // Posts Feed
        if (posts.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 48.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No posts found",
                    color = Color(0xFF8B92B0),
                    fontSize = 16.sp
                )
            }
        } else {
            // Sort/filter posts based on active tab
            val displayedPosts = when (activeTab) {
                "Trending" -> posts.sortedByDescending { it.likes?.size ?: 0 }
                "Team" -> posts.filter { post -> 
                    // Show posts where author is in staffIds
                    post.author._id in staffIds
                }
                else -> posts // "Feed" shows all posts in original order
            }
            
            Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                displayedPosts.forEachIndexed { index, post ->
                    PostCard(post, onLikeClick)
                    if (index < displayedPosts.lastIndex) {
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun RisingStarCard(star: RisingStarDto, showRating: Boolean = true) {
    val fullName = listOfNotNull(star.prenom, star.nom).joinToString(" ").ifBlank { "Player" }
    val initials = fullName.split(" ").take(2).joinToString("") { it.take(1).uppercase() }
    val gradient = listOf(LimeGreen, Cyan) // Default gradient
    
    Box(modifier = Modifier.width(112.dp)) {
        // Glow effect
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.linearGradient(gradient),
                    RoundedCornerShape(16.dp)
                )
                .blur(16.dp)
                .then(Modifier.offset(y = 2.dp))
        )
        
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color.Black.copy(alpha = 0.3f))
                .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Avatar
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .shadow(
                        elevation = 0.dp,
                        shape = CircleShape,
                        ambientColor = gradient[0].copy(alpha = 0.3f),
                        spotColor = gradient[0].copy(alpha = 0.3f)
                    )
                    .background(
                        Brush.linearGradient(gradient),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = initials,
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = fullName,
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            
            if (showRating) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = LimeGreen,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = (star.rating ?: 50).toString(),
                        color = LimeGreen,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
@Composable
fun PostCard(post: PostDto, onLikeClick: (String) -> Unit) {
    var isLiked by remember { mutableStateOf(false) }
    val fullName = listOfNotNull(post.author.prenom, post.author.nom).joinToString(" ").ifBlank { "User" }
    

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Color.Black.copy(alpha = 0.3f))
            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(24.dp))
    ) {
        Column {
            // Post Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Avatar - Load from database URL
                UserAvatar(
                    avatarUrl = post.author.picture,
                    userName = fullName,
                    size = 48.dp
                )
                
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = fullName,
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = post.author.role ?: "Player",
                        color = Color(0xFF8B92B0),
                        fontSize = 12.sp
                    )
                }
            }
            
            // Post Content
            Text(
                text = post.content,
                color = Color(0xFFD1D5DB),
                fontSize = 14.sp,
                lineHeight = 20.sp,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
            )
            
            // Post Images (if any)
            if (post.images.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    when (post.images.size) {
                        1 -> {
                            // Single image - full width
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(240.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color.Black.copy(alpha = 0.3f))
                            ) {
                                SubcomposeAsyncImage(
                                    model = post.images[0],
                                    contentDescription = "Post Image",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop,
                                    loading = {
                                        Box(
                                            modifier = Modifier.fillMaxSize(),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            CircularProgressIndicator(
                                                color = LimeGreen,
                                                modifier = Modifier.size(32.dp)
                                            )
                                        }
                                    }
                                )
                            }
                        }
                        2 -> {
                            // Two images - side by side
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                post.images.forEach { imageUrl ->
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(180.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(Color.Black.copy(alpha = 0.3f))
                                    ) {
                                        SubcomposeAsyncImage(
                                            model = imageUrl,
                                            contentDescription = "Post Image",
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Crop,
                                            loading = {
                                                Box(
                                                    modifier = Modifier.fillMaxSize(),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    CircularProgressIndicator(
                                                        color = LimeGreen,
                                                        modifier = Modifier.size(24.dp)
                                                    )
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                        }
                        3 -> {
                            // Three images - 1 big + 2 small
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(180.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(Color.Black.copy(alpha = 0.3f))
                                ) {
                                    SubcomposeAsyncImage(
                                        model = post.images[0],
                                        contentDescription = "Post Image",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop,
                                        loading = {
                                            Box(
                                                modifier = Modifier.fillMaxSize(),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                CircularProgressIndicator(
                                                    color = LimeGreen,
                                                    modifier = Modifier.size(24.dp)
                                                )
                                            }
                                        }
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    post.images.drop(1).forEach { imageUrl ->
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(120.dp)
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(Color.Black.copy(alpha = 0.3f))
                                        ) {
                                            SubcomposeAsyncImage(
                                                model = imageUrl,
                                                contentDescription = "Post Image",
                                                modifier = Modifier.fillMaxSize(),
                                                contentScale = ContentScale.Crop,
                                                loading = {
                                                    Box(
                                                        modifier = Modifier.fillMaxSize(),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        CircularProgressIndicator(
                                                            color = LimeGreen,
                                                            modifier = Modifier.size(20.dp)
                                                        )
                                                    }
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        else -> {
                            // 4 images - 2x2 grid
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                post.images.chunked(2).forEach { rowImages ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        rowImages.forEach { imageUrl ->
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(140.dp)
                                                    .clip(RoundedCornerShape(16.dp))
                                                    .background(Color.Black.copy(alpha = 0.3f))
                                            ) {
                                                SubcomposeAsyncImage(
                                                    model = imageUrl,
                                                    contentDescription = "Post Image",
                                                    modifier = Modifier.fillMaxSize(),
                                                    contentScale = ContentScale.Crop,
                                                    loading = {
                                                        Box(
                                                            modifier = Modifier.fillMaxSize(),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            CircularProgressIndicator(
                                                                color = LimeGreen,
                                                                modifier = Modifier.size(20.dp)
                                                            )
                                                        }
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            
            // Post Actions
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
                    .padding(top = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                    // Like button with animation
                    val likeScale by animateFloatAsState(
                        targetValue = if (isLiked) 1.2f else 1f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessLow
                        )
                    )
                    
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { 
                            isLiked = !isLiked
                            onLikeClick(post._id)
                        }
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isLiked) LimeGreen.copy(alpha = 0.2f) else Color.Transparent)
                                .padding(8.dp)
                        ) {
                            Icon(
                                imageVector = if (isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "Like",
                                tint = if (isLiked) LimeGreen else Color(0xFF8B92B0),
                                modifier = Modifier
                                    .size(20.dp)
                                    .scale(likeScale)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        androidx.compose.animation.AnimatedContent(
                            targetState = post.likes.size,
                            transitionSpec = {
                                slideInVertically { it } + fadeIn() togetherWith
                                        slideOutVertically { -it } + fadeOut()
                            }
                        ) { count ->
                            Text(
                                text = count.toString(),
                                color = if (isLiked) LimeGreen else Color(0xFF8B92B0),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    
                    // Comment button
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .padding(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ChatBubbleOutline,
                                contentDescription = "Comment",
                                tint = Color(0xFF8B92B0),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = post.comments.size.toString(),
                            color = Color(0xFF8B92B0),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0E27)
@Composable
fun SocialScreenPreview() {
    DAMTheme(darkTheme = true) {
        SocialScreen(navController = rememberNavController())
    }
}