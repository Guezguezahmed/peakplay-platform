package tn.esprit.dam.screens

import android.app.TimePickerDialog
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.navigation.NavHostController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import android.widget.Toast
import tn.esprit.dam.api.CalendarApiService
import tn.esprit.dam.data.AuthRepository
import tn.esprit.dam.data.RetrofitClient
import tn.esprit.dam.models.CalendarEvent
import tn.esprit.dam.models.CreateCalendarEventRequest
import tn.esprit.dam.ui.theme.*
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.*

// Colors matching the design
private val BackgroundColor = Color(0xFF0A0E27)
private val CardBackground = Color(0xFF1A1F3A)
private val BorderColor = Color.White.copy(alpha = 0.1f)
private val TextSecondary = Color(0xFF8B92B0)

@Composable
fun CalendarScreen(navController: NavHostController) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    
    // State
    var currentMonth by remember { mutableStateOf(YearMonth.now()) }
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var events by remember { mutableStateOf<List<CalendarEvent>>(emptyList()) }
    var eventsForSelectedDate by remember { mutableStateOf<List<CalendarEvent>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var showAddEventDialog by remember { mutableStateOf(false) }
    var userId by remember { mutableStateOf<String?>(null) }
    var jwtToken by remember { mutableStateOf<String?>(null) }
    
    // Load user and events
    LaunchedEffect(Unit) {
        try {
            val app = context.applicationContext as android.app.Application
            val repo = AuthRepository(app)
            jwtToken = withContext(Dispatchers.IO) { repo.getToken() }
            val user = withContext(Dispatchers.IO) { repo.getUser() }
            userId = user?._id
        } catch (e: Exception) {
            android.util.Log.e("CalendarScreen", "Error loading user: ${e.message}")
        }
    }
    
    // Load events when month or userId changes
    LaunchedEffect(currentMonth, userId) {
        if (userId != null && jwtToken != null) {
            isLoading = true
            try {
                val api = RetrofitClient.getRetrofit(context).create(CalendarApiService::class.java)
                val response = api.getEventsByMonth(
                    userId!!,
                    currentMonth.year,
                    currentMonth.monthValue,
                    "Bearer $jwtToken"
                )
                if (response.isSuccessful) {
                    events = response.body() ?: emptyList()
                }
            } catch (e: Exception) {
                android.util.Log.e("CalendarScreen", "Error loading events: ${e.message}")
            }
            isLoading = false
        }
    }
    
    // Filter events for selected date
    LaunchedEffect(selectedDate, events) {
        val dateStr = selectedDate.format(DateTimeFormatter.ISO_LOCAL_DATE)
        eventsForSelectedDate = events.filter { event ->
            event.date.startsWith(dateStr)
        }
    }
    
    // Get dates with events for highlighting
    val datesWithEvents = remember(events) {
        events.mapNotNull { event ->
            try {
                LocalDate.parse(event.date.substring(0, 10))
            } catch (e: Exception) {
                null
            }
        }.toSet()
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(CardBackground, BackgroundColor, BackgroundColor),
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
                .verticalScroll(rememberScrollState())
        ) {
            // Header
            Spacer(modifier = Modifier.height(56.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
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
                
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Calendar",
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = "Your schedule",
                        color = TextSecondary,
                        fontSize = 14.sp
                    )
                }
                
                // Add Event Button
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .shadow(
                            elevation = 0.dp,
                            shape = RoundedCornerShape(16.dp),
                            ambientColor = LimeGreen.copy(alpha = 0.3f),
                            spotColor = LimeGreen.copy(alpha = 0.3f)
                        )
                        .background(
                            Brush.linearGradient(
                                colors = listOf(LimeGreen, Cyan)
                            ),
                            RoundedCornerShape(16.dp)
                        )
                        .clickable { showAddEventDialog = true },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add Event",
                        tint = BackgroundColor,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Calendar Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(CardBackground)
                    .border(1.dp, BorderColor, RoundedCornerShape(24.dp))
                    .padding(16.dp)
            ) {
                Column {
                    // Month Navigation
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { currentMonth = currentMonth.minusMonths(1) },
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.Black.copy(alpha = 0.3f))
                        ) {
                            Icon(
                                imageVector = Icons.Default.ChevronLeft,
                                contentDescription = "Previous Month",
                                tint = Color.White
                            )
                        }
                        
                        Text(
                            text = "${currentMonth.month.getDisplayName(TextStyle.FULL, Locale.getDefault())} ${currentMonth.year}",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        
                        IconButton(
                            onClick = { currentMonth = currentMonth.plusMonths(1) },
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.Black.copy(alpha = 0.3f))
                        ) {
                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = "Next Month",
                                tint = Color.White
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Day of Week Headers
                    Row(modifier = Modifier.fillMaxWidth()) {
                        listOf("Su", "Mo", "Tu", "We", "Th", "Fr", "Sa").forEach { day ->
                            Text(
                                text = day,
                                color = TextSecondary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    // Calendar Grid
                    val firstDayOfMonth = currentMonth.atDay(1)
                    val lastDayOfMonth = currentMonth.atEndOfMonth()
                    val firstDayOfWeek = firstDayOfMonth.dayOfWeek.value % 7 // Sunday = 0
                    val daysInMonth = currentMonth.lengthOfMonth()
                    val today = LocalDate.now()
                    
                    val totalCells = ((firstDayOfWeek + daysInMonth + 6) / 7) * 7
                    val weeks = (0 until totalCells).chunked(7)
                    
                    weeks.forEach { week ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            week.forEach { cellIndex ->
                                val dayOfMonth = cellIndex - firstDayOfWeek + 1
                                val isValidDay = dayOfMonth in 1..daysInMonth
                                val date = if (isValidDay) currentMonth.atDay(dayOfMonth) else null
                                val isToday = date == today
                                val isSelected = date == selectedDate
                                val hasEvents = date != null && datesWithEvents.contains(date)
                                
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .padding(2.dp)
                                        .then(
                                            if (isToday) {
                                                Modifier
                                                    .background(
                                                        Brush.linearGradient(
                                                            colors = listOf(LimeGreen, Cyan)
                                                        ),
                                                        CircleShape
                                                    )
                                            } else if (isSelected && isValidDay) {
                                                Modifier
                                                    .background(CardBackground.copy(alpha = 0.8f), CircleShape)
                                                    .border(1.dp, LimeGreen, CircleShape)
                                            } else {
                                                Modifier
                                            }
                                        )
                                        .clickable(enabled = isValidDay) {
                                            if (date != null) {
                                                selectedDate = date
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        if (isValidDay) {
                                            Text(
                                                text = dayOfMonth.toString(),
                                                color = when {
                                                    isToday -> BackgroundColor
                                                    isSelected -> LimeGreen
                                                    else -> Color.White
                                                },
                                                fontSize = 14.sp,
                                                fontWeight = if (isToday || isSelected) FontWeight.Bold else FontWeight.Normal
                                            )
                                            // Event dot
                                            if (hasEvents && !isToday) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(4.dp)
                                                        .background(LimeGreen, CircleShape)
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
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Events Section
            Text(
                text = "Events on ${selectedDate.month.getDisplayName(TextStyle.SHORT, Locale.getDefault())} ${selectedDate.dayOfMonth}",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 24.dp)
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            if (isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = LimeGreen)
                }
            } else if (eventsForSelectedDate.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .height(100.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(CardBackground)
                        .border(1.dp, BorderColor, RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No events scheduled",
                        color = TextSecondary,
                        fontSize = 14.sp
                    )
                }
            } else {
                Column(
                    modifier = Modifier.padding(horizontal = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    eventsForSelectedDate.forEach { event ->
                        CalendarEventCard(event = event)
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(48.dp))
        }
    }
    
    // Add Event Dialog
    if (showAddEventDialog) {
        AddEventDialog(
            selectedDate = selectedDate,
            userId = userId,
            jwtToken = jwtToken,
            onDismiss = { showAddEventDialog = false },
            onEventCreated = {
                showAddEventDialog = false
                // Refresh events
                coroutineScope.launch {
                    if (userId != null && jwtToken != null) {
                        try {
                            val api = RetrofitClient.getRetrofit(context).create(CalendarApiService::class.java)
                            val response = api.getEventsByMonth(
                                userId!!,
                                currentMonth.year,
                                currentMonth.monthValue,
                                "Bearer $jwtToken"
                            )
                            if (response.isSuccessful) {
                                events = response.body() ?: emptyList()
                            }
                        } catch (e: Exception) {
                            android.util.Log.e("CalendarScreen", "Error refreshing events: ${e.message}")
                        }
                    }
                }
            }
        )
    }
}

@Composable
fun CalendarEventCard(event: CalendarEvent) {
    val eventColor = try {
        Color(android.graphics.Color.parseColor(event.color ?: "#84CC16"))
    } catch (e: Exception) {
        LimeGreen
    }
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CardBackground)
            .border(1.dp, BorderColor, RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Time Box
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(eventColor.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = event.startTime.split(":").firstOrNull() ?: "00",
                    color = eventColor,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = event.startTime.split(":").getOrNull(1) ?: "00",
                    color = eventColor,
                    fontSize = 12.sp
                )
            }
        }
        
        Spacer(modifier = Modifier.width(16.dp))
        
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = event.title,
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
            if (!event.location.isNullOrEmpty()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = event.location,
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

@Composable
fun AddEventDialog(
    selectedDate: LocalDate,
    userId: String?,
    jwtToken: String?,
    onDismiss: () -> Unit,
    onEventCreated: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    
    var title by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var startTime by remember { mutableStateOf("09:00") }
    var eventType by remember { mutableStateOf("") }
    var isCreating by remember { mutableStateOf(false) }
    
    val isFormValid = title.isNotBlank() && startTime.isNotBlank()
    
    // Time picker
    val timePickerDialog = TimePickerDialog(
        context,
        { _, hourOfDay, minute ->
            startTime = "${String.format("%02d", hourOfDay)}:${String.format("%02d", minute)}"
        },
        9, 0, true
    )
    
    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(CardBackground)
                .border(1.dp, BorderColor, RoundedCornerShape(24.dp))
                .padding(24.dp)
        ) {
            Column {
                Text(
                    text = "Add Event",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${selectedDate.month.getDisplayName(TextStyle.FULL, Locale.getDefault())} ${selectedDate.dayOfMonth}, ${selectedDate.year}",
                    color = TextSecondary,
                    fontSize = 14.sp
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Title
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Event Title", color = TextSecondary) },
                    placeholder = { Text("e.g. Training Session", color = TextSecondary) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedBorderColor = BorderColor,
                        focusedBorderColor = LimeGreen,
                        unfocusedContainerColor = Color.Transparent,
                        focusedContainerColor = Color.Transparent,
                        cursorColor = LimeGreen,
                        unfocusedTextColor = Color.White,
                        focusedTextColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Location
                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text("Location (optional)", color = TextSecondary) },
                    placeholder = { Text("e.g. North Field", color = TextSecondary) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedBorderColor = BorderColor,
                        focusedBorderColor = LimeGreen,
                        unfocusedContainerColor = Color.Transparent,
                        focusedContainerColor = Color.Transparent,
                        cursorColor = LimeGreen,
                        unfocusedTextColor = Color.White,
                        focusedTextColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Time
                OutlinedTextField(
                    value = startTime,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Start Time", color = TextSecondary) },
                    leadingIcon = {
                        Icon(Icons.Default.Schedule, contentDescription = null, tint = TextSecondary)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { timePickerDialog.show() },
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedBorderColor = BorderColor,
                        focusedBorderColor = LimeGreen,
                        unfocusedContainerColor = Color.Transparent,
                        focusedContainerColor = Color.Transparent,
                        disabledBorderColor = BorderColor,
                        disabledContainerColor = Color.Transparent,
                        disabledTextColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    enabled = false
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Type
                OutlinedTextField(
                    value = eventType,
                    onValueChange = { eventType = it },
                    label = { Text("Event Type (optional)", color = TextSecondary) },
                    placeholder = { Text("e.g. Training, Match, Meeting", color = TextSecondary) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedBorderColor = BorderColor,
                        focusedBorderColor = LimeGreen,
                        unfocusedContainerColor = Color.Transparent,
                        focusedContainerColor = Color.Transparent,
                        cursorColor = LimeGreen,
                        unfocusedTextColor = Color.White,
                        focusedTextColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = Color.White
                        ),
                        border = BorderStroke(1.dp, BorderColor),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Cancel")
                    }
                    
                    Button(
                        onClick = {
                            if (userId != null && jwtToken != null && isFormValid) {
                                isCreating = true
                                coroutineScope.launch {
                                    try {
                                        val api = RetrofitClient.getRetrofit(context).create(CalendarApiService::class.java)
                                        val request = CreateCalendarEventRequest(
                                            userId = userId,
                                            title = title,
                                            location = location.ifEmpty { null },
                                            date = selectedDate.format(DateTimeFormatter.ISO_LOCAL_DATE),
                                            startTime = startTime,
                                            type = eventType.ifEmpty { "other" }
                                        )
                                        val response = api.createEvent(request, "Bearer $jwtToken")
                                        if (response.isSuccessful) {
                                            Toast.makeText(context, "Event created!", Toast.LENGTH_SHORT).show()
                                            onEventCreated()
                                        } else {
                                            Toast.makeText(context, "Failed to create event", Toast.LENGTH_SHORT).show()
                                        }
                                    } catch (e: Exception) {
                                        Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                                    }
                                    isCreating = false
                                }
                            }
                        },
                        enabled = isFormValid && !isCreating,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LimeGreen,
                            contentColor = BackgroundColor
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        if (isCreating) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = BackgroundColor,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text("Create", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
