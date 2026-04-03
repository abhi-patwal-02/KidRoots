package com.example.kidroots.ui.parent

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.kidroots.viewmodel.ParentViewModel

sealed class BottomNavItem(val route: String, val icon: ImageVector, val label: String) {
    object Overview : BottomNavItem("overview", Icons.Default.Home, "Overview")
    object Growth : BottomNavItem("growth", Icons.Default.Person, "Growth")
    object Vaccines : BottomNavItem("vaccines", Icons.Default.Warning, "Vaccines")
    object Community : BottomNavItem("community", Icons.Default.Face, "Community")
    object Nutrition : BottomNavItem("nutrition", Icons.Default.Favorite, "Nutrition")
}

@Composable
fun ParentDashboardScreen(
    parentViewModel: ParentViewModel = viewModel(),
    onLogout: () -> Unit
) {
    val navController = rememberNavController()
    val navItems = listOf(
        BottomNavItem.Overview,
        BottomNavItem.Growth,
        BottomNavItem.Vaccines,
        BottomNavItem.Community,
        BottomNavItem.Nutrition
    )

    Scaffold(
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                navItems.forEach { item ->
                    NavigationBarItem(
                        icon = { Icon(imageVector = item.icon, contentDescription = item.label) },
                        label = { Text(text = item.label) },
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
        Box(modifier = Modifier.padding(innerPadding).background(Color(0xFFF4F6FB))) {
            NavHost(navController, startDestination = BottomNavItem.Overview.route) {
                composable(BottomNavItem.Overview.route) {
                    OverviewTab(parentViewModel, onNavigateToTab = { route ->
                        navController.navigate(route)
                    }, onLogout = {
                        parentViewModel.logout()
                        onLogout()
                    })
                }
                composable(BottomNavItem.Growth.route) {
                    GrowthTrackerTab(parentViewModel)
                }
                composable(BottomNavItem.Vaccines.route) {
                    VaccinePlannerTab(parentViewModel)
                }
                composable(BottomNavItem.Community.route) {
                    CommunityTab(parentViewModel)
                }
                composable(BottomNavItem.Nutrition.route) {
                    NutritionTab()
                }
            }
        }
    }
}
