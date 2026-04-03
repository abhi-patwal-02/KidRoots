package com.example.kidroots.ui.child

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.kidroots.viewmodel.ChildViewModel

sealed class ChildNavItem(val route: String, val icon: ImageVector, val label: String) {
    object Home : ChildNavItem("home", Icons.Default.Home, "Home")
    object Quiz : ChildNavItem("quiz", Icons.Default.Star, "Quiz")
    object Stories : ChildNavItem("stories", Icons.Default.ThumbUp, "Stories")
    object Profile : ChildNavItem("profile", Icons.Default.Person, "Profile")
}

@Composable
fun ChildDashboardScreen(
    viewModel: ChildViewModel = viewModel(),
    onLogout: () -> Unit
) {
    val navController = rememberNavController()
    val navItems = listOf(ChildNavItem.Home, ChildNavItem.Quiz, ChildNavItem.Stories, ChildNavItem.Profile)
    
    val xp by viewModel.xp.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()

    // Determine initial route: if no ageGroup is selected, go to Profile.
    val startDestination = remember(userProfile) {
        if (userProfile?.ageGroup.isNullOrBlank()) ChildNavItem.Profile.route else ChildNavItem.Home.route
    }

    Scaffold(
        topBar = {
            Surface(color = Color.White.copy(alpha = 0.8f), shadowElevation = 2.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("KidRoots 🌱", fontWeight = FontWeight.ExtraBold, color = Color(0xFF6B6BD6), fontSize = 20.sp)
                    
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("⚡ $xp XP", fontWeight = FontWeight.Bold, color = Color(0xFF6B6BD6), fontSize = 14.sp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Box(modifier = Modifier.width(80.dp).height(10.dp).background(Color(0xFFE0E0E0), RoundedCornerShape(5.dp))) {
                            val progressFloat = (viewModel.progress / 100f).coerceIn(0f, 1f)
                            Box(modifier = Modifier.fillMaxHeight().fillMaxWidth(progressFloat).background(Brush.horizontalGradient(listOf(Color(0xFF6B6BD6), Color(0xFFEC4899))), RoundedCornerShape(5.dp)))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Lv.${viewModel.level}", fontWeight = FontWeight.Bold, color = Color(0xFFEC4899), fontSize = 14.sp)
                    }

                    var showMenu by remember { mutableStateOf(false) }
                    Box {
                        IconButton(onClick = { showMenu = true }) {
                            Icon(androidx.compose.material.icons.Icons.Default.MoreVert, contentDescription = "Menu", tint = Color.Gray)
                        }
                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Sign Out", color = Color(0xFFE53E3E), fontWeight = FontWeight.SemiBold) },
                                onClick = {
                                    showMenu = false
                                    viewModel.logout()
                                    onLogout()
                                }
                            )
                        }
                    }
                }
            }
        },
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                navItems.forEach { item ->
                    NavigationBarItem(
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        label = { Text(item.label) },
                        selected = currentRoute == item.route,
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color(0xFF6B6BD6),
                            selectedTextColor = Color(0xFF6B6BD6),
                            indicatorColor = Color(0xFFF0EFFF),
                            unselectedIconColor = Color.Gray,
                            unselectedTextColor = Color.Gray
                        ),
                        onClick = {
                            navController.navigate(item.route) {
                                popUpTo(navController.graph.startDestinationId) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(Brush.linearGradient(listOf(Color(0xFFFFECD2), Color(0xFFFCB69F), Color(0xFFA1C4FD), Color(0xFFC2E9FB))))
        ) {
            NavHost(navController, startDestination = startDestination) {
                composable(ChildNavItem.Home.route) { ChildHomeTab(viewModel, navTo = { navController.navigate(it) }) }
                composable(ChildNavItem.Quiz.route) { ChildQuizTab(viewModel) }
                composable(ChildNavItem.Stories.route) { ChildStoriesTab(viewModel) }
                composable(ChildNavItem.Profile.route) { ChildProfileTab(viewModel, navToHome = {
                    navController.navigate(ChildNavItem.Home.route) { popUpTo(0) }
                }) }
            }
        }
    }
}
