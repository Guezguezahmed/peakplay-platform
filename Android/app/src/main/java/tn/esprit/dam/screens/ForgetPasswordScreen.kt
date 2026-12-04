package tn.esprit.dam.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import kotlinx.coroutines.launch
import tn.esprit.dam.components.AnimatedBackground
import tn.esprit.dam.models.AuthViewModel

/**
 * Main Composable for the Forget Password Screen.
 * Redesigned with Premium Dark Theme & Glassmorphism.
 */
@Composable
fun ForgetPasswordScreen(
    navController: NavController,
    isDarkTheme: Boolean = true, // Force premium dark theme
    onToggleTheme: () -> Unit = {}
) {
    val viewModel: AuthViewModel = viewModel()
    val currentOnToggleTheme by rememberUpdatedState(onToggleTheme)

    ForgetPasswordContent(
        navController = navController,
        isDarkTheme = isDarkTheme,
        onToggleTheme = currentOnToggleTheme,
        viewModel = viewModel
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForgetPasswordContent(
    navController: NavController,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    viewModel: AuthViewModel
) {
    // Premium Theme Setup
    val GlassCardColor = Color(0xFF131728).copy(alpha = 0.7f)
    val GlassBorder = Color.White.copy(alpha = 0.1f)
    val PrimaryTextColor = Color.White
    val SecondaryTextColor = Color(0xFFB0B8C1)
    val InputBackground = Color(0xFF1A1F3A).copy(alpha = 0.5f)
    val LimeAccent = Color(0xFFA3FF12)
    val CyanAccent = Color(0xFF00D9FF)
    
    // State
    var emailOrMobile by remember { mutableStateOf("") }
    var isEmailSelected by remember { mutableStateOf(true) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val uiState = viewModel.uiState

    // Error Handling
    LaunchedEffect(uiState.errorMessage) {
        val errorMessage = uiState.errorMessage
        if (!errorMessage.isNullOrBlank()) {
            if (errorMessage.contains("sent successfully", ignoreCase = true) || errorMessage.contains("Code sent", ignoreCase = true)) {
                // Success handled in button click
            } else {
                snackbarHostState.showSnackbar(errorMessage)
                viewModel.clearError()
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedBackground()

        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { navController.popBackStack() },
                        modifier = Modifier
                            .size(40.dp)
                            .background(Color.Black.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = PrimaryTextColor
                        )
                    }
                }
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Glass Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(32.dp))
                        .background(GlassCardColor)
                        .border(1.dp, GlassBorder, RoundedCornerShape(32.dp))
                        .padding(24.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        
                        // Header Icon
                        Icon(
                            imageVector = Icons.Default.LockReset,
                            contentDescription = null,
                            tint = CyanAccent,
                            modifier = Modifier
                                .size(64.dp)
                                .background(CyanAccent.copy(alpha = 0.1f), RoundedCornerShape(20.dp))
                                .padding(16.dp)
                        )
                        
                        Spacer(modifier = Modifier.height(24.dp))

                        Text(
                            text = "Forgot Password?",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryTextColor
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Text(
                            text = "No worries, we'll send you a verification code to reset it.",
                            fontSize = 14.sp,
                            color = SecondaryTextColor,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 16.dp),
                            lineHeight = 20.sp
                        )

                        Spacer(modifier = Modifier.height(32.dp))

                        // Toggle Buttons (Styled)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .background(InputBackground, RoundedCornerShape(12.dp))
                                .padding(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Email Tab
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(brush = if (isEmailSelected) Brush.horizontalGradient(listOf(Color(0xFF2E3A59).copy(alpha=0.8f), Color(0xFF2E3A59).copy(alpha=0.5f))) else Brush.linearGradient(listOf(Color.Transparent, Color.Transparent)))
                                    .clickable { isEmailSelected = true; emailOrMobile = "" },
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Email, null, tint = if (isEmailSelected) CyanAccent else SecondaryTextColor, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Email", color = if (isEmailSelected) PrimaryTextColor else SecondaryTextColor, fontWeight = FontWeight.Medium)
                                }
                            }
                            
                            // Mobile Tab
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(brush = if (!isEmailSelected) Brush.horizontalGradient(listOf(Color(0xFF2E3A59).copy(alpha=0.8f), Color(0xFF2E3A59).copy(alpha=0.5f))) else Brush.linearGradient(listOf(Color.Transparent, Color.Transparent)))
                                    .clickable {
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Mobile number reset is not supported yet.")
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.PhoneAndroid, null, tint = if (!isEmailSelected) CyanAccent else SecondaryTextColor, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Mobile", color = if (!isEmailSelected) PrimaryTextColor else SecondaryTextColor, fontWeight = FontWeight.Medium)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // Input Field
                        val inputTypeLabel = if (isEmailSelected) "Enter email address" else "Mobile number not supported"
                        TextField(
                            value = emailOrMobile,
                            onValueChange = { emailOrMobile = it },
                            placeholder = { Text(inputTypeLabel, color = SecondaryTextColor.copy(alpha = 0.5f)) },
                            singleLine = true,
                            enabled = isEmailSelected,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = if (isEmailSelected) KeyboardType.Email else KeyboardType.Phone
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .border(1.dp, GlassBorder, RoundedCornerShape(12.dp)),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = InputBackground,
                                unfocusedContainerColor = InputBackground,
                                disabledContainerColor = InputBackground.copy(alpha = 0.3f),
                                focusedTextColor = PrimaryTextColor,
                                unfocusedTextColor = PrimaryTextColor,
                                disabledTextColor = SecondaryTextColor,
                                cursorColor = CyanAccent,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                                disabledIndicatorColor = Color.Transparent
                            )
                        )

                        Spacer(modifier = Modifier.height(32.dp))

                        // Send Code Button (Neon)
                        val isButtonEnabled = emailOrMobile.isNotBlank() && isEmailSelected && !uiState.isLoading
                        Button(
                            onClick = {
                                scope.launch {
                                    viewModel.forgotPassword(emailOrMobile) { success, message ->
                                        scope.launch {
                                            snackbarHostState.showSnackbar(message ?: if (success) "Code sent successfully" else "Failed to send code")
                                        }
                                        if (success) {
                                            navController.navigate("VerificationResetScreen")
                                        }
                                    }
                                }
                            },
                            enabled = isButtonEnabled,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .shadow(if (isButtonEnabled) 12.dp else 0.dp, RoundedCornerShape(12.dp), spotColor = CyanAccent),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                            contentPadding = PaddingValues(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        if (isButtonEnabled) Brush.horizontalGradient(listOf(CyanAccent, Color(0xFF00B0FF))) 
                                        else Brush.linearGradient(listOf(Color.Gray, Color.Gray))
                                    )
                                    .then(if (uiState.isLoading) Modifier.blur(2.dp) else Modifier),
                                contentAlignment = Alignment.Center
                            ) {
                                if (uiState.isLoading) {
                                    CircularProgressIndicator(color = Color.Black, modifier = Modifier.size(24.dp))
                                } else {
                                    Text(
                                        "Send Code",
                                        color = if (isButtonEnabled) Color.Black else Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        
                        // Back to Login
                        Text(
                            text = "Back to Log In",
                            color = SecondaryTextColor,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.clickable { navController.navigate("LoginScreen") }
                        )

                    }
                }
            }
        }
    }
}