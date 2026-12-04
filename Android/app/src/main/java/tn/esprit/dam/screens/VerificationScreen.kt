package tn.esprit.dam.screens

import android.os.CountDownTimer
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MarkEmailUnread
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import tn.esprit.dam.components.AnimatedBackground
import tn.esprit.dam.models.AuthViewModel

// ----------------------------------------------------------------------------------
// --- Verification Screen Redesigned for Premium Theme ---
// ----------------------------------------------------------------------------------
@Composable
fun VerificationScreen(
    navController: NavController,
    viewModel: AuthViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
    isDarkTheme: Boolean = true, // Force Dark Theme
    onToggleTheme: () -> Unit = {}
) {
    VerificationScreenContent(navController, viewModel)
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VerificationScreenContent(navController: NavController, viewModel: AuthViewModel) {
    // Premium Theme Setup
    val GlassCardColor = Color(0xFF131728).copy(alpha = 0.7f)
    val GlassBorder = Color.White.copy(alpha = 0.1f)
    val PrimaryTextColor = Color.White
    val SecondaryTextColor = Color(0xFFB0B8C1)
    val InputBackground = Color(0xFF1A1F3A).copy(alpha = 0.5f)
    val LimeAccent = Color(0xFFA3FF12)
    val CyanAccent = Color(0xFF00D9FF)
    
    // Constants
    val codeLength = 6
    val codeGradient = Brush.horizontalGradient(listOf(LimeAccent, CyanAccent))

    // State
    var otpCode by remember { mutableStateOf(List(codeLength) { "" }) }
    var timeLeft by remember { mutableStateOf(30) }
    var timerRunning by remember { mutableStateOf(false) }

    val focusRequesters = remember { List(codeLength) { FocusRequester() } }
    val focusManager = LocalFocusManager.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val pendingEmail = viewModel.pendingVerificationEmail ?: viewModel.uiState.user?.user?.email

    // Timer Logic
    LaunchedEffect(timerRunning) {
        if (timerRunning) {
            val timer = object : CountDownTimer(timeLeft * 1000L, 1000L) {
                override fun onTick(millisUntilFinished: Long) { timeLeft = (millisUntilFinished / 1000).toInt() }
                override fun onFinish() { timeLeft = 0; timerRunning = false }
            }
            timer.start()
        }
    }

    LaunchedEffect(Unit) {
        timerRunning = true
        focusRequesters.first().requestFocus()
        viewModel.loadPendingVerificationEmail()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedBackground()

        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = { SnackbarHost(snackbarHostState) },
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
                        
                        // Icon
                        Icon(
                            imageVector = Icons.Default.MarkEmailUnread,
                            contentDescription = "Verify",
                            tint = LimeAccent,
                            modifier = Modifier
                                .size(64.dp)
                                .background(LimeAccent.copy(alpha = 0.1f), RoundedCornerShape(20.dp))
                                .padding(16.dp)
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        Text(
                            text = "Verify Email",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryTextColor
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        val annotatedDescription = buildAnnotatedString {
                            withStyle(style = SpanStyle(color = SecondaryTextColor, fontSize = 14.sp)) {
                                append("Enter the 6-digit code sent to\n")
                            }
                            withStyle(style = SpanStyle(color = PrimaryTextColor, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)) {
                                append(pendingEmail ?: "your email")
                            }
                        }
                        Text(
                            text = annotatedDescription,
                            textAlign = TextAlign.Center,
                            lineHeight = 20.sp
                        )

                        Spacer(modifier = Modifier.height(32.dp))

                        // OTP Inputs
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            otpCode.forEachIndexed { index, digit ->
                                val isFocused = digit.isNotEmpty() // Simple check, or track focus state
                                BasicTextField(
                                    value = digit,
                                    onValueChange = { newValue ->
                                        if (newValue.isEmpty() && digit.isEmpty() && index > 0) {
                                            val newOtpCode = otpCode.toMutableList()
                                            newOtpCode[index - 1] = ""
                                            otpCode = newOtpCode
                                            focusRequesters[index - 1].requestFocus()
                                        }
                                        else if (newValue.length <= 1 && newValue.all { it.isDigit() }) {
                                            val newOtpCode = otpCode.toMutableList()
                                            newOtpCode[index] = newValue
                                            otpCode = newOtpCode

                                            if (newValue.isNotEmpty() && index < codeLength - 1) {
                                                focusRequesters[index + 1].requestFocus()
                                            } else if (index == codeLength - 1 && newValue.isNotEmpty()) {
                                                focusManager.clearFocus()
                                            }
                                        }
                                    },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier
                                        .size(45.dp) // Slightly smaller specifically for this layout
                                        .focusRequester(focusRequesters[index]),
                                    textStyle = MaterialTheme.typography.headlineSmall.copy(
                                        color = if(digit.isNotEmpty()) Color.Black else PrimaryTextColor,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 20.sp,
                                        textAlign = TextAlign.Center
                                    ),
                                    decorationBox = { innerTextField ->
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(brush = if(digit.isNotEmpty()) codeGradient else Brush.linearGradient(listOf(InputBackground, InputBackground))) // Active gradient
                                                .border(1.dp, if(digit.isNotEmpty()) Color.Transparent else GlassBorder, RoundedCornerShape(12.dp))
                                        ) {
                                            innerTextField()
                                        }
                                    }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(40.dp))

                        // Verify Button
                        val isVerifyEnabled = otpCode.all { it.isNotEmpty() }
                        Button(
                            onClick = {
                                val fullCode = otpCode.joinToString("")
                                if (fullCode.length == codeLength && fullCode.all { it.isDigit() }) {
                                    if (viewModel.pendingIsForPasswordReset) {
                                        viewModel.verifyForgotPasswordCode(fullCode) { success, message ->
                                            scope.launch {
                                                if (success) {
                                                    snackbarHostState.showSnackbar(message ?: "Code verified!")
                                                    delay(600)
                                                    navController.navigate("SetNewPasswordScreen") {
                                                        popUpTo("VerificationScreen") { inclusive = true }
                                                    }
                                                } else {
                                                    snackbarHostState.showSnackbar(message ?: "Verification failed.")
                                                }
                                            }
                                        }
                                    } else {
                                        viewModel.verifyEmail(fullCode) { success, message ->
                                            scope.launch {
                                                if (success) {
                                                    snackbarHostState.showSnackbar(message ?: "Verification successful!")
                                                    delay(600)
                                                    navController.navigate("LoginScreen") {
                                                        popUpTo("VerificationScreen") { inclusive = true }
                                                    }
                                                } else {
                                                    snackbarHostState.showSnackbar(message ?: "Verification failed.")
                                                }
                                            }
                                        }
                                    }
                                } else {
                                    scope.launch { snackbarHostState.showSnackbar("Enter complete 6-digit code.") }
                                }
                            },
                            enabled = isVerifyEnabled,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .shadow(if (isVerifyEnabled) 12.dp else 0.dp, RoundedCornerShape(12.dp), spotColor = LimeAccent),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                            contentPadding = PaddingValues(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        if (isVerifyEnabled) Brush.horizontalGradient(listOf(LimeAccent, Color(0xFF00E676)))
                                        else Brush.linearGradient(listOf(Color.Gray, Color.Gray))
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "Verify",
                                    color = if (isVerifyEnabled) Color.Black else Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // Resend Logic
                         Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "Didn't receive code?",
                                color = SecondaryTextColor,
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            if (timerRunning) {
                                Text(
                                    text = "Resend in ${String.format("%02d", timeLeft)}s",
                                    color = LimeAccent,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            } else {
                                Text(
                                    text = "Resend Code",
                                    color = CyanAccent,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    modifier = Modifier.clickable {
                                         val emailToResend = pendingEmail
                                        if (emailToResend != null) {
                                            if (viewModel.pendingIsForPasswordReset) {
                                                viewModel.forgotPassword(emailToResend) { s, m ->
                                                    scope.launch { snackbarHostState.showSnackbar(m ?: if (s) "Code sent" else "Failed to resend") }
                                                }
                                            } else {
                                                viewModel.resendVerificationEmail(emailToResend)
                                            }
                                        }
                                        timeLeft = 30
                                        timerRunning = true
                                        otpCode = List(codeLength) { "" }
                                        focusRequesters.first().requestFocus()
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

@Preview(showBackground = true, widthDp = 360, heightDp = 720)
@Composable
fun VerificationScreenPreview() {
    VerificationScreen(navController = rememberNavController())
}