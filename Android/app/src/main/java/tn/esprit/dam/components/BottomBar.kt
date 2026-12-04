package tn.esprit.dam.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import tn.esprit.dam.data.AuthRepository
import androidx.navigation.compose.currentBackStackEntryAsState
import tn.esprit.dam.ui.theme.*

// Define screen routes using strings that match the composable keys in MainActivity
sealed class Screen(val route: String, val icon: ImageVector, val label: String) {
    object Home : Screen("HomeScreen", Icons.Default.Home, "Home")
    object Events : Screen("EventsScreen", Icons.Default.EmojiEvents, "Events")
    object Social : Screen("SocialScreen", Icons.Default.Groups, "Social")
    object Teams : Screen("TeamsScreen", Icons.Default.Group, "Teams")
    object Profile : Screen("ProfileScreen", Icons.Default.Person, "Profile")
}

val bottomNavItems = listOf(
    Screen.Home,
    Screen.Events,
    Screen.Social,
    Screen.Teams,
    Screen.Profile
)

@Composable
fun HomeBottomNavigationBar(navController: NavHostController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val context = LocalContext.current
    var role by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        val app = context.applicationContext as android.app.Application
        val repo = AuthRepository(app)
        val user = withContext(Dispatchers.IO) { repo.getUser() }
        role = user?.role
    }

    val displayedItems = if (role == "ARBITRE") {
        bottomNavItems.filter { it != Screen.Teams }
    } else {
        bottomNavItems
    }

    // Custom Bottom Navigation Bar
    NavigationBar(
        containerColor = Color(0xFF131728), // Deep Dark Blue background from design
        contentColor = Color.White,
        modifier = Modifier
            .height(90.dp) // Taller bar for modern look
            .clip(RoundedCornerShape(topStart = 0.dp, topEnd = 0.dp)) // Flat top or slightly rounded if desired
    ) {
        displayedItems.forEach { screen ->
            val isSelected = currentRoute == screen.route
            val routeExists = navController.graph.find { it.route == screen.route } != null

            NavigationBarItem(
                selected = isSelected,
                onClick = {
                    if (currentRoute != screen.route && routeExists) {
                        navController.navigate(screen.route) {
                            popUpTo(navController.graph.startDestinationId) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    } else if (currentRoute != screen.route) {
                        navController.navigate(screen.route) {
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                icon = {
                    // Custom Icon Container
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(50.dp) // Size of the indicator
                            .clip(RoundedCornerShape(16.dp)) // Rounded square shape
                            .background(
                                brush = if (isSelected) {
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color(0xFFCCFF90), // Light Lime (top)
                                            Color(0xFF00E676)  // Bright Green (bottom)
                                        )
                                    )
                                } else {
                                    Brush.linearGradient(listOf(Color.Transparent, Color.Transparent))
                                }
                            )
                    ) {
                        Icon(
                            imageVector = screen.icon,
                            contentDescription = screen.label,
                            modifier = Modifier.size(24.dp),
                            // Icon color: Black when selected (contrast with light green), Grey when unselected
                            tint = if (isSelected) Color(0xFF0D1B2A) else Color(0xFFB0BEC5)
                        )
                    }
                },
                label = {
                    if (isSelected) {
                        // Top bar indicator (the small line above the icon in the design)
                        Box(
                            modifier = Modifier
                                .width(20.dp)
                                .height(3.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(
                                    brush = Brush.horizontalGradient(
                                        colors = listOf(
                                            Color(0xFFCCFF90),
                                            Color(0xFF00E676)
                                        )
                                    )
                                )
                                .offset(y = (-55).dp) // Position it at the very top of the bar
                        )
                    }
                    
                    Text(
                        text = screen.label,
                        // Text color: White/Bright when selected, Grey when unselected
                        color = if (isSelected) Color.White else Color(0xFFB0BEC5),
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) androidx.compose.ui.text.font.FontWeight.Bold else androidx.compose.ui.text.font.FontWeight.Normal,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = Color.Transparent, // We draw our own background
                    selectedIconColor = Color.Unspecified, // Controlled manually
                    selectedTextColor = Color.Unspecified,
                    unselectedIconColor = Color.Unspecified,
                    unselectedTextColor = Color.Unspecified
                ),
                alwaysShowLabel = true
            )
        }
    }
}