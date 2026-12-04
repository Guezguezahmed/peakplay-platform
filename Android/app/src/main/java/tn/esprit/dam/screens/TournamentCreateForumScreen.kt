package tn.esprit.dam.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import android.widget.Toast
import tn.esprit.dam.api.dto.CreateCoupeRequest
import tn.esprit.dam.data.AuthRepository
import tn.esprit.dam.data.RetrofitClient
import tn.esprit.dam.ui.theme.*
import java.util.Calendar

// Background colors matching the design
private val BackgroundColor = Color(0xFF0A0E27)
private val BackgroundGradientEnd = Color(0xFF1A1F3A)
private val InputBackground = Color(0xFF1A1F3A)
private val BorderColor = Color.White.copy(alpha = 0.1f)

data class TournamentDetails(
    val name: String = "",
    val stadium: String = "",
    val stadiumId: String = "",
    val date: String = "",
    val time: String = "",
    val maxParticipants: String = "",
    val referee: String = "",
    val refereeId: String = "",
    val entryFee: String = "",
    val prizePool: String = "",
    val description: String = "",
    val categorie: String = "Youth",
    val type: String = "Tournament",
    val bannerUri: Uri? = null
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TournamentCreateForumScreen(
    navController: NavHostController,
    currentUserId: String
) {
    var details by remember { mutableStateOf(TournamentDetails()) }
    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    
    // Lists for dropdowns
    var referees by remember { mutableStateOf<List<tn.esprit.dam.models.Arbitre>>(emptyList()) }
    var stadiums by remember { mutableStateOf<List<tn.esprit.dam.models.Terrain>>(emptyList()) }
    var isLoadingData by remember { mutableStateOf(true) }
    
    // Dropdown expand states
    var expandedReferee by remember { mutableStateOf(false) }
    var expandedStadium by remember { mutableStateOf(false) }
    
    // Image picker launcher
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            details = details.copy(bannerUri = it)
        }
    }
    
    // Date picker
    val calendar = Calendar.getInstance()
    val datePickerDialog = DatePickerDialog(
        context,
        { _, year, month, dayOfMonth ->
            val formattedDate = "${String.format("%02d", month + 1)}/${String.format("%02d", dayOfMonth)}/${year}"
            details = details.copy(date = formattedDate)
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    )
    
    // Time picker
    val timePickerDialog = TimePickerDialog(
        context,
        { _, hourOfDay, minute ->
            val formattedTime = "${String.format("%02d", hourOfDay)}:${String.format("%02d", minute)}"
            details = details.copy(time = formattedTime)
        },
        calendar.get(Calendar.HOUR_OF_DAY),
        calendar.get(Calendar.MINUTE),
        true
    )
    
    // Load referees and stadiums
    LaunchedEffect(Unit) {
        try {
            val app = context.applicationContext as android.app.Application
            val repo = AuthRepository(app)
            val jwt = withContext(Dispatchers.IO) { repo.getToken() }
            val user = withContext(Dispatchers.IO) { repo.getUser() }
            
            if (user?._id != null) {
                // Fetch referees from staff
                val staffApi = RetrofitClient.getRetrofit(context).create(tn.esprit.dam.api.StaffApiService::class.java)
                referees = withContext(Dispatchers.IO) {
                    try {
                        staffApi.getArbitres(user._id)
                    } catch (e: Exception) {
                        android.util.Log.e("TournamentCreate", "Error fetching referees: ${e.message}")
                        emptyList()
                    }
                }
                
                // Fetch stadiums/terrains
                val terrainApi = RetrofitClient.getRetrofit(context).create(tn.esprit.dam.api.TerrainApiService::class.java)
                val stadiumResponse = terrainApi.getTerrainsByAcademieId(user._id, "Bearer $jwt")
                if (stadiumResponse.isSuccessful) {
                    stadiums = stadiumResponse.body() ?: emptyList()
                }
            }
            
            isLoadingData = false
        } catch (e: Exception) {
            android.util.Log.e("TournamentCreate", "Error loading data: ${e.message}", e)
            isLoadingData = false
        }
    }
    
    // Form validation
    val isFormValid = details.name.isNotBlank() &&
            details.stadiumId.isNotBlank() &&
            details.date.isNotBlank() &&
            details.time.isNotBlank() &&
            details.maxParticipants.isNotBlank() &&
            details.refereeId.isNotBlank() &&
            details.maxParticipants.all { it.isDigit() }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(BackgroundGradientEnd, BackgroundColor, BackgroundColor),
                    radius = 1000f
                )
            )
    ) {
        // Animated background blobs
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
        
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
        ) {
            // Header
            Spacer(modifier = Modifier.height(56.dp))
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
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
                
                Spacer(modifier = Modifier.width(16.dp))
                
                Column {
                    Text(
                        text = "Create Tournament",
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = "Fill in the details below",
                        color = Color(0xFF8B92B0),
                        fontSize = 14.sp
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Content
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
            ) {
                // Tournament Banner Upload
                Text(
                    text = "Tournament Banner",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(12.dp))
                
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(InputBackground)
                        .border(1.dp, BorderColor, RoundedCornerShape(24.dp))
                        .clickable { imagePickerLauncher.launch("image/*") },
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .shadow(
                                    elevation = 0.dp,
                                    shape = RoundedCornerShape(16.dp),
                                    ambientColor = LimeGreen.copy(alpha = 0.3f),
                                    spotColor = LimeGreen.copy(alpha = 0.3f)
                                )
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(LimeGreen, Cyan)
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Image,
                                contentDescription = "Upload",
                                tint = BackgroundColor,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Upload Image",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Click to browse",
                            color = Color(0xFF8B92B0),
                            fontSize = 12.sp
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Tournament Name
                DarkTextField(
                    label = "Tournament Name",
                    placeholder = "e.g. Summer Championship 2025",
                    value = details.name,
                    onValueChange = { details = details.copy(name = it) },
                    icon = Icons.Default.EmojiEvents
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Age Category (Radio Buttons) - Updated categories
                Text(
                    text = "Age Category",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(12.dp))
                
                val categories = listOf("Kids", "Youth", "Junior", "Senior")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    categories.forEach { category ->
                        CategoryButton(
                            text = category,
                            isSelected = details.categorie == category,
                            onClick = { details = details.copy(categorie = category) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Date and Time Row (with pickers)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Date Picker
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Date",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        OutlinedTextField(
                            value = details.date,
                            onValueChange = {},
                            readOnly = true,
                            placeholder = { 
                                Text(
                                    "mm/dd/yyyy",
                                    color = Color(0xFF8B92B0),
                                    fontSize = 14.sp
                                ) 
                            },
                            leadingIcon = {
                                Icon(
                                    Icons.Default.CalendarToday,
                                    contentDescription = null,
                                    tint = Color(0xFF8B92B0),
                                    modifier = Modifier.size(20.dp)
                                )
                            },
                            trailingIcon = {
                                Icon(
                                    Icons.Default.KeyboardArrowDown,
                                    contentDescription = null,
                                    tint = Color(0xFF8B92B0)
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { datePickerDialog.show() },
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedBorderColor = BorderColor,
                                focusedBorderColor = LimeGreen,
                                unfocusedContainerColor = InputBackground,
                                focusedContainerColor = InputBackground,
                                disabledBorderColor = BorderColor,
                                disabledContainerColor = InputBackground,
                                disabledTextColor = Color.White
                            ),
                            shape = RoundedCornerShape(16.dp),
                            enabled = false
                        )
                    }
                    
                    // Time Picker
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Time",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        OutlinedTextField(
                            value = details.time,
                            onValueChange = {},
                            readOnly = true,
                            placeholder = { 
                                Text(
                                    "--:-- --",
                                    color = Color(0xFF8B92B0),
                                    fontSize = 14.sp
                                ) 
                            },
                            leadingIcon = {
                                Icon(
                                    Icons.Default.Schedule,
                                    contentDescription = null,
                                    tint = Color(0xFF8B92B0),
                                    modifier = Modifier.size(20.dp)
                                )
                            },
                            trailingIcon = {
                                Icon(
                                    Icons.Default.KeyboardArrowDown,
                                    contentDescription = null,
                                    tint = Color(0xFF8B92B0)
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { timePickerDialog.show() },
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedBorderColor = BorderColor,
                                focusedBorderColor = LimeGreen,
                                unfocusedContainerColor = InputBackground,
                                focusedContainerColor = InputBackground,
                                disabledBorderColor = BorderColor,
                                disabledContainerColor = InputBackground,
                                disabledTextColor = Color.White
                            ),
                            shape = RoundedCornerShape(16.dp),
                            enabled = false
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Stadium Dropdown
                Text(
                    text = "Location",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(8.dp))
                
                ExposedDropdownMenuBox(
                    expanded = expandedStadium,
                    onExpandedChange = { expandedStadium = !expandedStadium }
                ) {
                    OutlinedTextField(
                        value = details.stadium,
                        onValueChange = {},
                        readOnly = true,
                        placeholder = { 
                            Text(
                                if (isLoadingData) "Loading stadiums..." else "Select a stadium...",
                                color = Color(0xFF8B92B0),
                                fontSize = 14.sp
                            ) 
                        },
                        leadingIcon = {
                            Icon(
                                Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = Color(0xFF8B92B0),
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        trailingIcon = { 
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedStadium)
                        },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedBorderColor = BorderColor,
                            focusedBorderColor = LimeGreen,
                            unfocusedContainerColor = InputBackground,
                            focusedContainerColor = InputBackground,
                            cursorColor = LimeGreen,
                            unfocusedTextColor = Color.White,
                            focusedTextColor = Color.White
                        ),
                        shape = RoundedCornerShape(16.dp),
                        singleLine = true
                    )
                    
                    ExposedDropdownMenu(
                        expanded = expandedStadium,
                        onDismissRequest = { expandedStadium = false }
                    ) {
                        if (stadiums.isEmpty()) {
                            DropdownMenuItem(
                                text = { Text("No stadiums available", color = Color(0xFF8B92B0)) },
                                onClick = { }
                            )
                        } else {
                            stadiums.forEach { stadium ->
                                DropdownMenuItem(
                                    text = { Text(stadium.name) },
                                    onClick = {
                                        details = details.copy(
                                            stadium = stadium.name,
                                            stadiumId = stadium._id
                                        )
                                        expandedStadium = false
                                    }
                                )
                            }
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Max Teams and Entry Fee Row
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    DarkTextField(
                        label = "Max Teams",
                        placeholder = "16",
                        value = details.maxParticipants,
                        onValueChange = { details = details.copy(maxParticipants = it) },
                        icon = Icons.Default.Groups,
                        modifier = Modifier.weight(1f),
                        keyboardType = KeyboardType.Number
                    )
                    DarkTextField(
                        label = "Entry Fee",
                        placeholder = "50",
                        value = details.entryFee,
                        onValueChange = { details = details.copy(entryFee = it) },
                        icon = Icons.Default.AttachMoney,
                        modifier = Modifier.weight(1f),
                        keyboardType = KeyboardType.Number
                    )
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Prize Pool
                DarkTextField(
                    label = "Prize Pool",
                    placeholder = "5000",
                    value = details.prizePool,
                    onValueChange = { details = details.copy(prizePool = it) },
                    icon = Icons.Default.EmojiEvents,
                    keyboardType = KeyboardType.Number
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Referee Dropdown
                Text(
                    text = "Referee",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(8.dp))
                
                ExposedDropdownMenuBox(
                    expanded = expandedReferee,
                    onExpandedChange = { expandedReferee = !expandedReferee }
                ) {
                    OutlinedTextField(
                        value = details.referee,
                        onValueChange = {},
                        readOnly = true,
                        placeholder = { 
                            Text(
                                if (isLoadingData) "Loading referees..." else "Select a referee...",
                                color = Color(0xFF8B92B0),
                                fontSize = 14.sp
                            ) 
                        },
                        leadingIcon = {
                            Icon(
                                Icons.Default.Person,
                                contentDescription = null,
                                tint = Color(0xFF8B92B0),
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        trailingIcon = { 
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedReferee)
                        },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedBorderColor = BorderColor,
                            focusedBorderColor = LimeGreen,
                            unfocusedContainerColor = InputBackground,
                            focusedContainerColor = InputBackground,
                            cursorColor = LimeGreen,
                            unfocusedTextColor = Color.White,
                            focusedTextColor = Color.White
                        ),
                        shape = RoundedCornerShape(16.dp),
                        singleLine = true
                    )
                    
                    ExposedDropdownMenu(
                        expanded = expandedReferee,
                        onDismissRequest = { expandedReferee = false }
                    ) {
                        if (referees.isEmpty()) {
                            DropdownMenuItem(
                                text = { Text("No referees in your staff", color = Color(0xFF8B92B0)) },
                                onClick = { }
                            )
                        } else {
                            referees.forEach { referee ->
                                val refereeName = listOfNotNull(referee.prenom, referee.nom).joinToString(" ").ifEmpty { "Unnamed Referee" }
                                DropdownMenuItem(
                                    text = { Text(refereeName) },
                                    onClick = {
                                        details = details.copy(
                                            referee = refereeName,
                                            refereeId = referee.id
                                        )
                                        expandedReferee = false
                                    }
                                )
                            }
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Description
                Text(
                    text = "Description",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(8.dp))
                
                OutlinedTextField(
                    value = details.description,
                    onValueChange = { details = details.copy(description = it) },
                    placeholder = { 
                        Text(
                            "Tell teams about your tournament...",
                            color = Color(0xFF8B92B0),
                            fontSize = 14.sp
                        ) 
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedBorderColor = BorderColor,
                        focusedBorderColor = LimeGreen,
                        unfocusedContainerColor = InputBackground,
                        focusedContainerColor = InputBackground,
                        cursorColor = LimeGreen,
                        unfocusedTextColor = Color.White,
                        focusedTextColor = Color.White
                    ),
                    shape = RoundedCornerShape(16.dp),
                    maxLines = 5
                )
                
                Spacer(modifier = Modifier.height(32.dp))
                
                // Create Tournament Button
                Button(
                    onClick = {
                        coroutineScope.launch {
                            try {
                                val maxParticipants = details.maxParticipants.toIntOrNull()
                                val entryFee = details.entryFee.toIntOrNull()
                                val prizePool = details.prizePool.toIntOrNull()
                                val refereeList = listOf(details.refereeId)
                                
                                // Convert date from mm/dd/yyyy to yyyy-mm-dd for ISO 8601
                                val dateParts = details.date.split("/")
                                val isoDate = if (dateParts.size == 3) {
                                    "${dateParts[2]}-${dateParts[0]}-${dateParts[1]}"
                                } else {
                                    details.date
                                }
                                
                                val dateDebut = "${isoDate}T${details.time}:00Z"
                                val dateFin = dateDebut
                                
                                if (maxParticipants == null || dateDebut.isEmpty()) {
                                    Toast.makeText(context, "Invalid input. Please check your entries.", Toast.LENGTH_SHORT).show()
                                    return@launch
                                }
                                
                                val repo = AuthRepository(context.applicationContext as android.app.Application)
                                val jwt = withContext(Dispatchers.IO) { repo.getToken() }
                                
                                val user = withContext(Dispatchers.IO) { repo.getUser() }
                                val defaultNom = if (user != null) listOfNotNull(user.prenom, user.nom).joinToString(" ").trim() else details.name
                                
                                val request = CreateCoupeRequest(
                                    nom = defaultNom,
                                    matches = emptyList(),
                                    dateDebut = dateDebut,
                                    dateFin = dateFin,
                                    tournamentName = details.name,
                                    stadium = details.stadium,
                                    date = details.date,
                                    time = details.time,
                                    maxParticipants = maxParticipants,
                                    referee = refereeList,
                                    participants = null,
                                    entryFee = entryFee,
                                    prizePool = prizePool,
                                    statut = "PROGRAMME",
                                    categorie = details.categorie,
                                    type = details.type
                                )
                                
                                val api = RetrofitClient.getRetrofit(context)
                                    .create(tn.esprit.dam.api.TournamentApiService::class.java)
                                val response = api.createCoupeWithAuth(request, "Bearer $jwt")
                                
                                if (response.isSuccessful) {
                                    Toast.makeText(context, "Tournament created successfully!", Toast.LENGTH_LONG).show()
                                    navController.popBackStack()
                                } else {
                                    android.util.Log.e("TournamentCreate", "API error: ${response.code()} ${response.message()}")
                                    Toast.makeText(context, "Failed to create tournament.", Toast.LENGTH_LONG).show()
                                }
                            } catch (e: Exception) {
                                android.util.Log.e("TournamentCreate", "Exception: ${e.message}", e)
                                Toast.makeText(context, "An error occurred.", Toast.LENGTH_LONG).show()
                            }
                        }
                    },
                    enabled = isFormValid,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                        .shadow(
                            elevation = 0.dp,
                            shape = RoundedCornerShape(16.dp),
                            ambientColor = if (isFormValid) LimeGreen.copy(alpha = 0.3f) else Color.Gray.copy(alpha = 0.1f),
                            spotColor = if (isFormValid) LimeGreen.copy(alpha = 0.3f) else Color.Gray.copy(alpha = 0.1f)
                        ),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                if (isFormValid) {
                                    Brush.linearGradient(
                                        colors = listOf(LimeGreen, Cyan)
                                    )
                                } else {
                                    Brush.linearGradient(
                                        colors = listOf(
                                            Color(0xFF6B7280),
                                            Color(0xFF4B5563)
                                        )
                                    )
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                tint = if (isFormValid) BackgroundColor else Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Create Tournament",
                                color = if (isFormValid) BackgroundColor else Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black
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
fun DarkTextField(
    label: String,
    placeholder: String,
    value: String,
    onValueChange: (String) -> Unit,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            color = Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(8.dp))
        
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { 
                Text(
                    placeholder,
                    color = Color(0xFF8B92B0),
                    fontSize = 14.sp
                ) 
            },
            leadingIcon = {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = Color(0xFF8B92B0),
                    modifier = Modifier.size(20.dp)
                )
            },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedBorderColor = BorderColor,
                focusedBorderColor = LimeGreen,
                unfocusedContainerColor = InputBackground,
                focusedContainerColor = InputBackground,
                cursorColor = LimeGreen,
                unfocusedTextColor = Color.White,
                focusedTextColor = Color.White
            ),
            shape = RoundedCornerShape(16.dp),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            textStyle = LocalTextStyle.current.copy(fontSize = 14.sp)
        )
    }
}

@Composable
fun CategoryButton(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor by animateColorAsState(
        targetValue = if (isSelected) LimeGreen.copy(alpha = 0.2f) else InputBackground,
        animationSpec = tween(200)
    )
    
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) LimeGreen else BorderColor,
        animationSpec = tween(200)
    )
    
    val textColor by animateColorAsState(
        targetValue = if (isSelected) LimeGreen else Color.White,
        animationSpec = tween(200)
    )
    
    Box(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(backgroundColor)
            .border(1.dp, borderColor, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = textColor,
            fontSize = 14.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold
        )
    }
}