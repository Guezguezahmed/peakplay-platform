package tn.esprit.dam.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class EditType {
    NAME, EMAIL, PHONE, PASSWORD
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditAccountScreen(
    navController: NavController,
    editType: EditType
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    
    // Dynamic user data
    var currentUser by remember { mutableStateOf<tn.esprit.dam.models.User?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var isSaving by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }
    
    // Form fields
    var oldValue by remember { mutableStateOf("") }
    var newValue by remember { mutableStateOf("") }
    var confirmValue by remember { mutableStateOf("") }
    
    // Password visibility
    var oldPasswordVisible by remember { mutableStateOf(false) }
    var newPasswordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }
    
    // Fetch user data
    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            try {
                val app = context.applicationContext as android.app.Application
                val repo = tn.esprit.dam.data.AuthRepository(app)
                currentUser = repo.getUser()
                
                // Set old value based on edit type
                oldValue = when (editType) {
                    EditType.NAME -> "${currentUser?.prenom ?: ""} ${currentUser?.nom ?: ""}".trim()
                    EditType.EMAIL -> currentUser?.email ?: ""
                    EditType.PHONE -> currentUser?.tel ?: ""
                    EditType.PASSWORD -> "" // Don't show old password
                }
            } catch (e: Exception) {
                android.util.Log.e("EditAccount", "Error fetching user", e)
                errorMessage = "Failed to load user data"
            } finally {
                isLoading = false
            }
        }
    }
    
    // Get title and subtitle based on edit type
    val title = when (editType) {
        EditType.NAME -> "Edit Profile"
        EditType.EMAIL -> "Change Email"
        EditType.PHONE -> "Change Phone"
        EditType.PASSWORD -> "Change Password"
    }
    
    val subtitle = when (editType) {
        EditType.NAME -> "Update your name"
        EditType.EMAIL -> "Update your email address"
        EditType.PHONE -> "Update your phone number"
        EditType.PASSWORD -> "Update your password"
    }
    
    // Theme colors
    val backgroundColor = Color(0xFF1A1F3A)
    val cardBackground = Color(0xFF242A45)
    val inputBackground = Color(0xFF2E3548)
    
    // Validation
    val isValid = when (editType) {
        EditType.NAME -> newValue.isNotBlank() && newValue != oldValue
        EditType.EMAIL -> newValue.isNotBlank() && 
                         android.util.Patterns.EMAIL_ADDRESS.matcher(newValue).matches() &&
                         newValue != oldValue
        EditType.PHONE -> newValue.isNotBlank() && newValue != oldValue
        EditType.PASSWORD -> oldValue.isNotBlank() && 
                            newValue.isNotBlank() && 
                            newValue == confirmValue &&
                            newValue.length >= 6
    }
    
    // Save function
    val onSave = {
        if (isValid) {
            isSaving = true
            errorMessage = null
            successMessage = null
            
            coroutineScope.launch {
                try {
                    val app = context.applicationContext as android.app.Application
                    val repo = tn.esprit.dam.data.AuthRepository(app)
                    val userId = currentUser?._id ?: throw Exception("User ID not found")
                    val token = repo.getToken() ?: throw Exception("Auth token not found")
                    
                    // Create Retrofit service
                    val authService = tn.esprit.dam.data.RetrofitClient
                        .getRetrofit(context)
                        .create(tn.esprit.dam.data.AuthService::class.java)
                    
                    // Prepare update data based on edit type
                    val updates: Map<String, Any> = when (editType) {
                        EditType.NAME -> {
                            // Split the new name into first and last name
                            val nameParts = newValue.trim().split(" ", limit = 2)
                            mapOf(
                                "prenom" to (nameParts.getOrNull(0) ?: newValue),
                                "nom" to (nameParts.getOrNull(1) ?: "")
                            )
                        }
                        EditType.EMAIL -> mapOf("email" to newValue)
                        EditType.PHONE -> mapOf("tel" to (newValue.toIntOrNull() ?: 0))
                        EditType.PASSWORD -> mapOf("password" to newValue)
                    }
                    
                    // Make API call
                    val response = withContext(Dispatchers.IO) {
                        authService.updateUser(userId, updates)
                    }
                    
                    if (response.isSuccessful) {
                        // Update successful, refresh local user data
                        response.body()?.let { updatedUser ->
                            repo.saveUser(updatedUser)
                        }
                        
                        withContext(Dispatchers.Main) {
                            successMessage = when (editType) {
                                EditType.NAME -> "Name updated successfully"
                                EditType.EMAIL -> "Email updated successfully"
                                EditType.PHONE -> "Phone updated successfully"
                                EditType.PASSWORD -> "Password changed successfully"
                            }
                            
                            // Navigate back after short delay
                            kotlinx.coroutines.delay(1500)
                            navController.popBackStack()
                        }
                    } else {
                        withContext(Dispatchers.Main) {
                            errorMessage = "Failed to update: ${response.message()}"
                            isSaving = false
                        }
                    }
                } catch (e: Exception) {
                    android.util.Log.e("EditAccount", "Error updating user", e)
                    withContext(Dispatchers.Main) {
                        errorMessage = "Failed to update. Please try again."
                        isSaving = false
                    }
                }
            }
        }
    }
    
    Scaffold(
        containerColor = backgroundColor,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = title,
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = subtitle,
                            color = Color.White.copy(alpha = 0.6f),
                            fontSize = 14.sp
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = backgroundColor
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(24.dp))
            
            // Error/Success Messages
            errorMessage?.let { message ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFEF5350).copy(alpha = 0.2f)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Error,
                            contentDescription = null,
                            tint = Color(0xFFEF5350),
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = message,
                            color = Color(0xFFEF5350),
                            fontSize = 14.sp
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
            
            successMessage?.let { message ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFF4CAF50).copy(alpha = 0.2f)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = Color(0xFF4CAF50),
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = message,
                            color = Color(0xFF4CAF50),
                            fontSize = 14.sp
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
            
            // Form Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = cardBackground)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp)
                ) {
                    when (editType) {
                        EditType.NAME -> {
                            // Old Name (Read-only)
                            Text(
                                text = "Current Name",
                                color = Color.White.copy(alpha = 0.6f),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = oldValue,
                                onValueChange = {},
                                modifier = Modifier.fillMaxWidth(),
                                enabled = false,
                                colors = OutlinedTextFieldDefaults.colors(
                                    disabledTextColor = Color.White.copy(alpha = 0.5f),
                                    disabledBorderColor = inputBackground,
                                    disabledContainerColor = inputBackground
                                ),
                                shape = RoundedCornerShape(12.dp)
                            )
                            
                            Spacer(modifier = Modifier.height(24.dp))
                            
                            // New Name
                            Text(
                                text = "New Name",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = newValue,
                                onValueChange = { newValue = it },
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = { Text("Enter new name", color = Color.White.copy(alpha = 0.3f)) },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedBorderColor = Color(0xFF4CAF50),
                                    unfocusedBorderColor = inputBackground,
                                    focusedContainerColor = inputBackground,
                                    unfocusedContainerColor = inputBackground
                                ),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true
                            )
                        }
                        
                        EditType.EMAIL -> {
                            // Old Email (Read-only)
                            Text(
                                text = "Current Email",
                                color = Color.White.copy(alpha = 0.6f),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = oldValue,
                                onValueChange = {},
                                modifier = Modifier.fillMaxWidth(),
                                enabled = false,
                                colors = OutlinedTextFieldDefaults.colors(
                                    disabledTextColor = Color.White.copy(alpha = 0.5f),
                                    disabledBorderColor = inputBackground,
                                    disabledContainerColor = inputBackground
                                ),
                                shape = RoundedCornerShape(12.dp)
                            )
                            
                            Spacer(modifier = Modifier.height(24.dp))
                            
                            // New Email
                            Text(
                                text = "New Email",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = newValue,
                                onValueChange = { newValue = it },
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = { Text("Enter new email", color = Color.White.copy(alpha = 0.3f)) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedBorderColor = Color(0xFF00BCD4),
                                    unfocusedBorderColor = inputBackground,
                                    focusedContainerColor = inputBackground,
                                    unfocusedContainerColor = inputBackground
                                ),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true
                            )
                        }
                        
                        EditType.PHONE -> {
                            // Old Phone (Read-only)
                            Text(
                                text = "Current Phone",
                                color = Color.White.copy(alpha = 0.6f),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = oldValue,
                                onValueChange = {},
                                modifier = Modifier.fillMaxWidth(),
                                enabled = false,
                                colors = OutlinedTextFieldDefaults.colors(
                                    disabledTextColor = Color.White.copy(alpha = 0.5f),
                                    disabledBorderColor = inputBackground,
                                    disabledContainerColor = inputBackground
                                ),
                                shape = RoundedCornerShape(12.dp)
                            )
                            
                            Spacer(modifier = Modifier.height(24.dp))
                            
                            // New Phone
                            Text(
                                text = "New Phone",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = newValue,
                                onValueChange = { newValue = it },
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = { Text("Enter new phone number", color = Color.White.copy(alpha = 0.3f)) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedBorderColor = Color(0xFF9C27B0),
                                    unfocusedBorderColor = inputBackground,
                                    focusedContainerColor = inputBackground,
                                    unfocusedContainerColor = inputBackground
                                ),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true
                            )
                        }
                        
                        EditType.PASSWORD -> {
                            // Old Password
                            Text(
                                text = "Current Password",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = oldValue,
                                onValueChange = { oldValue = it },
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = { Text("Enter current password", color = Color.White.copy(alpha = 0.3f)) },
                                visualTransformation = if (oldPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                trailingIcon = {
                                    IconButton(onClick = { oldPasswordVisible = !oldPasswordVisible }) {
                                        Icon(
                                            if (oldPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                            contentDescription = "Toggle password visibility",
                                            tint = Color.White.copy(alpha = 0.6f)
                                        )
                                    }
                                },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedBorderColor = Color(0xFFFF9800),
                                    unfocusedBorderColor = inputBackground,
                                    focusedContainerColor = inputBackground,
                                    unfocusedContainerColor = inputBackground
                                ),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true
                            )
                            
                            Spacer(modifier = Modifier.height(20.dp))
                            
                            // New Password
                            Text(
                                text = "New Password",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = newValue,
                                onValueChange = { newValue = it },
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = { Text("Enter new password", color = Color.White.copy(alpha = 0.3f)) },
                                visualTransformation = if (newPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                trailingIcon = {
                                    IconButton(onClick = { newPasswordVisible = !newPasswordVisible }) {
                                        Icon(
                                            if (newPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                            contentDescription = "Toggle password visibility",
                                            tint = Color.White.copy(alpha = 0.6f)
                                        )
                                    }
                                },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedBorderColor = Color(0xFFFF9800),
                                    unfocusedBorderColor = inputBackground,
                                    focusedContainerColor = inputBackground,
                                    unfocusedContainerColor = inputBackground
                                ),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true
                            )
                            
                            Spacer(modifier = Modifier.height(20.dp))
                            
                            // Confirm Password
                            Text(
                                text = "Confirm New Password",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = confirmValue,
                                onValueChange = { confirmValue = it },
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = { Text("Confirm new password", color = Color.White.copy(alpha = 0.3f)) },
                                visualTransformation = if (confirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                trailingIcon = {
                                    IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) {
                                        Icon(
                                            if (confirmPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                            contentDescription = "Toggle password visibility",
                                            tint = Color.White.copy(alpha = 0.6f)
                                        )
                                    }
                                },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedBorderColor = Color(0xFFFF9800),
                                    unfocusedBorderColor = inputBackground,
                                    focusedContainerColor = inputBackground,
                                    unfocusedContainerColor = inputBackground
                                ),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true,
                                isError = confirmValue.isNotBlank() && confirmValue != newValue
                            )
                            
                            if (confirmValue.isNotBlank() && confirmValue != newValue) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Passwords do not match",
                                    color = Color(0xFFEF5350),
                                    fontSize = 12.sp
                                )
                            }
                            
                            if (newValue.isNotBlank() && newValue.length < 6) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Password must be at least 6 characters",
                                    color = Color(0xFFFFeb3B),
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Save Button
            Button(
                onClick = onSave,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                enabled = isValid && !isSaving,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = when (editType) {
                        EditType.NAME -> Color(0xFF4CAF50)
                        EditType.EMAIL -> Color(0xFF00BCD4)
                        EditType.PHONE -> Color(0xFF9C27B0)
                        EditType.PASSWORD -> Color(0xFFFF9800)
                    },
                    disabledContainerColor = Color.White.copy(alpha = 0.2f)
                )
            ) {
                if (isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = "Save Changes",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
