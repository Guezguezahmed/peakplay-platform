package tn.esprit.dam.screens

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import tn.esprit.dam.R
import tn.esprit.dam.data.ApiConfig
import tn.esprit.dam.models.AuthViewModel // <-- CORRECTED IMPORT
import androidx.compose.runtime.LaunchedEffect
import android.content.Intent
import androidx.core.net.toUri
import kotlinx.coroutines.delay
import tn.esprit.dam.components.AnimatedBackground
import tn.esprit.dam.ui.theme.*
import androidx.compose.foundation.border
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.draw.blur
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// -----------------------------------------------------------------------------
// --- PUBLIC ENTRY POINT ---
// -----------------------------------------------------------------------------
@Composable
fun LoginScreen(
    navController: NavController,
    // Inject the ViewModel
    viewModel: AuthViewModel = viewModel()
) {
    val uiState = viewModel.uiState // Get the current state
    val context = LocalContext.current // Used for Toast messages

    // Track previous authentication state to detect changes
    var previousAuthenticated by remember { mutableStateOf(false) }
    
    // ---------------------------------------------------------------------
    // Handle Authentication Success or Failure (Side Effect)
    // ---------------------------------------------------------------------
    LaunchedEffect(uiState.isAuthenticated, uiState.isLoading) {
        android.util.Log.d("LoginScreen", "LaunchedEffect triggered - isAuthenticated: ${uiState.isAuthenticated}, isLoading: ${uiState.isLoading}, previous: $previousAuthenticated")
        
        // Only navigate if authentication state changed from false to true
        if (uiState.isAuthenticated && !previousAuthenticated && !uiState.isLoading) {
            previousAuthenticated = true
            
            // Success: User is authenticated, navigate to Home Screen
            android.util.Log.d("LoginScreen", "=== NAVIGATION TO HOMESCREEN ===")
            android.util.Log.d("LoginScreen", "isAuthenticated = ${uiState.isAuthenticated}")
            android.util.Log.d("LoginScreen", "User: ${uiState.user?.user?.email ?: "N/A"}")
            android.util.Log.d("LoginScreen", "Token present: ${uiState.user?.access_token != null}")

            // Show success message
            Toast.makeText(context, "Login successful! Welcome back.", Toast.LENGTH_SHORT).show()
            
            // Small delay to ensure state is fully updated and UI is ready
            delay(300)
            
            // Navigate to HomeScreen and clear back stack
            try {
                android.util.Log.d("LoginScreen", "Attempting navigation to HomeScreen...")
                val currentRoute = navController.currentBackStackEntry?.destination?.route
                android.util.Log.d("LoginScreen", "Current route before navigation: $currentRoute")
                
                // Use withContext to ensure we're on the main thread
                withContext(Dispatchers.Main) {
                    navController.navigate("HomeScreen") {
                        // Clear the entire back stack up to and including LoginScreen
                        popUpTo("LoginScreen") { inclusive = true }
                        // Prevent multiple instances
                        launchSingleTop = true
                        // Clear any previous navigation state
                        restoreState = false
                    }
                }
                android.util.Log.d("LoginScreen", "Navigation command sent to HomeScreen")
                
                // Verify navigation happened
                delay(300)
                val newRoute = navController.currentBackStackEntry?.destination?.route
                android.util.Log.d("LoginScreen", "Current route after navigation: $newRoute")
                
                if (newRoute != "HomeScreen") {
                    android.util.Log.e("LoginScreen", "Navigation failed! Still on route: $newRoute")
                    // Try alternative navigation method - clear entire stack
                    withContext(Dispatchers.Main) {
                        navController.navigate("HomeScreen") {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                } else {
                    android.util.Log.d("LoginScreen", "✅ Navigation successful! Now on HomeScreen")
                }
            } catch (e: Exception) {
                android.util.Log.e("LoginScreen", "Navigation error: ${e.message}")
                android.util.Log.e("LoginScreen", "Error type: ${e.javaClass.simpleName}")
                e.printStackTrace()
                
                // Fallback: try simple navigation
                try {
                    withContext(Dispatchers.Main) {
                        navController.navigate("HomeScreen")
                    }
                } catch (e2: Exception) {
                    android.util.Log.e("LoginScreen", "Fallback navigation also failed: ${e2.message}")
                }
            }
        } else if (!uiState.isAuthenticated) {
            previousAuthenticated = false
        }
    }
    
    // Separate LaunchedEffect for error messages
    LaunchedEffect(uiState.errorMessage) {
        if (uiState.errorMessage != null && !uiState.isAuthenticated) {
            val message = uiState.errorMessage
            android.util.Log.d("LoginScreen", "Error message received: $message")
            
            // Check if error is about email verification
            val isEmailVerificationError = message.contains("vérifier votre adresse email", ignoreCase = true) ||
                message.contains("verify your email", ignoreCase = true) ||
                message.contains("email verification", ignoreCase = true) ||
                message.contains("vérifiez votre boîte", ignoreCase = true)
            
            if (!isEmailVerificationError) {
                // For non-verification errors, show Toast and auto-clear after a delay
                Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                // Auto-clear error after 5 seconds for non-verification errors
                delay(5000)
                viewModel.clearError()
            }
            // For email verification errors, keep the error visible in the UI banner
            // so the user can see the resend button
        }
    }

    LoginScreenContent(
        navController = navController,
        viewModel = viewModel,
        // The type reference here also changes to tn.esprit.dam.models.AuthUiState
        uiState = uiState
    )
}

// -----------------------------------------------------------------------------
// --- CONTENT COMPOSABLE ---
// -----------------------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreenContent(
    navController: NavController,
    viewModel: AuthViewModel,
    uiState: tn.esprit.dam.models.AuthUiState
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var rememberMe by remember { mutableStateOf(false) }
    var passwordVisible by remember { mutableStateOf(false) }
    var showResendVerification by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val BASE_API_URL = ApiConfig.WEB_BASE_URL

    // Premium Theme Config
    val GlassCardColor = Color(0xFF131728).copy(alpha = 0.7f) // Dark glass
    val GlassBorder = Color.White.copy(alpha = 0.1f)
    val PrimaryTextColor = Color.White
    val SecondaryTextColor = Color(0xFFB0B8C1)
    val InputBackground = Color(0xFF1A1F3A).copy(alpha = 0.5f)

    Box(modifier = Modifier.fillMaxSize()) {
        // 1. Animated Background
        AnimatedBackground()

        // 2. Main Content (Scrollable for smaller screens)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding() // Avoid bottom nav overlap
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.height(20.dp))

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
                    
                    // Logo / Illustration
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .shadow(20.dp, CircleShape, spotColor = LimeGreen.copy(alpha = 0.5f))
                            .clip(CircleShape)
                            .background(Color(0xFF0A0E27)),
                        contentAlignment = Alignment.Center
                    ) {
                         Image(
                            painter = painterResource(id = R.drawable.login_illustration),
                            contentDescription = "Login Illustration",
                            modifier = Modifier.size(60.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = "Welcome Back",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryTextColor
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Text(
                        text = "Sign in to access your account",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SecondaryTextColor
                    )

                    Spacer(modifier = Modifier.height(32.dp))

                    // Error Banner (Glass Style)
                    if (uiState.errorMessage != null) {
                        val message = uiState.errorMessage
                        val isSuccess = message.contains("success", ignoreCase = true)
                        val isVerification = message.contains("verify", ignoreCase = true) || message.contains("vérifier", ignoreCase = true)

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSuccess) Color(0x3300C853) else Color(0x33FF3B30))
                                .border(1.dp, if (isSuccess) Color(0xFF00C853) else Color(0xFFFF3B30), RoundedCornerShape(12.dp))
                                .padding(12.dp)
                        ) {
                            Text(
                                text = message,
                                color = PrimaryTextColor,
                                fontSize = 13.sp,
                                modifier = Modifier.fillMaxWidth()
                            )
                            IconButton(
                                onClick = { viewModel.clearError() },
                                modifier = Modifier.align(Alignment.CenterEnd).size(20.dp)
                            ) {
                                Icon(Icons.Default.Close, "Close", tint = PrimaryTextColor)
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    // Email Field
                    TextField(
                        value = email,
                        onValueChange = { email = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, GlassBorder, RoundedCornerShape(16.dp))
                            .clip(RoundedCornerShape(16.dp)),
                        placeholder = { Text("Email", color = SecondaryTextColor.copy(alpha = 0.5f)) },
                         colors = TextFieldDefaults.colors(
                            focusedContainerColor = InputBackground,
                            unfocusedContainerColor = InputBackground,
                            focusedTextColor = PrimaryTextColor,
                            unfocusedTextColor = PrimaryTextColor,
                            cursorColor = LimeGreen,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        ),
                        trailingIcon = { Icon(Icons.Default.Email, null, tint = SecondaryTextColor) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Password Field
                    TextField(
                        value = password,
                        onValueChange = { password = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, GlassBorder, RoundedCornerShape(16.dp))
                            .clip(RoundedCornerShape(16.dp)),
                        placeholder = { Text("Password", color = SecondaryTextColor.copy(alpha = 0.5f)) },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = InputBackground,
                            unfocusedContainerColor = InputBackground,
                            focusedTextColor = PrimaryTextColor,
                            unfocusedTextColor = PrimaryTextColor,
                            cursorColor = LimeGreen,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        ),
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    null,
                                    tint = SecondaryTextColor
                                )
                            }
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                        singleLine = true
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))

                    // Remember & Forgot Password
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = rememberMe,
                                onCheckedChange = { rememberMe = it },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = LimeGreen,
                                    uncheckedColor = SecondaryTextColor,
                                    checkmarkColor = Color.Black
                                )
                            )
                            Text("Remember me", color = SecondaryTextColor, fontSize = 12.sp)
                        }
                        TextButton(onClick = { navController.navigate("ForgotPasswordScreen") }) {
                            Text("Forgot Password?", color = LimeGreen, fontSize = 12.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Login Button (Gradient)
                    Button(
                        onClick = { viewModel.login(email, password, rememberMe) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .shadow(12.dp, RoundedCornerShape(16.dp), spotColor = LimeGreen),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        contentPadding = PaddingValues(),
                        shape = RoundedCornerShape(16.dp),
                        enabled = !uiState.isLoading
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Brush.horizontalGradient(listOf(LimeGreen, Color(0xFF00E676))))
                                .then(if (uiState.isLoading) Modifier.blur(2.dp) else Modifier),
                            contentAlignment = Alignment.Center
                        ) {
                            if (uiState.isLoading) {
                                CircularProgressIndicator(color = Color.Black, modifier = Modifier.size(24.dp))
                            } else {
                                Text("Login", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                            }
                        }
                    }

                    // Resend Verification (Conditional)
                    LaunchedEffect(uiState.errorMessage) {
                         val msg = uiState.errorMessage ?: ""
                         showResendVerification = msg.contains("verify", ignoreCase = true) || msg.contains("vérifier", ignoreCase = true)
                    }

                    if (showResendVerification) {
                        Spacer(modifier = Modifier.height(16.dp))
                        OutlinedButton(
                            onClick = { if (email.isNotBlank()) viewModel.resendVerificationEmail(email) },
                            modifier = Modifier.fillMaxWidth(),
                            border = BorderStroke(1.dp, LimeGreen),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = LimeGreen)
                        ) {
                            Text("Resend Verification Email")
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                    
                    // Divider
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        HorizontalDivider(modifier = Modifier.weight(1f), color = GlassBorder)
                        Text("  Or continue with  ", color = SecondaryTextColor, fontSize = 12.sp)
                        HorizontalDivider(modifier = Modifier.weight(1f), color = GlassBorder)
                    }
                    
                    Spacer(modifier = Modifier.height(24.dp))

                    // Social Buttons (Glass)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                         // Google
                         Box(
                             modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .padding(end = 8.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(InputBackground)
                                .clickable {
                                    val intent = Intent(Intent.ACTION_VIEW, ("$BASE_API_URL/api/v1/auth/google").toUri())
                                    context.startActivity(intent)
                                }
                                .border(1.dp, GlassBorder, RoundedCornerShape(12.dp)),
                             contentAlignment = Alignment.Center
                         ) {
                             Row(verticalAlignment = Alignment.CenterVertically) {
                                 Icon(painterResource(R.drawable.google), null, tint = Color.Unspecified, modifier = Modifier.size(24.dp))
                                 Spacer(modifier = Modifier.width(8.dp))
                                 Text("Google", color = PrimaryTextColor, fontWeight = FontWeight.Medium)
                             }
                         }

                         // Facebook
                         Box(
                             modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .padding(start = 8.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(InputBackground)
                                .clickable {
                                    val intent = Intent(Intent.ACTION_VIEW, ("$BASE_API_URL/auth/facebook").toUri())
                                    context.startActivity(intent)
                                }
                                .border(1.dp, GlassBorder, RoundedCornerShape(12.dp)),
                             contentAlignment = Alignment.Center
                         ) {
                             Row(verticalAlignment = Alignment.CenterVertically) {
                                  Icon(painterResource(R.drawable.facebook), null, tint = Color(0xFF1877F2), modifier = Modifier.size(24.dp))
                                  Spacer(modifier = Modifier.width(8.dp))
                                  Text("Facebook", color = PrimaryTextColor, fontWeight = FontWeight.Medium)
                             }
                         }
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    // Sign Up Link
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Don't have an account? ", color = SecondaryTextColor)
                        Text(
                            "Sign Up", 
                            color = LimeGreen, 
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable { navController.navigate("SignupScreen") }
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}


@Preview(showBackground = true, widthDp = 360, heightDp = 720)
@Composable
fun LoginScreenPreview() {
    MaterialTheme {
        LoginScreen(navController = rememberNavController())
    }
}