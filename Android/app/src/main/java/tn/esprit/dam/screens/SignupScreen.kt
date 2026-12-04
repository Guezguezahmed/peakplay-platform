package tn.esprit.dam.screens

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import tn.esprit.dam.R
import tn.esprit.dam.models.AuthUiState
import tn.esprit.dam.models.AuthViewModel // Import the ViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import tn.esprit.dam.components.AnimatedBackground
import tn.esprit.dam.ui.theme.*
import androidx.compose.foundation.border
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import java.util.regex.Pattern

// ----------------------------------------------------------------------------------
// --- PUBLIC ENTRY POINT ---
// ----------------------------------------------------------------------------------
@Composable
fun SignupScreen(
    navController: NavController,
    // Inject the ViewModel
    viewModel: AuthViewModel = viewModel(),
    isDarkTheme: Boolean = false,
    onToggleTheme: () -> Unit = {}
) {
    val uiState = viewModel.uiState
    val context = LocalContext.current

    // Handle Authentication Success or Failure (Side Effect)
    LaunchedEffect(uiState.isAuthenticated, uiState.errorMessage, viewModel.pendingVerificationEmail) {
        // If login/registration returned an authenticated user, navigate to Home
        if (uiState.isAuthenticated) {
            Toast.makeText(context, "Registration successful!", Toast.LENGTH_LONG).show()
            navController.navigate("HomeScreen") {
                popUpTo("SignupScreen") { inclusive = true }
            }
            return@LaunchedEffect
        }

        // If pendingVerificationEmail is set, registration created the account and we must verify
        val pendingEmail = viewModel.pendingVerificationEmail
        if (!pendingEmail.isNullOrBlank()) {
            // Show a toast then navigate to VerificationScreen and keep the signup off the back stack
            Toast.makeText(context, "Account created. Please verify your email: $pendingEmail", Toast.LENGTH_LONG).show()
            navController.navigate("VerificationScreen") {
                popUpTo("SignupScreen") { inclusive = true }
            }
            return@LaunchedEffect
        }

        // Fallback: existing message parsing - show toast and optional navigation when message indicates verification required
        if (uiState.errorMessage != null) {
            val message = uiState.errorMessage
            Toast.makeText(context, message, Toast.LENGTH_LONG).show()

            if (message.contains("Account created successfully", ignoreCase = true) ||
                message.contains("check your email", ignoreCase = true) ||
                message.contains("created successfully", ignoreCase = true) ||
                message.contains("verification", ignoreCase = true)) {
                delay(800)
                navController.navigate("VerificationScreen") {
                    popUpTo("SignupScreen") { inclusive = true }
                }
            }

            viewModel.clearError()
        }
    }

    SignupScreenContent(navController, viewModel, uiState)
}

// Roles mapping
private val roleMap = mapOf(
    "Player" to "JOUEUR",
    "Referee" to "ARBITRE",
    "Owner" to "OWNER"
)

// API expects "YYYY-MM-DD". We display "dd/MM/yyyy"
private val DISPLAY_DATE_FORMAT = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
private val API_DATE_FORMAT = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignupScreenContent(
    navController: NavController,
    viewModel: AuthViewModel,
    uiState: AuthUiState
) {
    // Premium Theme Config
    val GlassCardColor = Color(0xFF131728).copy(alpha = 0.7f)
    val GlassBorder = Color.White.copy(alpha = 0.1f)
    val PrimaryTextColor = Color.White
    val SecondaryTextColor = Color(0xFFB0B8C1)
    val InputBackground = Color(0xFF1A1F3A).copy(alpha = 0.5f)
    val LimeAccent = Color(0xFFA3FF12)

    // Tab state
    val tabs = listOf("Player", "Referee", "Owner")
    var selectedTabIndex by remember { mutableStateOf(0) }
    
    // Stage state (3 stages)
    var currentStage by remember { mutableStateOf(1) }
    
    // Form state - Stage 1: Full name and username
    var fullName by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    
    // Form state - Stage 2: Contact info
    var email by remember { mutableStateOf("") }
    var phoneNumber by remember { mutableStateOf("") }
    var birthDateText by remember { mutableStateOf("") }
    
    // Form state - Stage 3: Security
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }
    var agreedToTerms by remember { mutableStateOf(false) }

    // Validation errors
    var fullNameError by remember { mutableStateOf<String?>(null) }
    var usernameError by remember { mutableStateOf<String?>(null) }
    var emailError by remember { mutableStateOf<String?>(null) }
    var phoneError by remember { mutableStateOf<String?>(null) }
    var birthDateError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var confirmPasswordError by remember { mutableStateOf<String?>(null) }
    var termsError by remember { mutableStateOf<String?>(null) }

    // State to track if registration was unsuccessful/successful message
    var registrationSuccessful by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    
    // Date Picker
    val initialDateMillis = Calendar.getInstance().apply { add(Calendar.YEAR, -18) }.timeInMillis
    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialDateMillis)
    var showDatePicker by remember { mutableStateOf(false) }

    // Validation Functions (Preserved Logic)
    val emailPattern = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")
    val passwordPattern = Pattern.compile("^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z]).{6,}$")


    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        birthDateText = DISPLAY_DATE_FORMAT.format(Date(millis))
                        birthDateError = null
                    }
                    showDatePicker = false
                }) { Text("OK", color = LimeAccent) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel", color = PrimaryTextColor) }
            },
            colors = DatePickerDefaults.colors(containerColor = Color(0xFF1A1F3A))
        ) {
            DatePicker(
                state = datePickerState,
                colors = DatePickerDefaults.colors(
                    containerColor = Color(0xFF1A1F3A),
                    titleContentColor = PrimaryTextColor,
                    headlineContentColor = PrimaryTextColor,
                    dayContentColor = PrimaryTextColor,
                    selectedDayContainerColor = LimeAccent,
                    selectedDayContentColor = Color.Black,
                    todayContentColor = LimeAccent,
                    yearContentColor = PrimaryTextColor,
                )
            )
        }
    }

    fun validateStage1(): Boolean {
        fullNameError = null; usernameError = null
        var isValid = true
        val nameParts = fullName.trim().split("\\s+".toRegex())
        
        if (fullName.trim().isEmpty()) { fullNameError = "Full name is required."; isValid = false }
        else if (nameParts.size < 2) { fullNameError = "Please enter both first and last name."; isValid = false }
        else if (nameParts.any { it.length < 2 }) { fullNameError = "Each name part must be at least 2 characters."; isValid = false }
        
        if (username.trim().isEmpty()) { usernameError = "Username is required."; isValid = false }
        else if (username.trim().length < 3) { usernameError = "Username must be at least 3 characters."; isValid = false }
        else if (!username.matches(Regex("^[a-zA-Z0-9_]+$"))) { usernameError = "Username can only contain letters, numbers, and underscores."; isValid = false }
        return isValid
    }
    
    fun validateStage2(): Boolean {
        emailError = null; phoneError = null; birthDateError = null
        var isValid = true
        if (!emailPattern.matcher(email).matches()) { emailError = "Invalid email format."; isValid = false }
        if (!phoneNumber.matches(Regex("^\\d{8}$"))) { phoneError = "Phone number must be exactly 8 digits."; isValid = false }
        if (birthDateText.isEmpty()) { birthDateError = "Birth date is required."; isValid = false } 
        else {
            try {
                val birthDate = DISPLAY_DATE_FORMAT.parse(birthDateText)
                val eighteenYearsAgo = Calendar.getInstance().apply { add(Calendar.YEAR, -18) }.time
                if (birthDate == null || birthDate.after(eighteenYearsAgo)) { birthDateError = "You must be 18 or older."; isValid = false }
            } catch (e: Exception) { birthDateError = "Invalid format."; isValid = false }
        }
        return isValid
    }
    
    fun validateStage3(): Boolean {
        passwordError = null; confirmPasswordError = null; termsError = null
        var isValid = true
        if (!passwordPattern.matcher(password).matches()) { passwordError = "6+ chars, uppercase, lowercase, number required."; isValid = false }
        if (confirmPassword.isEmpty()) { confirmPasswordError = "Please confirm password."; isValid = false }
        else if (password != confirmPassword) { confirmPasswordError = "Passwords do not match."; isValid = false }
        if (!agreedToTerms) { termsError = "Required."; isValid = false }
        return isValid
    }
    
    fun handleNextStage() {
        when (currentStage) {
            1 -> if (validateStage1()) currentStage = 2
            2 -> if (validateStage2()) currentStage = 3
            3 -> if (validateStage3()) {
                val nameParts = fullName.trim().split("\\s+".toRegex())
                val firstName = nameParts.firstOrNull() ?: ""
                val lastName = nameParts.drop(1).joinToString(" ")
                val selectedRole = roleMap[tabs[selectedTabIndex]] ?: "JOUEUR"
                val birthDate = DISPLAY_DATE_FORMAT.parse(birthDateText)
                if (birthDate != null) {
                    val apiBirthDate = API_DATE_FORMAT.format(birthDate)
                    viewModel.register(firstName, lastName, email, phoneNumber, apiBirthDate, selectedRole, password)
                }
            }
        }
    }
    
    fun handlePreviousStage() { if (currentStage > 1) currentStage-- }

    // --- UI Structure ---
    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedBackground()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding() // Avoid bottom nav overlap
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { navController.popBackStack() }) { 
                    Icon(Icons.Default.ArrowBack, "Back", tint = PrimaryTextColor) 
                }
                Text("Sign Up", style = MaterialTheme.typography.headlineMedium, color = PrimaryTextColor, fontWeight = FontWeight.Bold)
            }

             // Glass Card Container
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(32.dp))
                    .background(GlassCardColor)
                    .border(1.dp, GlassBorder, RoundedCornerShape(32.dp))
                    .padding(24.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    
                    // --- Custom Glass Tabs ---
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.Black.copy(alpha = 0.3f))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        tabs.forEachIndexed { index, title ->
                            val isSelected = selectedTabIndex == index
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (isSelected) Brush.linearGradient(listOf(LimeAccent, Color(0xFF00E676))) 
                                        else Brush.linearGradient(listOf(Color.Transparent, Color.Transparent))
                                    )
                                    .clickable { selectedTabIndex = index }
                                    .padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = title.split(" ").first(), // Shorten title for tabs
                                    color = if (isSelected) Color(0xFF0A0E27) else SecondaryTextColor,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // --- Progress Indicators (Neon) ---
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        (1..3).forEach { stage ->
                            // Line before circle
                            if (stage > 1) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(2.dp)
                                        .background(if (currentStage >= stage) LimeAccent else GlassBorder)
                                )
                            }
                            
                            // Circle
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(if (currentStage >= stage) LimeAccent else Color.Transparent)
                                    .border(1.dp, if (currentStage >= stage) LimeAccent else SecondaryTextColor, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = stage.toString(),
                                    color = if (currentStage >= stage) Color(0xFF0A0E27) else SecondaryTextColor,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    // --- Stages ---
                    
                    // STAGE 1: PERSONAL
                    if (currentStage == 1) {
                         Text("Personal Information", color = PrimaryTextColor, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                         Spacer(modifier = Modifier.height(16.dp))
                         
                         // Full Name
                         TextField(
                            value = fullName,
                            onValueChange = { fullName = it; fullNameError = null },
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).border(1.dp, if (fullNameError != null) Color.Red else GlassBorder, RoundedCornerShape(12.dp)),
                            placeholder = { Text("Full Name", color = SecondaryTextColor.copy(alpha=0.5f)) },
                            colors = TextFieldDefaults.colors(focusedContainerColor = InputBackground, unfocusedContainerColor = InputBackground, focusedTextColor = PrimaryTextColor, unfocusedTextColor = PrimaryTextColor, cursorColor = LimeAccent, focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent),
                            trailingIcon = { Icon(Icons.Default.Person, null, tint = SecondaryTextColor) }
                         )
                         if (fullNameError != null) Text(fullNameError!!, color = Color.Red, fontSize = 12.sp, modifier = Modifier.padding(start=8.dp))
                         
                         Spacer(modifier = Modifier.height(16.dp))
                         
                         // Username
                         TextField(
                            value = username,
                            onValueChange = { username = it; usernameError = null },
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).border(1.dp, if (usernameError != null) Color.Red else GlassBorder, RoundedCornerShape(12.dp)),
                            placeholder = { Text("Username", color = SecondaryTextColor.copy(alpha=0.5f)) },
                            colors = TextFieldDefaults.colors(focusedContainerColor = InputBackground, unfocusedContainerColor = InputBackground, focusedTextColor = PrimaryTextColor, unfocusedTextColor = PrimaryTextColor, cursorColor = LimeAccent, focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent),
                            trailingIcon = { Icon(Icons.Default.AccountCircle, null, tint = SecondaryTextColor) }
                         )
                         if (usernameError != null) Text(usernameError!!, color = Color.Red, fontSize = 12.sp, modifier = Modifier.padding(start=8.dp))
                    }

                    // STAGE 2: CONTACT
                    if (currentStage == 2) {
                        Text("Contact Information", color = PrimaryTextColor, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(16.dp))

                        // Email
                        TextField(
                            value = email,
                            onValueChange = { email = it; emailError = null },
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).border(1.dp, if (emailError != null) Color.Red else GlassBorder, RoundedCornerShape(12.dp)),
                            placeholder = { Text("Email", color = SecondaryTextColor.copy(alpha=0.5f)) },
                            colors = TextFieldDefaults.colors(focusedContainerColor = InputBackground, unfocusedContainerColor = InputBackground, focusedTextColor = PrimaryTextColor, unfocusedTextColor = PrimaryTextColor, cursorColor = LimeAccent, focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent),
                            trailingIcon = { Icon(Icons.Default.Email, null, tint = SecondaryTextColor) }
                        )
                         if (emailError != null) Text(emailError!!, color = Color.Red, fontSize = 12.sp, modifier = Modifier.padding(start=8.dp))

                        Spacer(modifier = Modifier.height(16.dp))

                        // Phone
                        TextField(
                            value = phoneNumber,
                            onValueChange = { if (it.length <= 8 && it.all { c -> c.isDigit() }) { phoneNumber = it; phoneError = null } },
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).border(1.dp, if (phoneError != null) Color.Red else GlassBorder, RoundedCornerShape(12.dp)),
                            placeholder = { Text("Phone (8 digits)", color = SecondaryTextColor.copy(alpha=0.5f)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            colors = TextFieldDefaults.colors(focusedContainerColor = InputBackground, unfocusedContainerColor = InputBackground, focusedTextColor = PrimaryTextColor, unfocusedTextColor = PrimaryTextColor, cursorColor = LimeAccent, focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent),
                            trailingIcon = { Icon(Icons.Default.Phone, null, tint = SecondaryTextColor) }
                        )
                        if (phoneError != null) Text(phoneError!!, color = Color.Red, fontSize = 12.sp, modifier = Modifier.padding(start=8.dp))

                        Spacer(modifier = Modifier.height(16.dp))

                        // Birth Date
                        TextField(
                            value = birthDateText,
                            onValueChange = {},
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                                .border(1.dp, if (birthDateError != null) Color.Red else GlassBorder, RoundedCornerShape(12.dp))
                                .clickable { showDatePicker = true },
                            placeholder = { Text("Birth Date", color = SecondaryTextColor.copy(alpha=0.5f)) },
                            enabled = false,
                            colors = TextFieldDefaults.colors(
                                disabledContainerColor = InputBackground, 
                                disabledTextColor = PrimaryTextColor, 
                                disabledIndicatorColor = Color.Transparent,
                                disabledPlaceholderColor = SecondaryTextColor.copy(alpha=0.5f)
                            ),
                            trailingIcon = { IconButton(onClick = { showDatePicker = true }) { Icon(Icons.Default.CalendarToday, null, tint = SecondaryTextColor) } }
                        )
                         if (birthDateError != null) Text(birthDateError!!, color = Color.Red, fontSize = 12.sp, modifier = Modifier.padding(start=8.dp))
                    }

                    // STAGE 3: SECURITY
                    if (currentStage == 3) {
                         Text("Security", color = PrimaryTextColor, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                         Spacer(modifier = Modifier.height(16.dp))

                         // Password
                         TextField(
                             value = password,
                             onValueChange = { password = it; passwordError = null },
                             modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).border(1.dp, if (passwordError != null) Color.Red else GlassBorder, RoundedCornerShape(12.dp)),
                             placeholder = { Text("Password", color = SecondaryTextColor.copy(alpha=0.5f)) },
                             visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                             keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                             colors = TextFieldDefaults.colors(focusedContainerColor = InputBackground, unfocusedContainerColor = InputBackground, focusedTextColor = PrimaryTextColor, unfocusedTextColor = PrimaryTextColor, cursorColor = LimeAccent, focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent),
                             trailingIcon = { IconButton(onClick = { passwordVisible = !passwordVisible }) { Icon(if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility, null, tint = SecondaryTextColor) } }
                         )
                         if (passwordError != null) Text(passwordError!!, color = Color.Red, fontSize = 12.sp, modifier = Modifier.padding(start=8.dp))

                         Spacer(modifier = Modifier.height(16.dp))

                         // Confirm Password
                         TextField(
                             value = confirmPassword,
                             onValueChange = { confirmPassword = it; confirmPasswordError = null },
                             modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).border(1.dp, if (confirmPasswordError != null) Color.Red else GlassBorder, RoundedCornerShape(12.dp)),
                             placeholder = { Text("Confirm Password", color = SecondaryTextColor.copy(alpha=0.5f)) },
                             visualTransformation = if (confirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                             keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                             colors = TextFieldDefaults.colors(focusedContainerColor = InputBackground, unfocusedContainerColor = InputBackground, focusedTextColor = PrimaryTextColor, unfocusedTextColor = PrimaryTextColor, cursorColor = LimeAccent, focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent),
                             trailingIcon = { IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) { Icon(if (confirmPasswordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility, null, tint = SecondaryTextColor) } }
                         )
                         if (confirmPasswordError != null) Text(confirmPasswordError!!, color = Color.Red, fontSize = 12.sp, modifier = Modifier.padding(start=8.dp))

                         Spacer(modifier = Modifier.height(16.dp))

                         // Terms
                         Row(verticalAlignment = Alignment.CenterVertically) {
                             Checkbox(
                                 checked = agreedToTerms,
                                 onCheckedChange = { agreedToTerms = it; termsError = null },
                                 colors = CheckboxDefaults.colors(checkedColor = LimeAccent, uncheckedColor = SecondaryTextColor, checkmarkColor = Color.Black)
                             )
                             Column {
                                 Text("I agree to the Terms and Conditions", color = SecondaryTextColor, fontSize = 12.sp)
                                 if (termsError != null) Text(termsError!!, color = Color.Red, fontSize = 10.sp)
                             }
                         }
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    // --- Buttons ---
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Previous
                        if (currentStage > 1) {
                            OutlinedButton(
                                onClick = { handlePreviousStage() },
                                modifier = Modifier.weight(1f).height(50.dp),
                                border = BorderStroke(1.dp, SecondaryTextColor),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = SecondaryTextColor),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Previous")
                            }
                        } else {
                            Spacer(modifier = Modifier.weight(1f))
                        }

                        // Next/Register
                        Button(
                            onClick = { handleNextStage() },
                            modifier = Modifier.weight(1f).height(50.dp).shadow(12.dp, RoundedCornerShape(12.dp), spotColor = LimeAccent),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                            contentPadding = PaddingValues(),
                            shape = RoundedCornerShape(12.dp),
                            enabled = !uiState.isLoading
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize().background(Brush.horizontalGradient(listOf(LimeAccent, Color(0xFF00E676)))).then(if (uiState.isLoading) Modifier.blur(2.dp) else Modifier),
                                contentAlignment = Alignment.Center
                            ) {
                                if (uiState.isLoading) CircularProgressIndicator(color = Color.Black, modifier = Modifier.size(20.dp))
                                else Text(if (currentStage == 3) "Register" else "Next", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            }
                        }
                    }

                    if (uiState.errorMessage != null) {
                         Spacer(modifier = Modifier.height(16.dp))
                         // Display success messages in Green, others in Red/Warning style
                         val isSuccess = uiState.errorMessage!!.contains("successfully", ignoreCase = true) || uiState.errorMessage!!.contains("sent", ignoreCase = true)
                         val isVerify = uiState.errorMessage!!.contains("verify", ignoreCase = true)
                         
                         val msgColor = if (isSuccess) Color(0xFF00E676) else if (isVerify) Color(0xFFFFCC00) else Color(0xFFFF3B30)
                         Text(uiState.errorMessage!!, color = msgColor, fontSize = 12.sp, modifier = Modifier.fillMaxWidth())
                    }
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    // Already Member Link
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Already have an account? ", color = SecondaryTextColor)
                        Text("Log In", color = LimeAccent, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { navController.navigate("LoginScreen") })
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 720)
@Composable
fun SignupScreenPreview() {
    tn.esprit.dam.ui.theme.DAMTheme(darkTheme = false) {
        SignupScreen(
            navController = rememberNavController()
        )
    }
}
