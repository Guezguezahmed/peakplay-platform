package tn.esprit.dam.screens

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import tn.esprit.dam.components.AnimatedBackground
import tn.esprit.dam.models.AuthViewModel

/**
 * Final screen in the password reset flow where the user sets a new password.
 * Redesigned with Premium Dark Theme & Glassmorphism.
 */
@Composable
fun SetNewPasswordScreen(
    navController: NavController,
    verificationCode: String,
    isDarkTheme: Boolean = true, // Force dark theme default for premium look
    onToggleTheme: () -> Unit = {}
) {
    val viewModel: AuthViewModel = viewModel()
    SetNewPasswordContent(navController, viewModel, verificationCode)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SetNewPasswordContent(
    navController: NavController,
    viewModel: AuthViewModel,
    verificationCode: String
) {
    // Premium Theme Config
    val GlassCardColor = Color(0xFF131728).copy(alpha = 0.7f)
    val GlassBorder = Color.White.copy(alpha = 0.1f)
    val PrimaryTextColor = Color.White
    val SecondaryTextColor = Color(0xFFB0B8C1)
    val InputBackground = Color(0xFF1A1F3A).copy(alpha = 0.5f)
    val LimeAccent = Color(0xFFA3FF12)
    val ErrorColor = Color(0xFFFF3B30)

    // State Management
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val uiState = viewModel.uiState

    // Logic
    val minLength = 6
    val isPasswordValid = newPassword.length >= minLength
    val passwordsMatch = newPassword.isNotEmpty() && newPassword == confirmPassword
    val canSubmit = passwordsMatch && isPasswordValid

    // Error observation
    LaunchedEffect(uiState.errorMessage) {
        if (!uiState.errorMessage.isNullOrBlank()) {
            snackbarHostState.showSnackbar(uiState.errorMessage!!)
            viewModel.clearError()
        }
    }

    // Verify code context
    LaunchedEffect(Unit) {
        if (verificationCode.isEmpty() || verificationCode == "null") {
            scope.launch {
                snackbarHostState.showSnackbar("Error: Verification context missing.")
            }
            delay(1500)
            navController.navigate("ForgetPasswordScreen") {
                popUpTo("SetNewPasswordScreen") { inclusive = true }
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
                    .padding(horizontal = 24.dp)
                    .verticalScroll(rememberScrollState()),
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
                        
                        // Icon/Header
                        Icon(
                            imageVector = Icons.Default.LockReset,
                            contentDescription = "Reset Icon",
                            tint = LimeAccent,
                            modifier = Modifier
                                .size(64.dp)
                                .background(LimeAccent.copy(alpha = 0.1f), RoundedCornerShape(20.dp))
                                .padding(16.dp)
                        )
                        
                        Spacer(modifier = Modifier.height(24.dp))

                        Text(
                            text = "Set New Password",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryTextColor
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Text(
                            text = "Create a unique password to secure your account.",
                            fontSize = 14.sp,
                            color = SecondaryTextColor,
                            modifier = Modifier.padding(horizontal = 8.dp),
                            lineHeight = 20.sp
                        )

                        Spacer(modifier = Modifier.height(32.dp))

                        // New Password Field
                        TextField(
                            value = newPassword,
                            onValueChange = { newPassword = it; errorMessage = null },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .border(1.dp, GlassBorder, RoundedCornerShape(12.dp)),
                            placeholder = { Text("New Password", color = SecondaryTextColor.copy(alpha = 0.5f)) },
                            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = InputBackground,
                                unfocusedContainerColor = InputBackground,
                                focusedTextColor = PrimaryTextColor,
                                unfocusedTextColor = PrimaryTextColor,
                                cursorColor = LimeAccent,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent
                            ),
                            trailingIcon = {
                                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                    Icon(
                                        imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        contentDescription = "Toggle Visibility",
                                        tint = SecondaryTextColor
                                    )
                                }
                            }
                        )

                        // Validation Hint
                        if (newPassword.isNotEmpty() && !isPasswordValid) {
                            Text(
                                text = "Must be at least $minLength characters.",
                                color = ErrorColor,
                                fontSize = 12.sp,
                                modifier = Modifier.fillMaxWidth().padding(start = 8.dp, top = 4.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Confirm Password Field
                        TextField(
                            value = confirmPassword,
                            onValueChange = { confirmPassword = it; errorMessage = null },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .border(1.dp, GlassBorder, RoundedCornerShape(12.dp)),
                            placeholder = { Text("Confirm Password", color = SecondaryTextColor.copy(alpha = 0.5f)) },
                            visualTransformation = if (confirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = InputBackground,
                                unfocusedContainerColor = InputBackground,
                                focusedTextColor = PrimaryTextColor,
                                unfocusedTextColor = PrimaryTextColor,
                                cursorColor = LimeAccent,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent
                            ),
                            trailingIcon = {
                                IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) {
                                    Icon(
                                        imageVector = if (confirmPasswordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        contentDescription = "Toggle Visibility",
                                        tint = SecondaryTextColor
                                    )
                                }
                            }
                        )

                        if (confirmPassword.isNotEmpty() && !passwordsMatch) {
                            Text(
                                text = "Passwords do not match.",
                                color = ErrorColor,
                                fontSize = 12.sp,
                                modifier = Modifier.fillMaxWidth().padding(start = 8.dp, top = 4.dp)
                            )
                        }

                        if (errorMessage != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(errorMessage!!, color = ErrorColor, fontSize = 14.sp)
                        }

                        Spacer(modifier = Modifier.height(32.dp))

                        // Reset Button
                        Button(
                            onClick = {
                                errorMessage = null
                                if (newPassword.isBlank() || confirmPassword.isBlank()) {
                                    errorMessage = "Please fill in both fields."
                                    return@Button
                                }
                                if (newPassword != confirmPassword) {
                                    errorMessage = "Passwords do not match."
                                    return@Button
                                }
                                viewModel.resetPassword(newPassword, confirmPassword) { success, message ->
                                    scope.launch {
                                        if (success) {
                                            snackbarHostState.showSnackbar(message ?: "Password reset successfully!")
                                            delay(800)
                                            navController.navigate("LoginScreen") {
                                                popUpTo(0) { inclusive = true }
                                            }
                                        } else {
                                            errorMessage = message
                                        }
                                    }
                                }
                            },
                            enabled = canSubmit && !uiState.isLoading,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .shadow(12.dp, RoundedCornerShape(12.dp), spotColor = LimeAccent),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                            contentPadding = PaddingValues(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        if (canSubmit && !uiState.isLoading) Brush.horizontalGradient(listOf(LimeAccent, Color(0xFF00E676))) 
                                        else Brush.linearGradient(listOf(Color.Gray, Color.Gray))
                                    )
                                    .then(if (uiState.isLoading) Modifier.blur(2.dp) else Modifier),
                                contentAlignment = Alignment.Center
                            ) {
                                if (uiState.isLoading) {
                                    CircularProgressIndicator(color = Color.Black, modifier = Modifier.size(24.dp))
                                } else {
                                    Text(
                                        "Reset Password",
                                        color = if (canSubmit) Color.Black else Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Cancel Link
                        Text(
                            text = "Cancel",
                            color = SecondaryTextColor,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.clickable { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}