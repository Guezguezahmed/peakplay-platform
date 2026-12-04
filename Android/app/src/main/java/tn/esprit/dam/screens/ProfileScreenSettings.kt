package tn.esprit.dam.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import tn.esprit.dam.models.AuthViewModel
import tn.esprit.dam.ui.theme.DAMTheme

// Data model for setting items
private data class SettingItemData(
    val icon: ImageVector,
    val iconColor: Color,
    val title: String,
    val subtitle: String,
    val onClick: () -> Unit
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreenSettings(
    navController: NavController,
    darkTheme: Boolean,
    onThemeToggle: () -> Unit,
    viewModel: AuthViewModel = viewModel()
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val imageUploadService = androidx.compose.runtime.remember { tn.esprit.dam.services.ImageUploadService(context) }

    // Dynamic user data
    var currentUser by remember { mutableStateOf<tn.esprit.dam.models.User?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showImagePicker by remember { mutableStateOf(false) }
    var isUploadingAvatar by remember { mutableStateOf(false) }
    var avatarUrl by remember { mutableStateOf<String?>(null) }

    // Fetch user data
    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            try {
                val app = context.applicationContext as android.app.Application
                val repo = tn.esprit.dam.data.AuthRepository(app)
                currentUser = repo.getUser()
                avatarUrl = currentUser?.avatar
            } catch (e: Exception) {
                android.util.Log.e("ProfileSettings", "Error fetching user", e)
            } finally {
                isLoading = false
            }
        }
    }

    val userName = "${currentUser?.prenom ?: ""} ${currentUser?.nom ?: ""}".trim().ifEmpty { "John Doe" }
    val userRole = when (currentUser?.role) {
        "OWNER" -> "Academy Owner"
        "JOUEUR" -> "Player"
        "COACH" -> "Coach"
        "ARBITRE" -> "Referee"
        else -> "User"
    }
    val userEmail = currentUser?.email ?: "john@example.com"
    val userPhone = currentUser?.tel ?: "+1 234 567 8900"

    // Get initials from name
    val initials = userName.split(" ")
        .mapNotNull { it.firstOrNull()?.toString() }
        .take(2)
        .joinToString("")
        .uppercase()

    // Theme colors
    val backgroundColor = Color(0xFF1A1F3A)
    val cardBackground = Color(0xFF242A45)
    val dividerColor = Color(0xFF2E3548)

    // Account settings
    val accountSettings = remember(userName, userEmail, userPhone) {
        listOf(
            SettingItemData(
                icon = Icons.Default.Person,
                iconColor = Color(0xFF4CAF50),
                title = "Edit Profile",
                subtitle = userName,
                onClick = { navController.navigate("EditAccountScreen/NAME") }
            ),
            SettingItemData(
                icon = Icons.Default.Email,
                iconColor = Color(0xFF00BCD4),
                title = "Email",
                subtitle = userEmail,
                onClick = { navController.navigate("EditAccountScreen/EMAIL") }
            ),
            SettingItemData(
                icon = Icons.Default.Phone,
                iconColor = Color(0xFF9C27B0),
                title = "Phone",
                subtitle = userPhone,
                onClick = { navController.navigate("EditAccountScreen/PHONE") }
            ),
            SettingItemData(
                icon = Icons.Default.Lock,
                iconColor = Color(0xFFFF9800),
                title = "Change Password",
                subtitle = "••••••••",
                onClick = { navController.navigate("EditAccountScreen/PASSWORD") }
            )
        )
    }

    Scaffold(
        containerColor = backgroundColor
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            // Header
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                    Column(modifier = Modifier.padding(start = 8.dp)) {
                        Text(
                            text = "Settings",
                            color = Color.White,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Manage your account",
                            color = Color.White.copy(alpha = 0.6f),
                            fontSize = 14.sp
                        )
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }

            // Profile Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = cardBackground)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Avatar - clickable to change
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clickable { showImagePicker = true },
                            contentAlignment = Alignment.Center
                        ) {
                            // Use UserAvatar component
                            tn.esprit.dam.components.UserAvatar(
                                avatarUrl = avatarUrl,
                                userName = userName,
                                size = 56.dp,
                                showBorder = false
                            )

                            // Upload indicator
                            if (isUploadingAvatar) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape)
                                        .background(Color.Black.copy(alpha = 0.5f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(24.dp),
                                        color = Color.White,
                                        strokeWidth = 2.dp
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = userName,
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = userRole,
                                color = Color.White.copy(alpha = 0.6f),
                                fontSize = 14.sp
                            )
                        }

                        // Camera icon to change avatar
                        IconButton(onClick = { showImagePicker = true }) {
                            Icon(
                                Icons.Default.CameraAlt,
                                contentDescription = "Change Avatar",
                                tint = Color.White.copy(alpha = 0.6f),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(32.dp))
            }

            // Account Section
            item {
                Text(
                    text = "Account",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = cardBackground)
                ) {
                    Column {
                        accountSettings.forEachIndexed { index, item ->
                            SettingRow(
                                item = item,
                                showDivider = index < accountSettings.lastIndex,
                                dividerColor = dividerColor
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(32.dp))
            }

            // Preferences Section
            item {
                Text(
                    text = "Preferences",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = cardBackground)
                ) {
                    Column {
                        // Notifications
                        SettingRow(
                            item = SettingItemData(
                                icon = Icons.Default.Notifications,
                                iconColor = Color(0xFFFFC107),
                                title = "Notifications",
                                subtitle = "Enabled",
                                onClick = { /* Navigate to notifications */ }
                            ),
                            showDivider = true,
                            dividerColor = dividerColor
                        )

                        // Theme Toggle
                        ThemeToggleRow(
                            darkTheme = darkTheme,
                            onToggle = onThemeToggle,
                            showDivider = true,
                            dividerColor = dividerColor
                        )

                        // Language
                        SettingRow(
                            item = SettingItemData(
                                icon = Icons.Default.Language,
                                iconColor = Color(0xFF00BCD4),
                                title = "Language",
                                subtitle = "English",
                                onClick = { /* Navigate to language */ }
                            ),
                            showDivider = true,
                            dividerColor = dividerColor
                        )

                        // Privacy
                        SettingRow(
                            item = SettingItemData(
                                icon = Icons.Default.Security,
                                iconColor = Color(0xFF9C27B0),
                                title = "Privacy",
                                subtitle = "Public",
                                onClick = { /* Navigate to privacy */ }
                            ),
                            showDivider = false,
                            dividerColor = dividerColor
                        )
                    }
                }
                Spacer(modifier = Modifier.height(32.dp))
            }

            // Logout Button
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showLogoutDialog = true },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = cardBackground)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ExitToApp,
                            contentDescription = "Logout",
                            tint = Color(0xFFEF5350),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Logout",
                            color = Color(0xFFEF5350),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }

            // Version
            item {
                Text(
                    text = "Version 1.0.0",
                    color = Color.White.copy(alpha = 0.4f),
                    fontSize = 12.sp,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        }
    }

    // Image Picker Dialog
    if (showImagePicker) {
        tn.esprit.dam.components.ImagePickerDialog(
            onDismiss = { showImagePicker = false },
            onImageSelected = { uris ->
                if (uris.isNotEmpty()) {
                    isUploadingAvatar = true
                    coroutineScope.launch {
                        val result = imageUploadService.uploadAvatar(uris[0])
                        result.onSuccess { url ->
                            avatarUrl = url
                            // Update user avatar in backend
                            try {
                                val app = context.applicationContext as android.app.Application
                                val repo = tn.esprit.dam.data.AuthRepository(app)
                                val userId = currentUser?._id ?: return@onSuccess

                                val authService = tn.esprit.dam.data.RetrofitClient
                                    .getRetrofit(context)
                                    .create(tn.esprit.dam.data.AuthService::class.java)

                                val response = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                                    authService.updateUser(userId, mapOf("avatar" to url))
                                }

                                if (response.isSuccessful) {
                                    response.body()?.let { updatedUser ->
                                        repo.saveUser(updatedUser)
                                        currentUser = updatedUser
                                    }
                                }
                            } catch (e: Exception) {
                                android.util.Log.e("ProfileSettings", "Error updating avatar", e)
                            }
                        }
                        isUploadingAvatar = false
                    }
                }
            }
        )
    }

    // Logout Dialog
    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            containerColor = cardBackground,
            shape = RoundedCornerShape(20.dp),
            title = {
                Text(
                    text = "Logout",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )
            },
            text = {
                Text(
                    text = "Are you sure you want to logout?",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 16.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.logout()
                        navController.navigate("LoginScreen") {
                            popUpTo(navController.graph.id) { inclusive = true }
                        }
                        showLogoutDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF5350))
                ) {
                    Text("Yes, Logout", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Cancel", color = Color.White.copy(alpha = 0.6f))
                }
            }
        )
    }
}

@Composable
private fun SettingRow(
    item: SettingItemData,
    showDivider: Boolean,
    dividerColor: Color
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = item.onClick)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(item.iconColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    item.icon,
                    contentDescription = item.title,
                    tint = item.iconColor,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = item.subtitle,
                    color = Color.White.copy(alpha = 0.5f),
                    fontSize = 14.sp
                )
            }

            Icon(
                Icons.Default.ChevronRight,
                contentDescription = "Navigate",
                tint = Color.White.copy(alpha = 0.3f),
                modifier = Modifier.size(20.dp)
            )
        }

        if (showDivider) {
            HorizontalDivider(
                modifier = Modifier.padding(start = 72.dp),
                color = dividerColor,
                thickness = 1.dp
            )
        }
    }
}

@Composable
private fun ThemeToggleRow(
    darkTheme: Boolean,
    onToggle: () -> Unit,
    showDivider: Boolean,
    dividerColor: Color
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFFFEB3B).copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    if (darkTheme) Icons.Default.DarkMode else Icons.Default.LightMode,
                    contentDescription = "Theme",
                    tint = Color(0xFFFFEB3B),
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Text(
                text = "Theme",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f)
            )

            Switch(
                checked = darkTheme,
                onCheckedChange = { onToggle() },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color(0xFF4CAF50),
                    checkedTrackColor = Color(0xFF4CAF50).copy(alpha = 0.5f),
                    uncheckedThumbColor = Color.White.copy(alpha = 0.6f),
                    uncheckedTrackColor = Color.White.copy(alpha = 0.2f)
                )
            )
        }

        if (showDivider) {
            HorizontalDivider(
                modifier = Modifier.padding(start = 72.dp),
                color = dividerColor,
                thickness = 1.dp
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ProfileScreenSettingsPreview() {
    DAMTheme {
        ProfileScreenSettings(
            navController = rememberNavController(),
            darkTheme = true,
            onThemeToggle = {}
        )
    }
}
