package tn.esprit.dam.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import coil.compose.SubcomposeAsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import tn.esprit.dam.api.post.CreatePostDto
import tn.esprit.dam.ui.theme.*

private val BackgroundColor = Color(0xFF0A0E27)
private val BackgroundGradientEnd = Color(0xFF1A1F3A)

@Composable
fun CreatePostScreen(navController: NavHostController) {
    val context = LocalContext.current
    var postContent by remember { mutableStateOf("") }
    var isPosting by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    
    // Image upload states (max 4 images)
    var selectedImageUris by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var isUploadingImages by remember { mutableStateOf(false) }
    var uploadedImageUrls by remember { mutableStateOf<List<String>>(emptyList()) }
    
    // Image picker launcher (multi-select, max 4)
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 4)
    ) { uris ->
        selectedImageUris = uris.take(4) // Ensure max 4 images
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
        
        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = LimeGreen,
                        contentColor = BackgroundColor,
                        shape = RoundedCornerShape(16.dp)
                    )
                }
            },
            topBar = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                        .padding(top = 32.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Back button
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.3f))
                            .border(1.dp, Color.White.copy(alpha = 0.1f), CircleShape)
                            .clickable { navController.popBackStack() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    
                    Text(
                        text = "Create Post",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black
                    )
                    
                    // Post button
                    Box(
                        modifier = Modifier
                            .shadow(
                                elevation = 0.dp,
                                shape = RoundedCornerShape(12.dp),
                                ambientColor = if (postContent.isNotBlank()) LimeGreen.copy(alpha = 0.3f) else Color.Transparent,
                                spotColor = if (postContent.isNotBlank()) LimeGreen.copy(alpha = 0.3f) else Color.Transparent
                            )
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (postContent.isNotBlank()) {
                                    Brush.linearGradient(colors = listOf(LimeGreen, Cyan))
                                } else {
                                    Brush.linearGradient(colors = listOf(Color.Gray, Color.Gray))
                                }
                            )
                            .clickable(enabled = postContent.isNotBlank() && !isPosting) {
                                isPosting = true
                            }
                            .padding(horizontal = 20.dp, vertical = 12.dp)
                    ) {
                        if (isPosting) {
                            CircularProgressIndicator(
                                color = BackgroundColor,
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                text = "Post",
                                color = if (postContent.isNotBlank()) BackgroundColor else Color(0xFF8B92B0),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(24.dp)
            ) {
                // User info (placeholder - should fetch actual user)
                Row(
                    modifier = Modifier.padding(bottom = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .shadow(
                                elevation = 0.dp,
                                shape = CircleShape,
                                ambientColor = LimeGreen.copy(alpha = 0.3f),
                                spotColor = LimeGreen.copy(alpha = 0.3f)
                            )
                            .background(
                                Brush.linearGradient(listOf(LimeGreen, Cyan)),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "JD",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                    
                    Column {
                        Text(
                            text = "John Doe",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Academy Owner",
                            color = Color(0xFF8B92B0),
                            fontSize = 12.sp
                        )
                    }
                }
                
                // Text input
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.Black.copy(alpha = 0.3f))
                        .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
                        .padding(16.dp)
                ) {
                    TextField(
                        value = postContent,
                        onValueChange = { postContent = it },
                        placeholder = {
                            Text(
                                text = "What's happening in your football world?\nShare updates, victories, or moments...",
                                color = Color(0xFF8B92B0),
                                fontSize = 14.sp
                            )
                        },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedTextColor = Color(0xFFD1D5DB),
                            unfocusedTextColor = Color(0xFFD1D5DB),
                            cursorColor = LimeGreen,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        ),
                        modifier = Modifier.fillMaxSize()
                    )
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Image Grid Preview or Add Photos Button
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.Black.copy(alpha = 0.3f))
                        .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
                        .clickable {
                            if (!isUploadingImages && selectedImageUris.size < 4) {
                                imagePickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                        }
                        .padding(20.dp)
                ) {
                    if (selectedImageUris.isEmpty()) {
                        // Empty state - show add photos prompt
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Default.Image,
                                contentDescription = "Add Photo",
                                tint = LimeGreen,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Add Photos (Max 4)",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Share your best moments",
                                color = Color(0xFF8B92B0),
                                fontSize = 12.sp
                            )
                        }
                    } else {
                        // Show selected images in grid
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${selectedImageUris.size}/4 Images",
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                if (selectedImageUris.isNotEmpty()) {
                                    Text(
                                        text = "Clear All",
                                        color = LimeGreen,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.clickable { 
                                            selectedImageUris = emptyList()
                                        }
                                    )
                                }
                            }
                            
                            // Image grid (2 columns)
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                selectedImageUris.chunked(2).forEach { rowUris ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        rowUris.forEach { uri ->
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .aspectRatio(1f)
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(Color.Black.copy(alpha = 0.5f))
                                            ) {
                                                SubcomposeAsyncImage(
                                                    model = uri,
                                                    contentDescription = "Selected Image",
                                                    modifier = Modifier.fillMaxSize(),
                                                    contentScale = ContentScale.Crop
                                                )
                                                // Remove button
                                                Box(
                                                    modifier = Modifier
                                                        .align(Alignment.TopEnd)
                                                        .padding(6.dp)
                                                        .size(24.dp)
                                                        .clip(CircleShape)
                                                        .background(Color.Black.copy(alpha = 0.7f))
                                                        .clickable {
                                                            selectedImageUris = selectedImageUris.filter { it != uri }
                                                        },
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Close,
                                                        contentDescription = "Remove",
                                                        tint = Color.White,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }
                                        }
                                        // Fill empty space if odd number
                                        if (rowUris.size == 1) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Bottom actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    listOf(
                        Icons.Default.Image to "Photo",
                        Icons.Default.EmojiEmotions to "Emoji",
                        Icons.Default.AlternateEmail to "Tag"
                    ).forEach { (icon, label) ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.Black.copy(alpha = 0.3f))
                                .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                                .clickable { /* Handle action */ }
                                .padding(vertical = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = label,
                                    tint = LimeGreen,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = label,
                                    color = Color(0xFF8B92B0),
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
    
    // Handle post creation with image upload
    LaunchedEffect(isPosting) {
        if (isPosting && postContent.isNotBlank()) {
            try {
                val app = context.applicationContext as android.app.Application
                val repo = tn.esprit.dam.data.AuthRepository(app)
                val jwt = withContext(Dispatchers.IO) { repo.getToken() }
                
                // Step 1: Upload all selected images if any
                val imageUrls = mutableListOf<String>()
                if (selectedImageUris.isNotEmpty()) {
                    isUploadingImages = true
                    
                    for (uri in selectedImageUris) {
                        try {
                            val imageUploadService = tn.esprit.dam.services.ImageUploadService(context)
                            val uploadedUrl = imageUploadService.uploadPostImage(uri)
                            imageUrls.add(uploadedUrl)
                        } catch (e: Exception) {
                            android.util.Log.e("CreatePost", "Error uploading image", e)
                            // Continue with other images
                        }
                    }
                    
                    isUploadingImages = false
                    uploadedImageUrls = imageUrls
                }
                
                // Step 2: Create post with uploaded image URLs
                val postApi = tn.esprit.dam.data.RetrofitClient.getRetrofit(context)
                    .create(tn.esprit.dam.api.post.PostApiService::class.java)
                
                val createPost = tn.esprit.dam.api.post.CreatePostDto(
                    content = postContent,
                    images = imageUrls
                )
                val response = postApi.createPost(createPost, "Bearer $jwt")
                
                if (response.isSuccessful) {
                    // Show success message
                    snackbarHostState.showSnackbar(
                        message = "✓ Successfully posted!",
                        duration = SnackbarDuration.Short
                    )
                    // Navigate back immediately after snackbar
                    navController.popBackStack()
                } else {
                    snackbarHostState.showSnackbar(
                        message = "Failed to post. Try again.",
                        duration = SnackbarDuration.Short
                    )
                    isPosting = false
                }
            } catch (e: Exception) {
                snackbarHostState.showSnackbar(
                    message = "Error: ${e.message}",
                    duration = SnackbarDuration.Short
                )
                isPosting = false
                isUploadingImages = false
            }
        }
    }
}
